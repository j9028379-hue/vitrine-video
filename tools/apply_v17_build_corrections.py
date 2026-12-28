#!/usr/bin/env python3
"""Apply the reviewed branch corrections to the verified V17 source tree.

The Android build workflow intentionally compiles the independently verified
Drive archive, not the checkout's historical source tree.  This small,
fail-closed overlay is therefore the only place where branch corrections enter
that extracted tree.  Every target has an expected pre-correction SHA-256 so a
changed or substituted archive cannot be silently patched.
"""
from __future__ import annotations

import argparse
import hashlib
import shutil
from pathlib import Path

ARCHIVE_SHA256 = "67110d7c845fa4792c4772bc107ffbbc215ce640930d95ddf0680bec63fbf8ef"

# relative path: (SHA-256 in the supplied archive, SHA-256 of the reviewed
# corrected checkout file).  The checkout files are text-only corrections;
# all V17 media and protected native components remain owned by the archive.
CORRECTIONS = {
    "vitrine-video-app/src/main/kotlin/com/vitrinevideo/app/bridge/AssetWebRequestHandler.kt": (
        "dbc29227b344a55d163b40ca5356a2e09cbabcc30c335cb70395b81d5903b5fd",
        "b9da184c38b08e9f3b124b8dfe64a071b1ab257af0e623bf13be61c859931832",
    ),
    "vitrine-video-app/src/test/kotlin/com/vitrinevideo/app/AppIntegrationContractTest.kt": (
        "0bca46428a573a1284d16bd7dbbdf1d6182c17b5fa58beb948c7809b476e3c65",
        "5c930de4d89de29c0adad78659a94275d7c1b2d611017a2c3e452203b1cd950f",
    ),
    "vitrine-video-app/src/test/kotlin/com/vitrinevideo/app/BeautyCaptureFlowTest.kt": (
        "73a9e6fcc9f50dc80bbe8f0d47e47692277f043802a65ae1392ccd10f873d979",
        "039d92867e58535ae11c036c4f0c0b41ba2791d49a053f22548e010e07f95796",
    ),
    "vitrine-video-app/src/test/kotlin/com/vitrinevideo/app/CommerceFormatSelectionTest.kt": (
        "be33cc89326fc0f69ca9f6391207a132b239bc1a9821084a295bf38bf2ec04be",
        "b1393de8c3f2243822b0825a6381123c986f2680fb9c0a7f2f2f247ad24e950b",
    ),
    "vitrine-video-app/src/test/kotlin/com/vitrinevideo/app/RestaurationT1AppFlowTest.kt": (
        "d89af0cc065a8ace01a9a9173cb49739e962703a0e3d6866a827484e0899060b",
        "53d1213910fb46132c6264af9f86b91bf5b56958cf319cd7b55d210ccfc56641",
    ),
    "vitrine-video-app/src/test/kotlin/com/vitrinevideo/app/RestaurationT2AppFlowTest.kt": (
        "81a640190e71c272028351cc6ef5d4335336f88dafda1de5b9101aa3b1df3f6d",
        "cd47900e59efa4c969cc15507e5673b18bcfa8d56e2733250d976898678c70a7",
    ),
    "vitrine-video-app/src/test/kotlin/com/vitrinevideo/app/RestaurationT3AppFlowTest.kt": (
        "44c0319b06cc39e9d8ce9038caa16064ec900bcf23da2a431e5b9d04fd3c85e5",
        "2c2b372bed1341422dbbd05e469cee001a4439a94dc8ab6320dec2eb54d756ef",
    ),
    "vitrine-video-app/src/test/kotlin/com/vitrinevideo/app/RestaurationT5AppFlowTest.kt": (
        "17ca14665bc11291432974159b4df17453262e34fac82d0433babd9b8e5dcd20",
        "ad234fce031b06cde6a53fd308a28fcde6cb97e4ab5e2ce67b87c0a70ec27b94",
    ),
    "vitrine-video-app/src/test/kotlin/com/vitrinevideo/app/T2AppFlowTest.kt": (
        "b21e6a44c4d52a797df625c410e7e66b9c5680c5ca9bb7f1efb4996372d5fea1",
        "1e81bb2d2a5ddfdbfeb2ae731a30fda7ebd9b5d2529dc6ca5ce1204352dd80a3",
    ),
}


def sha256(path: Path) -> str:
    digest = hashlib.sha256()
    with path.open("rb") as stream:
        for block in iter(lambda: stream.read(1024 * 1024), b""):
            digest.update(block)
    return digest.hexdigest()


def apply(source_root: Path, checkout_root: Path, report: Path | None) -> None:
    source_root = source_root.resolve()
    checkout_root = checkout_root.resolve()
    commit_file = source_root / "COMMIT.txt"
    if not commit_file.is_file() or commit_file.read_text(encoding="utf-8").strip() != "4394ce11a5f3c4e63c30dbec97b0a37c0a31be49":
        raise SystemExit("Refusing corrections: extracted source is not the authorized V17 commit")

    lines = [
        "V17 branch correction overlay",
        f"source_root={source_root}",
        f"source_archive_sha256={ARCHIVE_SHA256}",
        "",
    ]
    for relative, (expected_archive, expected_corrected) in CORRECTIONS.items():
        source = source_root / relative
        corrected = checkout_root / relative
        if not source.is_file():
            raise SystemExit(f"Refusing corrections: archive target is missing: {relative}")
        actual_archive = sha256(source)
        if actual_archive != expected_archive:
            raise SystemExit(
                f"Refusing corrections: archive target changed: {relative}\n"
                f"expected={expected_archive}\nactual={actual_archive}"
            )
        if not corrected.is_file():
            raise SystemExit(f"Refusing corrections: reviewed checkout correction is missing: {relative}")
        actual_corrected = sha256(corrected)
        if actual_corrected != expected_corrected:
            raise SystemExit(
                f"Refusing corrections: checkout correction is not the reviewed file: {relative}\n"
                f"expected={expected_corrected}\nactual={actual_corrected}"
            )
        source.parent.mkdir(parents=True, exist_ok=True)
        shutil.copyfile(corrected, source)
        final = sha256(source)
        if final != expected_corrected:
            raise SystemExit(f"Correction copy verification failed: {relative}")
        lines.append(f"{relative}\n  archive_sha256={expected_archive}\n  corrected_sha256={expected_corrected}")

    if report is not None:
        report.parent.mkdir(parents=True, exist_ok=True)
        report.write_text("\n".join(lines) + "\n", encoding="utf-8")
    print("Applied %d fail-closed V17 corrections." % len(CORRECTIONS))
    for relative in CORRECTIONS:
        print(f"  {relative}")


def main() -> None:
    parser = argparse.ArgumentParser()
    parser.add_argument("source_root", type=Path)
    parser.add_argument("checkout_root", type=Path)
    parser.add_argument("--report", type=Path)
    args = parser.parse_args()
    apply(args.source_root, args.checkout_root, args.report)


if __name__ == "__main__":
    main()
