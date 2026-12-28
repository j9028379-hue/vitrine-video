#!/usr/bin/env python3
"""Audit the final Android APK for T3 delivery assets and excluded demo media."""
import hashlib
import sys
import zipfile
from pathlib import Path

EXPECTED_TEMPLATE = "assets/packages/RESTAURATION-T3-1.0.0.zip"
EXPECTED_LIBRARY = "assets/music/RESTAURATION-T3/1.0.0/library.json"
EXPECTED_VAULTS = {
    f"assets/music/RESTAURATION-T3/1.0.0/{n:02d}.mp3.vault" for n in range(1, 5)
}
FORBIDDEN_EXTENSIONS = (".wav", ".mp4", ".mov", ".avi", ".mkv")
FORBIDDEN_PATH_PARTS = (
    "/fixtures/", "/test-fixtures/", "/golden/", "/demo/", "/demos/",
    "/screenshots/", "/proofs/", "/reports/", "/rushes/", "/simulation/",
)
# The official V17 Sandbox interface ships its own reference videos as product
# UI assets (never merchant footage, never fixtures). Strictly limited to the
# 49 files present in the Sandbox manifest with their exact path, size and
# SHA-256; every other video keeps the historical audit failing.
SANDBOX_REFERENCE_PREFIX = "assets/mockup/v17/scenes/assets/video/"
SANDBOX_REFERENCE_VIDEOS = {
    "assets/mockup/v17/scenes/assets/video/scenes/coiffure_beaute/coiffeur/T1/S1.mp4": ("36f6cbec83f7e9cabd4c6d29d6cb21c1bcf0bd61e0fa41a01cc3144e2b4971d4", 179601),
    "assets/mockup/v17/scenes/assets/video/scenes/coiffure_beaute/coiffeur/T1/S2.mp4": ("b4febe8963a9414050ee3ceda034a3c23c56f9c3637f830e1487bde8922ca0e9", 173992),
    "assets/mockup/v17/scenes/assets/video/scenes/coiffure_beaute/coiffeur/T1/S3.mp4": ("34c1b7e5fd6f4de2b6d101df8ef22cc1cdd0a697c0dd1b829f033f1f1050fe7d", 382309),
    "assets/mockup/v17/scenes/assets/video/scenes/coiffure_beaute/coiffeur/T1/S4.mp4": ("8f4d7e074f003c5f430f0b3992b1fe8c6d4fcd06e8f17287c76d098110d26891", 237967),
    "assets/mockup/v17/scenes/assets/video/scenes/coiffure_beaute/coiffeur/T2/S1.mp4": ("90393aaf81b7bc5244918ef4dfdaaa19f2e79e20cbfd27348d4b8ac04099d228", 525848),
    "assets/mockup/v17/scenes/assets/video/scenes/coiffure_beaute/coiffeur/T2/S2.mp4": ("47197dbe82e4499177111e2db0880481cf523e093328e7ae02fed7f2dae20bed", 370487),
    "assets/mockup/v17/scenes/assets/video/scenes/coiffure_beaute/coiffeur/T2/S4.mp4": ("5fe2ccb37166b0f5dda8e71b66135cca0b4e94c68605db6449a65db9e6ffb33a", 251933),
    "assets/mockup/v17/scenes/assets/video/scenes/coiffure_beaute/coiffeuse/T1/S1.mp4": ("4c70cd28ff0f63a268ab20f2ad6685c7801d11bad1738feac1fb5e9b655c4d1b", 184091),
    "assets/mockup/v17/scenes/assets/video/scenes/coiffure_beaute/coiffeuse/T1/S2.mp4": ("f0f222e3aba0b692b92e884f94942622ea5c63ae732946793dc00f1640cd919e", 252083),
    "assets/mockup/v17/scenes/assets/video/scenes/coiffure_beaute/coiffeuse/T1/S3.mp4": ("8f7a72d8f82667bc25192306a0337175f423bb17a2a074f92ec4967ca737481b", 237100),
    "assets/mockup/v17/scenes/assets/video/scenes/coiffure_beaute/coiffeuse/T1/S4.mp4": ("f15c22166bdb25a914f2a48e4293ed5821ab9990750850b689669d4e1d6f9b3d", 253483),
    "assets/mockup/v17/scenes/assets/video/scenes/coiffure_beaute/coiffeuse/T2/S1.mp4": ("8f476716c2f9eb3e0f03727adb4115ca8a595687851257e38af8f790c4443510", 519270),
    "assets/mockup/v17/scenes/assets/video/scenes/coiffure_beaute/coiffeuse/T2/S2.mp4": ("78b600d14a0799a28b0ce8af107b93813e488f0e851271b0e63ed9564629d8b6", 596827),
    "assets/mockup/v17/scenes/assets/video/scenes/coiffure_beaute/coiffeuse/T2/S3.mp4": ("72dbec25ec1ac015cae4f9ce2f40008539a9417b0f130c7a70473531cd80001f", 582710),
    "assets/mockup/v17/scenes/assets/video/scenes/coiffure_beaute/coiffeuse/T2/S4.mp4": ("0aa6d5a361c50bace475c783ad242a2ed5e414bbc4611500ec9d8b930cc58fa4", 309826),
    "assets/mockup/v17/scenes/assets/video/scenes/coiffure_beaute/estheticienne/T1/S1.mp4": ("ee2f0cd885f9b5b326ffb291218686f89657f22e1a1216e1d50b4fe6ea162a26", 233487),
    "assets/mockup/v17/scenes/assets/video/scenes/coiffure_beaute/estheticienne/T1/S2.mp4": ("a0ff00d34b20ea9b561442d1679692d73878ebe4045e82b90da2e42683f177fe", 199047),
    "assets/mockup/v17/scenes/assets/video/scenes/coiffure_beaute/estheticienne/T1/S3.mp4": ("7ed76bf0a9509864f20fad3a2596a89c6cadd161c4667a943824ab11b88fca3d", 489080),
    "assets/mockup/v17/scenes/assets/video/scenes/coiffure_beaute/estheticienne/T1/S4.mp4": ("8c8a8166933f8171264ae1560f6f23d4025028d3d0252e7744481400ffc702a7", 430457),
    "assets/mockup/v17/scenes/assets/video/scenes/coiffure_beaute/estheticienne/T2/S1.mp4": ("8c772c9e7f6e1bd923ab0fb89ed79255a4c8763598a2987a22e23259d68141c9", 258763),
    "assets/mockup/v17/scenes/assets/video/scenes/coiffure_beaute/estheticienne/T2/S2.mp4": ("abe21be34428bfcea66ea23ab3a9a139e1adf013092a4e90bb978c031218769a", 277876),
    "assets/mockup/v17/scenes/assets/video/scenes/coiffure_beaute/estheticienne/T2/S3.mp4": ("13b3fa81619e703b24ecf359f4c4a2eea14281e742680cf2465ab049fa28a9ad", 176272),
    "assets/mockup/v17/scenes/assets/video/scenes/coiffure_beaute/estheticienne/T2/S4.mp4": ("462336618419f14f87aea3e960971001dcfe2c3ac433dab127e934deb90cc7e0", 252728),
    "assets/mockup/v17/scenes/assets/video/scenes/commerce_general/T1/S1.mp4": ("ef3618324433f95f4129828e1edf33e0fc2454219af1f4248b9b13401958097d", 315584),
    "assets/mockup/v17/scenes/assets/video/scenes/commerce_general/T1/S2.mp4": ("1474beb4b6432db7892a2eeb4e210bf755aece39b0152d87a824b51913dc0146", 380502),
    "assets/mockup/v17/scenes/assets/video/scenes/commerce_general/T1/S3.mp4": ("712d43fadc7219d414a5996a555349be6b913524b03477a061f89228e2fc9d3b", 590561),
    "assets/mockup/v17/scenes/assets/video/scenes/commerce_general/T2/S1.mp4": ("c12eddbf1972afa4c5901aafe98caaea1cd8c5b4eadfdbb0a1bc7464dcdf269a", 522402),
    "assets/mockup/v17/scenes/assets/video/scenes/commerce_general/T2/S2.mp4": ("e0a64fcb8f47c71cc3d3a7f7f65480577c451a33bade53374894dfbae2a14e76", 532354),
    "assets/mockup/v17/scenes/assets/video/scenes/commerce_general/T2/S3.mp4": ("827ab2792089250415859356da0761bc3894301f923293d425c2dcb959edf8f6", 539025),
    "assets/mockup/v17/scenes/assets/video/scenes/commerce_general/T3/S1.mp4": ("737705a0e6264346af9d8c717d0143a29bcbf8a53c6170909bec77ab2204f285", 236251),
    "assets/mockup/v17/scenes/assets/video/scenes/commerce_general/T3/S2.mp4": ("bdd8a86ac62ca909db2fb245ef4f21cd9f9df96b92014ff6bf5467f60b30d2f1", 270183),
    "assets/mockup/v17/scenes/assets/video/scenes/commerce_general/T3/S3.mp4": ("8696c8ec0f311d6f1fd0243e4ebe106a1c31407b89fff7de3017c5648a571e15", 490561),
    "assets/mockup/v17/scenes/assets/video/scenes/commerce_general/T4/S1.mp4": ("878e5125c200e66e6f9dd4245bfd8a3b501f9e85f734f565423143f2e8059ca3", 366609),
    "assets/mockup/v17/scenes/assets/video/scenes/commerce_general/T4/S2.mp4": ("0997b3b26d0000d9323218c4b32902d7f97d7d865be742f83a52b584d21c5002", 425174),
    "assets/mockup/v17/scenes/assets/video/scenes/commerce_general/T4/S3.mp4": ("02db26737c008d541d5f77b25e8b218ff6086594fc8ce0d058725b5311704e24", 520078),
    "assets/mockup/v17/scenes/assets/video/scenes/restauration/T1/S1.mp4": ("dc6b588416f7e08fd1c827425aee02e4df5cdb9c28cc18b07d82c04e1b7903c9", 223647),
    "assets/mockup/v17/scenes/assets/video/scenes/restauration/T1/S3.mp4": ("73e4f01f3969e5ba12a6623eb9a441d759dd4ceb1564cd3041bbe213c5d83631", 271437),
    "assets/mockup/v17/scenes/assets/video/scenes/restauration/T1/S4.mp4": ("970d68d45dc920cf950c2bb29800ad17338392d7e3d87dd5c5f27da14cbdd3c5", 312685),
    "assets/mockup/v17/scenes/assets/video/scenes/restauration/T2/S1.mp4": ("02a603099258b1522d09e2c50d8445876ef0ebe97c53b339190f11fcb6222e7c", 179627),
    "assets/mockup/v17/scenes/assets/video/scenes/restauration/T2/S2.mp4": ("63855fe25de5b81db74dc537490a56236a8f093781dff6e761431d7ace533427", 376632),
    "assets/mockup/v17/scenes/assets/video/scenes/restauration/T2/S3.mp4": ("3220dac3d400bfe1f6ce024673f39afbd887d001a2153c3c3ff5a3725a9c8045", 247737),
    "assets/mockup/v17/scenes/assets/video/scenes/restauration/T2/S4.mp4": ("b95a3b2361e221c6486ddc5c8365739d78455293fadd1218afae726d8d9186eb", 260368),
    "assets/mockup/v17/scenes/assets/video/scenes/restauration/T3/S1.mp4": ("faca765da8d29e9a3c2a39098168b68fd23710a4a758a6f49384d4f7cb0bce8a", 213209),
    "assets/mockup/v17/scenes/assets/video/scenes/restauration/T3/S2.mp4": ("c2c154afdebfb3ab233048740c44fe0a9bc69f611426062981df3ec4a8cb2333", 365631),
    "assets/mockup/v17/scenes/assets/video/scenes/restauration/T3/S3.mp4": ("b5b37e7b344f624c6ba06b0dea7f87209a8bd9b85f96b4bbf2e5e8d7afaa7820", 191344),
    "assets/mockup/v17/scenes/assets/video/scenes/restauration/T3/S4.mp4": ("a8068f5ea9e887a771dd6ad03d48fa7341827d1c4a0779f4402cbc3958ce170f", 130842),
    "assets/mockup/v17/scenes/assets/video/scenes/restauration/T4/S1.mp4": ("ea756668d9b62bda7393da025d0cac15f3cc22b6a93ad38b3f5720675092d277", 172808),
    "assets/mockup/v17/scenes/assets/video/scenes/restauration/T4/S2.mp4": ("7cfbfa688284af00cb11a10738985da782616bcc1fe9247a9ac63127388db310", 161398),
    "assets/mockup/v17/scenes/assets/video/scenes/restauration/T4/S4.mp4": ("68bedb48e65c78c7b29f261e5c747de14764082777ec32aff597bb0986874e3a", 277796),
}

REPORT = Path("ci-artifacts/RESTAURATION_T3_APK_AUDIT.txt")
BEAUTY_GUIDE_AUDIO = {
    f"assets/mockup/assets/audio/b1-{voice}-scene{scene}-guide.mp3"
    for voice in ("coiffeur", "estheticienne") for scene in range(1, 5)
} | {
    f"assets/mockup/assets/audio/b2-coiffeur-scene{scene}-guide.mp3"
    for scene in range(1, 5)
} | {
    f"assets/mockup/assets/audio/b4-commun-scene{scene}-guide-v2.mp3"
    for scene in range(1, 5)
}


def sha(data: bytes) -> str:
    return hashlib.sha256(data).hexdigest()


def main() -> None:
    if len(sys.argv) != 2:
        raise SystemExit("usage: verify_restauration_t3_apk.py <release.apk>")
    apk = Path(sys.argv[1])
    if not apk.is_file() or apk.stat().st_size == 0:
        raise SystemExit("release APK is missing or empty")
    checks = []
    def check(label: str, valid: bool) -> None:
        checks.append((label, bool(valid)))
        if not valid:
            raise SystemExit(f"FAIL {label}")

    with zipfile.ZipFile(apk) as bundle:
        names = bundle.namelist()
        check("APK ZIP integrity", bundle.testzip() is None)
        # The 49 official Sandbox reference videos: exact path, size and SHA-256.
        for name, (expected_sha, expected_size) in sorted(SANDBOX_REFERENCE_VIDEOS.items()):
            if name not in names:
                raise SystemExit(f"FAIL Sandbox reference video absent de l'APK: {name}")
            data = bundle.read(name)
            if len(data) != expected_size:
                raise SystemExit(f"FAIL Sandbox reference video {name}: taille {len(data)} != {expected_size}")
            if sha(data) != expected_sha:
                raise SystemExit(f"FAIL Sandbox reference video {name}: SHA-256 mismatch")
        video_candidates = [n for n in names if n.lower().endswith(FORBIDDEN_EXTENSIONS)]
        unlisted = [n for n in video_candidates if n not in SANDBOX_REFERENCE_VIDEOS]
        check("exactly the 49 official Sandbox reference videos are whitelisted (path, size, SHA-256); every other video is rejected",
              len(video_candidates) == len(SANDBOX_REFERENCE_VIDEOS) and not unlisted)
        check("T3 production package embedded", EXPECTED_TEMPLATE in names)
        check("T3 internal music manifest embedded", EXPECTED_LIBRARY in names)
        vaults = {n for n in names if n.startswith("assets/music/RESTAURATION-T3/1.0.0/") and n.endswith(".mp3.vault")}
        check("exactly four T3 sealed music tracks embedded", vaults == EXPECTED_VAULTS)
        t3_package = bundle.read(EXPECTED_TEMPLATE)
        check("embedded T3 package has expected selective ZIP signature", t3_package[:4] == b"PK\x03\x04")
        check("no raw MP3 in music asset tree", not any(n.startswith("assets/music/") and n.lower().endswith(".mp3") for n in names))
        forbidden = [n for n in names if (n.lower().endswith(FORBIDDEN_EXTENSIONS) and n not in SANDBOX_REFERENCE_VIDEOS)
                     or any(part in ("/" + n.lower()) for part in FORBIDDEN_PATH_PARTS)]
        check("no videos, WAV demos, fixtures, screenshots, proofs or reports", not forbidden)
        # Audio instructional guides are part of the established merchant guide UX;
        # approved music is only shipped as authenticated .vault blobs.
        guide_mp3 = [n for n in names if n.startswith("assets/mockup/assets/audio/") and n.lower().endswith(".mp3")]
        t3_guide_mp3 = [n for n in guide_mp3 if n.startswith("assets/mockup/assets/audio/r3-")]
        beauty_guide_mp3 = set(guide_mp3) & BEAUTY_GUIDE_AUDIO
        approved_v2 = {n for n in guide_mp3 if n.startswith("assets/mockup/assets/audio/b4-commun-scene") and n.endswith("-guide-v2.mp3")}
        check("all 16 approved Beauty guide audio files are bundled", beauty_guide_mp3 == BEAUTY_GUIDE_AUDIO)
        check("bundled MP3 files are approved guide audio (including exact T4 v2 names)",
              all(Path(n).name.endswith("-guide.mp3") or n in BEAUTY_GUIDE_AUDIO for n in guide_mp3)
              and approved_v2 == {n for n in BEAUTY_GUIDE_AUDIO if "/b4-commun-" in n})
        check("exactly four T3 guide recordings are present", len(t3_guide_mp3) == 4)
        check("no fixed/candidate voice folders in APK", not any("t3-voice-v1" in n.lower() or "t3-voice-candidates" in n.lower() for n in names))
        check("no source archive or non-production package ZIP", all(not n.lower().endswith(".zip") or n.startswith("assets/packages/") for n in names))
        package_sha = sha(t3_package)
        asset_listing = [n for n in names if n.startswith(("assets/packages/RESTAURATION-T3", "assets/music/RESTAURATION-T3/1.0.0/", "assets/mockup/assets/images/r3-", "assets/mockup/assets/audio/r3-"))]

    build_report = Path("docs/restauration_t3/BUILD_REPORT.txt").read_text(encoding="utf-8")
    expected_line = next((line for line in build_report.splitlines() if line.startswith("PACKAGE=")), "")
    expected_sha = expected_line.split("SHA256=")[-1] if "SHA256=" in expected_line else ""
    check("APK contains the exact audited T3 package build", bool(expected_sha) and package_sha == expected_sha)

    REPORT.parent.mkdir(parents=True, exist_ok=True)
    lines = [
        "RESTORATION-T3 RELEASE APK CONTENT AUDIT",
        f"APK={apk.name}", f"APK_BYTES={apk.stat().st_size}", f"APK_SHA256={sha(apk.read_bytes())}",
        f"EMBEDDED_T3_PACKAGE_SHA256={package_sha}", f"EMBEDDED_T3_PACKAGE_BYTES={len(t3_package)}",
        f"T3_SEALED_VAULT_COUNT={len(vaults)}", f"ALL_TEMPLATE_SCENE_GUIDE_AUDIO_COUNT={len(guide_mp3)}",
        f"T3_GUIDE_AUDIO_COUNT={len(t3_guide_mp3)}",
        "", "[T3_ASSET_INVENTORY]", *sorted(asset_listing), "", "[CHECKS]",
    ]
    lines.extend(f"{'PASS' if ok else 'FAIL'} {label}" for label, ok in checks)
    lines.append(f"TOTAL={len(checks)} PASS={sum(ok for _, ok in checks)} FAIL=0")
    REPORT.write_text("\n".join(lines) + "\n", encoding="utf-8")
    print(REPORT.read_text(encoding="utf-8"), end="")


if __name__ == "__main__":
    main()
