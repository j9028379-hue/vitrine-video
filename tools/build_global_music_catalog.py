#!/usr/bin/env python3
"""Build a reference-only catalogue from existing packaged music; never writes audio."""
from __future__ import annotations
import base64, hashlib, hmac, json, re, zipfile
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
ASSETS = ROOT / "vitrine-video-app/src/main/assets"
OUT = ASSETS / "music/global-catalog.json"
KDF_LABEL = "vitrine-internal-music-v1"
REQUIRED_MONTAGE_SEC = 30.0
PACKAGES = {
    "COMMERCE-T1": ("packages/COMMERCE-T1-2.0.0.zip", "templates/commerce/commerce-t1/audio/profil.json", "templates/commerce/commerce-t1/audio/pistes/"),
    "COMMERCE-T2": ("packages/COMMERCE-T2-1.0.0.zip", "audio/catalogue.json", None),
    "COMMERCE-T3": ("packages/COMMERCE-T3-1.0.0.zip", "audio/profil.json", None),
    "COMMERCE-T4": ("packages/COMMERCE-T4-1.0.0.zip", "audio/profil.json", None),
    "RESTAURATION-T1": ("packages/RESTAURATION-T1-1.0.0.zip", "audio/catalogue.json", None),
    "RESTAURATION-T2": ("packages/RESTAURATION-T2-1.0.0.zip", "audio/catalogue.json", None),
    "RESTAURATION-T3": ("packages/RESTAURATION-T3-1.0.0.zip", "audio/catalogue.json", None),
    "RESTAURATION-T5": ("packages/RESTAURATION-T5-1.0.0.zip", "audio/catalogue.json", None),
}
LIBRARIES = {
    "COMMERCE-T2": ("COMMERCE-T2", "1.0.0"),
    "RESTAURATION-T1": ("RESTAURATION-T1", "1.0.0"),
    "RESTAURATION-T2": ("RESTAURATION-T2", "1.0.0"),
    "RESTAURATION-T3": ("RESTAURATION-T3", "1.0.0"),
    "RESTAURATION-T5": ("RESTAURATION-T5", "1.0.0"),
}
ALIASES = {
    "COMMERCE-T2": ["BEAUTE-T1"],
    "RESTAURATION-T1": ["BEAUTE-T4"],
    "RESTAURATION-T3": ["BEAUTE-T2"],
}

def sha(b: bytes) -> str: return hashlib.sha256(b).hexdigest()

def _vault_key(template: str, version: str, number: int, suffix: str = "") -> bytes:
    return hashlib.sha256(f"{KDF_LABEL}|{template}|{version}|{number}|{suffix}".encode()).digest()

def decrypt_vault(sealed: bytes, template: str, version: str, number: int, iv: bytes) -> bytes:
    """Read an existing encrypted asset in memory to inspect its duration and integrity."""
    if sealed[:4] != b"VMP1" or sealed[4:16] != iv:
        raise ValueError(f"invalid vault header: {template}/{number}")
    body, tag = sealed[:-32], sealed[-32:]
    if hmac.new(_vault_key(template, version, number, "hmac"), body, hashlib.sha256).digest() != tag:
        raise ValueError(f"vault authentication failed: {template}/{number}")
    payload_size = len(body) - 16
    plain = bytearray()
    counter = 0
    while len(plain) < payload_size:
        block = hmac.new(_vault_key(template, version, number), counter.to_bytes(4, "big") + iv, hashlib.sha256).digest()
        take = min(len(block), payload_size - len(plain))
        cipher = body[16 + len(plain):16 + len(plain) + take]
        plain.extend(a ^ b for a, b in zip(cipher, block[:take]))
        counter += 1
    return bytes(plain)

def mp3_duration_sec(data: bytes) -> float:
    """Measure MPEG audio duration from frame headers without decoding or changing bytes."""
    i = 0
    if data[:3] == b"ID3" and len(data) >= 10:
        tag_size = sum((data[p] & 0x7f) << shift for p, shift in zip(range(6, 10), (21, 14, 7, 0)))
        i = 10 + tag_size + (10 if data[5] & 0x10 else 0)
    rates = (44100, 48000, 32000)
    bitrate_kbps = {
        3: (0,32,40,48,56,64,80,96,112,128,160,192,224,256,320),
        2: (0,8,16,24,32,40,48,56,64,80,96,112,128,144,160),
        0: (0,8,16,24,32,40,48,56,64,80,96,112,128,144,160),
    }
    seconds = 0.0
    frames = 0
    while i + 4 <= len(data):
        header = int.from_bytes(data[i:i+4], "big")
        if header >> 21 != 0x7ff:
            i += 1
            continue
        mpeg_version = (header >> 19) & 3
        layer = (header >> 17) & 3
        bitrate_index = (header >> 12) & 15
        sample_index = (header >> 10) & 3
        if mpeg_version == 1 or layer != 1 or bitrate_index in (0, 15) or sample_index == 3:
            i += 1
            continue
        rate = rates[sample_index] // ({3: 1, 2: 2, 0: 4}[mpeg_version])
        bitrate = bitrate_kbps[mpeg_version][bitrate_index] * 1000
        frame_bytes = (144 if mpeg_version == 3 else 72) * bitrate // rate + ((header >> 9) & 1)
        if frame_bytes < 4 or i + frame_bytes > len(data):
            i += 1
            continue
        frames += 1
        seconds += (1152 if mpeg_version == 3 else 576) / rate
        i += frame_bytes
    if not frames or seconds <= 0:
        raise ValueError("Audio MP3 invalide ou durée indéterminable")
    return seconds

def playback_start_sec(original_start: float, file_duration: float, explicit_resource_start: float | None = None) -> float:
    """Separate source provenance from actual position in the already-shipped file."""
    if explicit_resource_start is not None:
        return float(explicit_resource_start)
    # Shipped edits of ~30 s already begin at their selected source point. Only the
    # long original Commerce T2 files need their original offset applied at playback.
    return 0.0 if file_duration <= REQUIRED_MONTAGE_SEC + 3.0 else float(original_start)

def _library(template: str, version: str) -> dict:
    return json.loads((ASSETS / f"music/{template}/{version}/library.json").read_text())

def _vault_audio(librow: dict, template: str, version: str) -> bytes:
    iv = base64.b64decode(librow["iv_b64"], validate=True)
    sealed = (ASSETS / f"music/{template}/{version}/{librow['vault']}").read_bytes()
    plain = decrypt_vault(sealed, template, version, librow["numero"], iv)
    if len(plain) != librow["bytes"] or sha(plain) != librow["sha256"]:
        raise ValueError(f"vault plaintext integrity mismatch {template} #{librow['numero']}")
    return plain

def load_zip_rows(template: str):
    path, data_path, direct_prefix = PACKAGES[template]
    with zipfile.ZipFile(ASSETS / path) as z:
        names = z.namelist()
        actual_path = data_path if data_path in names else next(n for n in names if n.endswith("/" + data_path))
        data = json.loads(z.read(actual_path))
        rows = data.get("pistes", [])
        result=[]
        for idx,row in enumerate(rows, 1):
            librow = None
            if template == "COMMERCE-T2" or (template in LIBRARIES and direct_prefix is None):
                libid, version = LIBRARIES[template]
                asset_lib = _library(libid, version)
                librow = next(x for x in asset_lib["tracks"] if x["numero"] == row.get("numero", idx))
                source={"kind":"vault","library_asset":f"music/{libid}/{version}/library.json","template_id":libid,"version":version,"number":librow["numero"]}
                media=_vault_audio(librow, libid, version)
                media_sha=sha(media)
                audio_bytes=len(media)
                original_start=float(row.get("source_debut_s", row.get("debut_s", librow.get("source_debut_s", 0.0))) or 0.0)
                explicit_resource_start=row.get("resource_debut_s", librow.get("resource_debut_s"))
            else:
                member=row.get("fichier")
                if not member: # Commerce T4 declares Adolescence but ships no audio; connect its existing T2 version.
                    continue
                media=z.read(member)
                media_sha=sha(media)
                expected=row.get("extrait_sha256",row.get("sha256"))
                if expected and media_sha != expected:
                    raise ValueError(f"{template} #{idx}: media SHA mismatch {media_sha} != {expected}")
                source={"kind":"package_asset","asset":path,"member":member}
                audio_bytes=len(media)
                original_start=float(row.get("source_debut_s",row.get("debut_s",0.0)) or 0.0)
                explicit_resource_start=row.get("resource_debut_s")
            file_duration=mp3_duration_sec(media)
            start=playback_start_sec(original_start, file_duration, explicit_resource_start)
            playable_duration=file_duration-start
            if start < 0 or playable_duration + 0.001 < REQUIRED_MONTAGE_SEC:
                raise ValueError(f"{template} #{idx} audio only has {playable_duration:.3f}s after playback start {start:.3f}s")
            external=row.get("pixabay_id",row.get("source_id",row.get("id")))
            identity=(f"pixabay:{external}" if external is not None else
                      "fma:"+re.sub(r"[^a-z0-9]+","-",(row.get("page") or row.get("source") or row.get("titre","unknown")).lower()).strip("-"))
            title=row.get("titre", "")
            artist=row.get("artiste", "")
            page=row.get("page",row.get("source",""))
            license_name=row.get("licence_affichee",row.get("licence", ""))
            license_url=row.get("license_url",row.get("licence", ""))
            credit=row.get("credit") or " — ".join(x for x in (title,artist) if x) + (f" | {page}" if page else "") + (f" | {license_name}" if license_name else "")
            result.append({"track_id":identity,"title":title,"artist":artist,"credit":credit,"page":page,
                "license":license_name,"license_url":license_url,"source_template":template,
                "source_version":path.rsplit("/",1)[-1].removesuffix(".zip"),"source":source,
                "sha256":media_sha,"bytes":audio_bytes,"start_sec":start,"original_start_sec":original_start,
                "duration_sec":file_duration,"playable_duration_sec":playable_duration,
                "sample_rate_hz":librow.get("sample_rate_hz",48000) if librow else 48000,
                "channels":librow.get("channels",2) if librow else 2,
                "bitrate_kbps":librow.get("bitrate_kbps") if librow else None,
                "lufs":(librow.get("source_lufs_i",row.get("lufs",row.get("source_lufs_i"))) if librow else row.get("lufs",row.get("source_lufs_i"))),
                "true_peak_dbtp":(librow.get("source_true_peak_dbtp",row.get("true_peak_dbtp",row.get("source_true_peak_dbtp"))) if librow else row.get("source_true_peak_dbtp")),
                "target_lufs_i":row.get("target_lufs_i"),
                "track_peak_limit_dbtp":row.get("true_peak_limit_dbtp",row.get("true_peak_dbtp")),
                "fade_in_ms":int(row.get("fade_in_ms",0)),
                "fade_out_ms":int(row.get("fade_out_ms",0)),
                "external_id":str(external or ""),"source_sha256":row.get("source_sha256",row.get("sha256",media_sha)),
                "source_references":[template,*ALIASES.get(template,[])]})
        return result

def main():
    versions=[]
    for template in PACKAGES:
        versions.extend(load_zip_rows(template))
    tracks={}
    version_keys=("source_template","source_version","source","sha256","bytes","start_sec","original_start_sec","duration_sec","playable_duration_sec","sample_rate_hz","channels","bitrate_kbps","external_id","source_sha256","lufs","true_peak_dbtp","target_lufs_i","track_peak_limit_dbtp","fade_in_ms","fade_out_ms")
    for v in versions:
        item=tracks.setdefault(v["track_id"],{k:v[k] for k in ("track_id","title","artist","credit","page","license","license_url")}|{"versions":[],"source_references":[]})
        item["source_references"]=sorted(set(item["source_references"]+v["source_references"]))
        if not any(x["sha256"]==v["sha256"] for x in item["versions"]):
            provenance={"template":v["source_template"],"version":v["source_version"],"source":v["source"],"source_sha256":v["source_sha256"],"start_sec":v["start_sec"],"original_start_sec":v["original_start_sec"],"duration_sec":v["duration_sec"],"playable_duration_sec":v["playable_duration_sec"],"audio_parameters":{"lufs":v["lufs"],"true_peak_dbtp":v["true_peak_dbtp"],"target_lufs_i":v["target_lufs_i"],"track_peak_limit_dbtp":v["track_peak_limit_dbtp"],"fade_in_ms":v["fade_in_ms"],"fade_out_ms":v["fade_out_ms"]}}
            item["versions"].append({k:v[k] for k in version_keys}|{"provenance":[provenance]})
        else:
            existing=next(x for x in item["versions"] if x["sha256"]==v["sha256"])
            ref={"template":v["source_template"],"version":v["source_version"],"source":v["source"],"source_sha256":v["source_sha256"],"start_sec":v["start_sec"],"original_start_sec":v["original_start_sec"],"duration_sec":v["duration_sec"],"playable_duration_sec":v["playable_duration_sec"],"audio_parameters":{"lufs":v["lufs"],"true_peak_dbtp":v["true_peak_dbtp"],"target_lufs_i":v["target_lufs_i"],"track_peak_limit_dbtp":v["track_peak_limit_dbtp"],"fade_in_ms":v["fade_in_ms"],"fade_out_ms":v["fade_out_ms"]}}
            if ref not in existing["provenance"]: existing["provenance"].append(ref)
    # Rotation numbers are stable identities; runtime order is exactly this ascending sequence.
    ordered=sorted(tracks.values(),key=lambda x:x["track_id"])
    for i,t in enumerate(ordered,1): t["rotation_number"]=i
    for track in ordered:
        track["stable_track_id"] = track["track_id"]
    out={"schema_version":"1.1.0","catalog_id":"vitrine_global_music_v1","rotation_unit":"stableTrackId","rotation_policy":"stable sequential order 1..N; one successful render consumes one song; audio versions are alternatives of the song and never extra slots; no repeats within a cycle or at cycle boundaries","song_count":len(ordered),"audio_version_count":sum(len(t["versions"]) for t in ordered),"required_montage_duration_sec":REQUIRED_MONTAGE_SEC,"unconnected_existing": [{"track_id":"pixabay:328624","declared_by":"COMMERCE-T4","reason":"Commerce T4 package declares no audio member; uses the already-shipped Restauration T2 version of the same Pixabay ID."}],"tracks":ordered}
    if out["song_count"]!=30 or out["audio_version_count"]!=31:
        raise SystemExit(f"Inventory mismatch: {out['song_count']} songs / {out['audio_version_count']} audio versions")
    OUT.write_text(json.dumps(out,ensure_ascii=False,indent=2)+"\n")
    print(f"Wrote {OUT.relative_to(ROOT)} songs={out['song_count']} versions={out['audio_version_count']}")
if __name__=="__main__":main()
