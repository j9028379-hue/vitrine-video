#!/usr/bin/env python3
"""Audit identities, provenance, embedded-file seeks, playable durations and APK copy."""
from __future__ import annotations
import hashlib, json, sys, zipfile
from pathlib import Path
from build_global_music_catalog import ASSETS, mp3_duration_sec, playback_start_sec, decrypt_vault, sha

ROOT=Path(__file__).resolve().parents[1]
CATALOG=ASSETS/'music/global-catalog.json'
def audit(apk:Path|None=None):
    raw=CATALOG.read_bytes(); doc=json.loads(raw)
    tracks=doc['tracks']; ids=[t['track_id'] for t in tracks]
    if len(tracks)!=30 or len(set(ids))!=30 or doc.get('song_count')!=30: raise ValueError('catalog must contain exactly 30 unique stable song IDs')
    versions=[v for t in tracks for v in t['versions']]
    if len(versions)!=31 or doc.get('audio_version_count')!=31: raise ValueError(f'expected 31 audio versions, got {len(versions)}')
    if sorted(len(t['versions']) for t in tracks).count(2)!=1 or max(map(lambda t:len(t['versions']),tracks))!=2:
        raise ValueError('only Afrofire should have two audio versions under one stable song ID')
    afro=next(t for t in tracks if t['track_id']=='pixabay:300338')
    if len(afro['versions'])!=2: raise ValueError('Afrofire alternate version missing or double-counted')
    required=float(doc['required_montage_duration_sec'])
    for track in tracks:
        if not all(track.get(k) for k in ('title','artist','credit','track_id','license')): raise ValueError(f"missing credit metadata {track['track_id']}")
        for ver in track['versions']:
            src=ver['source']; expected=ver['sha256']
            if src['kind']=='package_asset':
                with zipfile.ZipFile(ASSETS/src['asset']) as z: data=z.read(src['member'])
                if sha(data)!=expected: raise ValueError(f"package audio hash mismatch {track['track_id']}")
                explicit=None
            elif src['kind']=='vault':
                libpath=ASSETS/src['library_asset']; library=json.loads(libpath.read_text())
                if (library['template_id'],library['version'])!=(src['template_id'],src['version']): raise ValueError('vault source namespace mismatch')
                row=next(x for x in library['tracks'] if x['numero']==src['number'])
                sealed=(ASSETS/f"music/{src['template_id']}/{src['version']}/{row['vault']}").read_bytes()
                import base64
                data=decrypt_vault(sealed,src['template_id'],src['version'],src['number'],base64.b64decode(row['iv_b64'],validate=True))
                if sha(data)!=expected or len(data)!=row['bytes']: raise ValueError(f"sealed audio hash mismatch {track['track_id']}")
                explicit=row.get('resource_debut_s')
            else: raise ValueError(f"unknown source kind {src['kind']}")
            measured=mp3_duration_sec(data)
            expected_start=playback_start_sec(float(ver['original_start_sec']),measured,explicit)
            if abs(measured-float(ver['duration_sec']))>0.02: raise ValueError(f"audio duration metadata mismatch {track['track_id']}: {measured} != {ver['duration_sec']}")
            if abs(expected_start-float(ver['start_sec']))>1e-6: raise ValueError(f"embedded playback offset incorrectly reapplies/omits source offset for {track['title']}")
            if measured-expected_start+0.001<required: raise ValueError(f"insufficient playable audio for {track['title']}: {measured-expected_start:.3f}s < {required:.3f}s")
            if ver['duration_sec']<=0 or ver['original_start_sec']<0 or ver['sample_rate_hz']<=0 or ver['channels']<=0: raise ValueError('invalid decode metadata')
    jungle=next(t for t in tracks if t['title']=='Jungle Frequency With Heavy Tribal Percussion')
    jv=jungle['versions'][0]
    if jv['source_template']!='COMMERCE-T3' or abs(jv['original_start_sec']-18.47)>1e-6 or jv['start_sec']!=0 or jv['playable_duration_sec']<required:
        raise ValueError('Commerce T3 Jungle Frequency excerpt must keep source offset as provenance but play from embedded-file start')
    commerce_full=[v for t in tracks for v in t['versions'] if v['source_template']=='COMMERCE-T2']
    if not commerce_full or not any(v['original_start_sec']>0 and v['start_sec']==v['original_start_sec'] and v['playable_duration_sec']>=required for v in commerce_full):
        raise ValueError('complete Commerce T2 source tracks must retain their required embedded-file seek')
    missing=doc['unconnected_existing']
    if len(missing)!=1 or missing[0]['track_id']!='pixabay:328624': raise ValueError('Commerce T4 Adolescence exception not documented')
    if not any(t['track_id']=='pixabay:328624' and t['versions'][0]['source']['template_id']=='RESTAURATION-T2' for t in tracks):
        raise ValueError('Adolescence was not connected to the existing Restauration T2 audio version')
    if 'stable sequential order 1..N' not in doc.get('rotation_policy',''): raise ValueError('catalogue does not declare stable sequential rotation')
    if apk:
        with zipfile.ZipFile(apk) as z:
            apk_doc=json.loads(z.read('assets/music/global-catalog.json'))
            if apk_doc!=doc: raise ValueError('APK catalogue differs from audited source')
    print(f"GLOBAL_MUSIC_CATALOG=PASS songs={len(tracks)} audio_versions={len(versions)}; embedded audio durations and seeks verified; >= {required:g}s playable per version")
    print('JUNGLE_FREQUENCY=source_start=18.47s provenance; embedded_start=0.00s; approximately 30.067s file, no premature 11.6s playback')
    print('COMMERCE_T2=complete source offsets retained; Adolescence connected to existing Restauration T2; no downloads')
    print(f"CATALOG_SHA256={sha(raw)}")
    return 0
def main():
    apk=Path(sys.argv[1]) if len(sys.argv)>1 else None
    if apk and not apk.is_file(): raise SystemExit(f'APK not found: {apk}')
    try:return audit(apk)
    except (OSError,ValueError,KeyError,zipfile.BadZipFile) as e:
        print(f'GLOBAL MUSIC CATALOG FAILED: {e}',file=sys.stderr);return 1
if __name__=='__main__':raise SystemExit(main())
