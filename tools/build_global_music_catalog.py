#!/usr/bin/env python3
"""Build a small reference-only catalogue from existing packaged music sources."""
from __future__ import annotations
import hashlib, json, re, zipfile
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
ASSETS = ROOT / "vitrine-video-app/src/main/assets"
OUT = ASSETS / "music/global-catalog.json"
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
def load_zip_rows(template: str):
    path, data_path, direct_prefix = PACKAGES[template]
    with zipfile.ZipFile(ASSETS / path) as z:
        names = z.namelist()
        actual_path = data_path if data_path in names else next(n for n in names if n.endswith("/" + data_path))
        data = json.loads(z.read(actual_path))
        if "pistes" in data:
            rows = data["pistes"]
        else:
            rows = []
        result=[]
        for idx,row in enumerate(rows, 1):
            if template == "COMMERCE-T2":
                if row.get("numero") is None: continue
                libid, version = LIBRARIES[template]
                asset_lib = json.loads((ASSETS / f"music/{libid}/{version}/library.json").read_text())
                librow = next(x for x in asset_lib["tracks"] if x["numero"] == row["numero"])
                source={"kind":"vault","library_asset":f"music/{libid}/{version}/library.json","template_id":libid,"version":version,"number":row["numero"]}
                content_sha=librow["sha256"]
                start=librow.get("resource_debut_s",librow.get("source_debut_s",0.0))
                original_start=librow.get("source_debut_s",start)
                duration=librow.get("duration_s",30.0)
                audio_bytes=librow["bytes"]
                media_sha=librow["sha256"]
            elif template in LIBRARIES and direct_prefix is None:
                # The package metadata is the approved provenance; the encrypted library
                # provides the exact shipped version, path, hash and decode parameters.
                libid, version = LIBRARIES[template]
                asset_lib=json.loads((ASSETS / f"music/{libid}/{version}/library.json").read_text())
                librow=next(x for x in asset_lib["tracks"] if x["numero"] == row.get("numero",idx))
                source={"kind":"vault","library_asset":f"music/{libid}/{version}/library.json","template_id":libid,"version":version,"number":librow["numero"]}
                media_sha=librow["sha256"]; audio_bytes=librow["bytes"]
                start=librow.get("resource_debut_s",librow.get("source_debut_s",row.get("debut_s",0.0)))
                original_start=librow.get("source_debut_s",row.get("source_debut_s",start))
                duration=librow.get("duration_s",30.0)
                content_sha=media_sha
            else:
                member=row.get("fichier")
                if not member: # Commerce T4 Adolescence is declaration-only; Restauration T2 has its shipped version.
                    continue
                media=z.read(member)
                media_sha=sha(media)
                expected=row.get("extrait_sha256",row.get("sha256"))
                if expected and media_sha != expected:
                    raise ValueError(f"{template} #{idx}: media SHA mismatch {media_sha} != {expected}")
                source={"kind":"package_asset","asset":path,"member":member}
                audio_bytes=len(media); start=row.get("resource_debut_s",row.get("debut_s",0.0)); original_start=row.get("source_debut_s",start); duration=30.0; content_sha=media_sha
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
                "sha256":media_sha,"bytes":audio_bytes,"start_sec":float(start or 0),"original_start_sec":float(original_start or 0),"duration_sec":float(duration or 30),
                "sample_rate_hz":librow.get("sample_rate_hz",48000) if source["kind"]=="vault" else 48000,
                "channels":librow.get("channels",2) if source["kind"]=="vault" else 2,
                "bitrate_kbps":librow.get("bitrate_kbps") if source["kind"]=="vault" else None,
                "lufs":librow.get("source_lufs_i",row.get("lufs",row.get("source_lufs_i"))) if source["kind"]=="vault" else row.get("lufs",row.get("source_lufs_i")),
                "true_peak_dbtp":librow.get("source_true_peak_dbtp",row.get("true_peak_dbtp",row.get("source_true_peak_dbtp"))) if source["kind"]=="vault" else row.get("source_true_peak_dbtp"),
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
    for v in versions:
        item=tracks.setdefault(v["track_id"],{k:v[k] for k in ("track_id","title","artist","credit","page","license","license_url")}|{"versions":[],"source_references":[]})
        item["source_references"]=sorted(set(item["source_references"]+v["source_references"]))
        if not any(x["sha256"]==v["sha256"] for x in item["versions"]):
            item["versions"].append({k:v[k] for k in ("source_template","source_version","source","sha256","bytes","start_sec","original_start_sec","duration_sec","sample_rate_hz","channels","bitrate_kbps","external_id","source_sha256","lufs","true_peak_dbtp","target_lufs_i","track_peak_limit_dbtp","fade_in_ms","fade_out_ms")} | {"provenance":[{"template":v["source_template"],"version":v["source_version"],"source":v["source"],"source_sha256":v["source_sha256"],"start_sec":v["start_sec"],"original_start_sec":v["original_start_sec"],"audio_parameters":{"lufs":v["lufs"],"true_peak_dbtp":v["true_peak_dbtp"],"target_lufs_i":v["target_lufs_i"],"track_peak_limit_dbtp":v["track_peak_limit_dbtp"],"fade_in_ms":v["fade_in_ms"],"fade_out_ms":v["fade_out_ms"]}}]})
        else:
            existing=next(x for x in item["versions"] if x["sha256"]==v["sha256"])
            ref={"template":v["source_template"],"version":v["source_version"],"source":v["source"],"source_sha256":v["source_sha256"],"start_sec":v["start_sec"],"original_start_sec":v["original_start_sec"],"audio_parameters":{"lufs":v["lufs"],"true_peak_dbtp":v["true_peak_dbtp"],"target_lufs_i":v["target_lufs_i"],"track_peak_limit_dbtp":v["track_peak_limit_dbtp"],"fade_in_ms":v["fade_in_ms"],"fade_out_ms":v["fade_out_ms"]}}
            if ref not in existing["provenance"]: existing["provenance"].append(ref)
    # Stable order independent of template/profile ordering.
    ordered=sorted(tracks.values(),key=lambda x:x["track_id"])
    for i,t in enumerate(ordered,1): t["rotation_number"]=i
    out={"schema_version":"1.0.0","catalog_id":"vitrine_global_music_v1","rotation_policy":"single-device shuffle bag; one successful render consumes one song, no repeats within a cycle, boundary repeats prevented","song_count":len(ordered),"audio_version_count":sum(len(t["versions"]) for t in ordered),"unconnected_existing": [{"track_id":"pixabay:328624","declared_by":"COMMERCE-T4","reason":"Commerce T4 package declares no audio member; uses the already-shipped Restauration T2 version of the same Pixabay ID."}],"tracks":ordered}
    if out["song_count"]!=30 or out["audio_version_count"]!=31:
        raise SystemExit(f"Inventory mismatch: {out['song_count']} songs / {out['audio_version_count']} audio versions")
    OUT.write_text(json.dumps(out,ensure_ascii=False,indent=2)+"\n")
    print(f"Wrote {OUT.relative_to(ROOT)} songs={out['song_count']} versions={out['audio_version_count']}")
if __name__=="__main__":main()
