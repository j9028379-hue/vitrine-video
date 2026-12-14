#!/usr/bin/env python3
"""Audit the reference-only global music catalogue and every source it points at."""
from __future__ import annotations
import hashlib, json, sys, zipfile
from pathlib import Path
ROOT=Path(__file__).resolve().parents[1]
ASSETS=ROOT/'vitrine-video-app/src/main/assets'
CATALOG=ASSETS/'music/global-catalog.json'
def sha(data:bytes)->str:return hashlib.sha256(data).hexdigest()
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
    for track in tracks:
        if not all(track.get(k) for k in ('title','artist','credit','track_id')): raise ValueError(f"missing credit metadata {track['track_id']}")
        for ver in track['versions']:
            src=ver['source']; expected=ver['sha256']
            if src['kind']=='package_asset':
                with zipfile.ZipFile(ASSETS/src['asset']) as z: data=z.read(src['member'])
                if sha(data)!=expected: raise ValueError(f"package audio hash mismatch {track['track_id']}")
            elif src['kind']=='vault':
                library=json.loads((ASSETS/src['library_asset']).read_text())
                if (library['template_id'],library['version'])!=(src['template_id'],src['version']): raise ValueError('vault source namespace mismatch')
                row=next(x for x in library['tracks'] if x['numero']==src['number'])
                vault=ASSETS/f"music/{src['template_id']}/{src['version']}/{row['vault']}"
                if not vault.is_file() or row['sha256']!=expected or row['bytes']<=0: raise ValueError(f"sealed source missing/hash mismatch {track['track_id']}")
            else: raise ValueError(f"unknown source kind {src['kind']}")
            if ver['duration_sec']<=0 or ver['start_sec']<0 or ver['sample_rate_hz']<=0 or ver['channels']<=0: raise ValueError('invalid decode metadata')
    missing=doc['unconnected_existing']
    if len(missing)!=1 or missing[0]['track_id']!='pixabay:328624': raise ValueError('Commerce T4 Adolescence exception not documented')
    if not any(t['track_id']=='pixabay:328624' and t['versions'][0]['source']['template_id']=='RESTAURATION-T2' for t in tracks):
        raise ValueError('Adolescence was not connected to the existing Restauration T2 version')
    if apk:
        with zipfile.ZipFile(apk) as z:
            apk_doc=json.loads(z.read('assets/music/global-catalog.json'))
            if apk_doc!=doc: raise ValueError('APK catalogue differs from audited source')
    print(f"GLOBAL_MUSIC_CATALOG=PASS songs={len(tracks)} audio_versions={len(versions)}; duplicate identities deduped; sources point to existing assets")
    print('ADOLESCENCE=Commerce T4 declaration resolved through the existing Restauration T2 audio version; no download')
    print(f"CATALOG_SHA256={sha(raw)}")
    return 0
def main():
    apk=Path(sys.argv[1]) if len(sys.argv)>1 else None
    if apk and not apk.is_file(): raise SystemExit(f'APK not found: {apk}')
    try:return audit(apk)
    except (OSError,ValueError,KeyError,zipfile.BadZipFile) as e:
        print(f'GLOBAL MUSIC CATALOG FAILED: {e}',file=sys.stderr);return 1
if __name__=='__main__':raise SystemExit(main())
