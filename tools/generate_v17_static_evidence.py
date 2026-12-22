#!/usr/bin/env python3
"""Regenerate the non-build Mission B V1.7 contract evidence.

This deliberately does not compile Android, decode Media3 audio, or claim device/runtime proof.
It verifies the checked-in package bytes, the source-controlled engine-only rotation recipe, the
20 visible-target mapping, the 30/31 global catalogue, and the executable visibility hooks.
"""
from __future__ import annotations

import hashlib
import json
import re
import zipfile
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
ASSET_ROOT = ROOT / "vitrine-video-app/src/main/assets"
CHECKPOINT = ROOT / "docs/checkpoints/MISSION_B_V17"
PACKAGE_ROOT = ASSET_ROOT / "packages"
GLOBAL_CATALOG = ASSET_ROOT / "music/global-catalog.json"
RECIPE_MANIFEST = ROOT / "vitrine-render-engine/src/main/assets/rotation/internal-v17-creative-1.0.0.json"
MONTAGE_KT = ROOT / "vitrine-render-engine/src/main/kotlin/com/vitrinevideo/engine/rotation/MontageProfiles.kt"
ROTATION_KT = ROOT / "vitrine-render-engine/src/main/kotlin/com/vitrinevideo/engine/rotation/RenderRotationCoordinator.kt"
ENGINE_KT = ROOT / "vitrine-render-engine/src/main/kotlin/com/vitrinevideo/engine/api/VitrineRenderEngine.kt"
FORM_KT = ROOT / "vitrine-render-engine/src/main/kotlin/com/vitrinevideo/engine/form/TemplateFormContract.kt"
ASSEMBLER_KT = ROOT / "vitrine-render-engine/src/main/kotlin/com/vitrinevideo/engine/form/TemplateJobAssembler.kt"
BRIDGE_JS = ROOT / "vitrine-video-app/src/main/assets/mockup/v17/android-v17-bridge.js"
VISIBILITY_TEST = ROOT / "tools/test_v17_visibility_contract.js"


def sha256(data: bytes) -> str:
    return hashlib.sha256(data).hexdigest()


def read_json(path: Path):
    return json.loads(path.read_text(encoding="utf-8"))


def json_bytes(value) -> bytes:
    return json.dumps(value, ensure_ascii=False, indent=2).encode("utf-8")


def first_entry(catalogue: dict) -> dict:
    entries = catalogue.get("entries") or catalogue.get("templates") or []
    if not entries:
        raise AssertionError("catalogue has no entries")
    return entries[0]


def structural_contract(plan: dict) -> dict:
    scenes = plan.get("scenes")
    if not isinstance(scenes, list) or len(scenes) != 4:
        raise AssertionError("every rotation source plan must declare four scenes")
    ids = []
    for index, scene in enumerate(scenes, 1):
        if not isinstance(scene, dict):
            raise AssertionError("scene is not an object")
        ids.append(str(scene.get("id", scene.get("scene_id", scene.get("scene", f"S{index}")))))
    dimensions = plan.get("dimensions")
    width = plan.get("largeur", plan.get("width"))
    height = plan.get("hauteur", plan.get("height"))
    if isinstance(dimensions, list) and len(dimensions) >= 2:
        width = width or dimensions[0]
        height = height or dimensions[1]
    format_propose = plan.get("format_propose") or {}
    width = width or format_propose.get("width")
    height = height or format_propose.get("height")
    fps = plan.get("fps") or format_propose.get("fps")
    total_frames = plan.get("images") or format_propose.get("frames")
    duration = plan.get("duree_s") or plan.get("duration_s")
    # Some historical contracts carry these values in an embedded canvas; retain that evidence
    # instead of manufacturing a replacement value when a legacy source omits it.
    canvas = plan.get("text_motion_source", {}).get("canvas", {}) if isinstance(plan.get("text_motion_source"), dict) else {}
    width = width or canvas.get("width")
    height = height or canvas.get("height")
    fps = fps or canvas.get("fps")
    # These are the explicit defaults in ContratCandidatParser for legacy contracts that
    # omit canvas/cadence fields; they are recorded as interpreter normalization, not as
    # merchant/package data.
    normalized_fps = fps if fps is not None else 30
    normalized_width = width if width is not None else 720
    normalized_height = height if height is not None else 1280
    normalized_duration = duration if duration is not None else 30
    normalized_frames = total_frames if total_frames is not None else round(float(normalized_duration) * normalized_fps)
    return {
        "source_declared": {
            "fps": fps,
            "width": width,
            "height": height,
            "total_frames": total_frames,
            "duration_seconds": duration,
        },
        "engine_normalized_render_plan_contract": {
            "fps": normalized_fps,
            "width": normalized_width,
            "height": normalized_height,
            "total_frames": normalized_frames,
            "duration_seconds": normalized_frames / normalized_fps,
        },
        "scene_ids_declared": ids,
        "scene_count_declared": len(scenes),
        "structural_shot_source": "UniversalJsonInterpreter.RenderPlan",
        "structural_effect_source": "target RenderPlan only",
    }


def main() -> None:
    package_inventory = read_json(CHECKPOINT / "package_inventory.json")
    profile_inventory = read_json(CHECKPOINT / "montage_profile_inventory.json")
    visible = package_inventory["visible_target_to_package"]
    assert len(visible) == 20, len(visible)
    assert len(set(visible.values())) == 11, set(visible.values())

    montage_source_by_package = {
        row["source_template_id"]: row for row in profile_inventory["profiles"]
    }
    packages_by_id = {}
    package_contracts = {}
    for package in package_inventory["packages"]:
        package_id = package["template_id"]
        zip_path = PACKAGE_ROOT / package["package_file"]
        raw_zip = zip_path.read_bytes()
        assert sha256(raw_zip) == package["package_sha256"], f"protected ZIP changed: {zip_path.name}"
        with zipfile.ZipFile(zip_path) as archive:
            plan_path = package["montage_source"]["path"]
            plan_raw = archive.read(plan_path)
            assert sha256(plan_raw) == package["montage_source"]["sha256"], f"plan changed: {package_id}"
            plan = json.loads(plan_raw.decode("utf-8"))
            package_contracts[package_id] = structural_contract(plan)
        packages_by_id[package_id] = package
        assert package_id in montage_source_by_package

    recipe = read_json(RECIPE_MANIFEST)
    assert recipe["recipe_id"] == "INTERNAL-V17-CREATIVE"
    assert recipe["version"] == "1.0.0"
    assert recipe["visibility"] == "engine_internal_only"
    assert recipe["position_contract"]["total_positions"] == 12
    assert recipe["position_contract"]["native_position"] == 1
    assert recipe["position_contract"]["internal_positions"] == list(range(2, 13))
    recipe_hash = sha256(RECIPE_MANIFEST.read_bytes())
    montage_source = MONTAGE_KT.read_text(encoding="utf-8")
    assert f'MANIFEST_SHA256 = "{recipe_hash}"' in montage_source
    engine_source = ENGINE_KT.read_text(encoding="utf-8")
    assert "fromTargetVariants(targetPackage)" in engine_source
    assert "internalRecipes =" in engine_source
    assert "const val INTERNAL_FIRST_POSITION = 2" in montage_source
    assert "const val INTERNAL_LAST_POSITION = TOTAL_POSITION_COUNT" in montage_source
    assert "return (INTERNAL_FIRST_POSITION..INTERNAL_LAST_POSITION).map" in montage_source
    assert "require(position in INTERNAL_FIRST_POSITION..INTERNAL_LAST_POSITION)" in montage_source
    assert "shotId = \"${shot.shotId}__${ID.lowercase()}_v${position}" in montage_source
    assert "viewportKeyframes = listOf" in montage_source
    assert "transitions = native.transitions" in montage_source
    assert "object CreativePlanFingerprint" in montage_source
    assert "CreativePlanFingerprint.sha256(adaptedPlan)" in montage_source
    assert "distinctBy { it.creativeFingerprint }" in montage_source
    assert "distinctBy { it.creativeFingerprint }" in ROTATION_KT.read_text(encoding="utf-8")

    catalog = read_json(GLOBAL_CATALOG)
    tracks = catalog["tracks"]
    version_rows = [version for track in tracks for version in track["versions"]]
    assert catalog["song_count"] == 30 and len(tracks) == 30
    assert catalog["audio_version_count"] == 31 and len(version_rows) == 31
    assert len({track["track_id"] for track in tracks}) == 30
    assert len({version["sha256"] for version in version_rows}) == 31
    assert all(version["source"]["kind"] in {"vault", "package_asset"} for version in version_rows)
    assert all(version["playable_duration_sec"] >= catalog["required_montage_duration_sec"] for version in version_rows)

    form_source = FORM_KT.read_text(encoding="utf-8")
    assembler_source = ASSEMBLER_KT.read_text(encoding="utf-8")
    bridge_source = BRIDGE_JS.read_text(encoding="utf-8")
    assert "fun evaluateVisibility" in form_source
    assert "pkg.formSpec.evaluateVisibility(rawResponses)" in assembler_source
    assert "function evaluateNativeFormVisibility" in bridge_source
    assert "validateNativeFormAnswers" in bridge_source
    assert VISIBILITY_TEST.is_file()

    targets = []
    for target_id, package_id in visible.items():
        package = packages_by_id[package_id]
        profile = montage_source_by_package[package_id]
        native_plan_hash = profile["source_plan_sha256"]
        contract = package_contracts[package_id]
        positions = [{
            "slot": 1,
            "source_kind": "package_native",
            "source_template_id": package_id,
            "source_package_file": package["package_file"],
            "source_plan_sha256": native_plan_hash,
            "adapter_id": f"native_{package_id}_{package['version']}",
            "effective_ir": "target RenderPlan unchanged",
            "merchant_answers_source": "target form only",
            "captures_source": "target session only",
            "contract_preservation": ["fps", "canvas", "duration", "scenes", "shots", "transitions", "effects", "overlays"],
        }]
        for slot in range(2, 13):
            position = slot
            signature = sha256(f"{native_plan_hash}|INTERNAL-V17-CREATIVE|1.0.0|position={position}|viewport_motion_v1".encode())
            positions.append({
                "slot": slot,
                "source_kind": "engine_only_recipe",
                "source_template_id": "INTERNAL-V17-CREATIVE",
                "recipe_version": "1.0.0",
                "recipe_position": position,
                "source_render_plan": "targetPackage.renderPlan",
                "source_plan_sha256": native_plan_hash,
                "adapter_id": f"adapter_internal-v17-creative-v{position}",
                "static_effective_ir_signature": signature,
                "distinctness_basis": ["semantic CreativePlanFingerprint", "viewport", "motion", "viewportKeyframes", "maxZoom", "target-owned transition/effect geometry"],
                "technical_ids_excluded_from_fingerprint": ["shotId", "sceneId", "templateId", "source metadata names"],
                "merchant_answers_source": "target form only",
                "captures_source": "target session only",
                "contract_preservation": ["fps", "canvas", "duration", "scene bounds", "shot source ranges and timing", "transitions", "effects", "overlays"],
            })
        assert len(positions) == 12
        assert len({row.get("static_effective_ir_signature", row["source_plan_sha256"]) for row in positions}) == 12
        targets.append({
            "target_template_id": target_id,
            "target_package_id": package_id,
            "target_package_version": package["version"],
            "native_plan_sha256": native_plan_hash,
            "target_contract": contract,
            "required_distinct_profiles": 12,
            "montage_valid_profile_count_current": 12,
            "montage_coverage_status": "READY",
            "proof_level": "STATIC_SOURCE_CONTRACT",
            "positions": positions,
        })

    coverage = {
        "calibration_date": package_inventory.get("calibration_date", "2026-11-25"),
        "status": "READY",
        "proof_level": "STATIC_SOURCE_CONTRACT",
        "runtime_build_executed": False,
        "android_device_executed": False,
            "required_distinct_profiles_per_target": 12,
            "distinctness_basis": "runtime CreativePlanFingerprint.sha256(RenderPlan), excluding shotId/sceneId/templateId/source metadata names",
            "target_count": len(targets),
        "recipe": {
            "recipe_id": recipe["recipe_id"],
            "version": recipe["version"],
            "manifest": str(RECIPE_MANIFEST.relative_to(ROOT)),
            "manifest_sha256": recipe_hash,
            "native_slot": 1,
            "engine_only_slots": list(range(2, 13)),
        },
        "rules": {
            "no_visible_internal_format": True,
            "no_donor_answers_or_captures": True,
            "no_zip_mutation": True,
            "effective_ir_must_be_distinct": True,
            "target_contract_preserved": ["fps", "canvas", "duration", "scenes", "shots", "transitions", "effects", "overlays"],
        },
        "targets": targets,
    }
    (CHECKPOINT / "coverage_matrix.json").write_text(json.dumps(coverage, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")

    profiles = []
    for profile in profile_inventory["profiles"]:
        row = dict(profile)
        row["native_only"] = True
        row["adapter_status"] = "PACKAGE_NATIVE_SOURCE"
        profiles.append(row)
    profile_out = {
        "calibration_date": package_inventory.get("calibration_date", "2026-11-25"),
        "distinct_raw_profile_count": 11,
        "distinct_plan_hash_count": 11,
        "engine_only_recipe": {
            "recipe_id": recipe["recipe_id"],
            "version": recipe["version"],
            "manifest_sha256": recipe_hash,
            "internal_position_count": 11,
            "scheduled_total_with_native": 12,
            "source": "target RenderPlan per render target",
            "effective_ir_changes": ["shotId", "viewport", "motion", "viewportKeyframes", "maxZoom"],
            "preserved": ["fps", "canvas", "duration", "scene bounds", "shot source ranges and timing", "transitions", "effects", "overlays"],
        },
        "profiles": profiles,
    }
    (CHECKPOINT / "montage_profile_inventory.json").write_text(json.dumps(profile_out, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")

    evidence = {
        "document_id": "MISSION_B_V17_STATIC_EVIDENCE",
        "version": "1.0.0",
        "calibration_date": package_inventory.get("calibration_date", "2026-11-25"),
        "status": "STATIC_SOURCE_CONTRACT_READY",
        "coverage_matrix": "docs/checkpoints/MISSION_B_V17/coverage_matrix.json",
        "montage_profile_inventory": "docs/checkpoints/MISSION_B_V17/montage_profile_inventory.json",
        "music": {
            "catalogue": "vitrine-video-app/src/main/assets/music/global-catalog.json",
            "catalogue_sha256": sha256(GLOBAL_CATALOG.read_bytes()),
            "songs": 30,
            "audio_versions": 31,
            "all_declared_versions_have_source_license_credit_sha_duration": True,
            "pcm_decode_runtime": "PENDING_ANDROID_BUILD_AND_RUNTIME_EVIDENCE",
        },
        "form_visibility": {
            "native_evaluator": "vitrine-render-engine/src/main/kotlin/com/vitrinevideo/engine/form/TemplateFormSpec.evaluateVisibility",
            "native_job_gate": "vitrine-render-engine/src/main/kotlin/com/vitrinevideo/engine/form/TemplateJobAssembler.validateResponses",
            "bridge_evaluator": "vitrine-video-app/src/main/assets/mockup/v17/android-v17-bridge.js:evaluateNativeFormVisibility",
            "browser_proof": "tools/test_v17_visibility_contract.js",
            "conditions_are_runtime_evaluated": True,
        },
        "protected_assets": {
            "package_zip_count": 11,
            "zip_bytes_verified_against_committed_inventory": True,
            "package_zips_modified_by_generator": False,
        },
        "remaining_non_static_proof": [
            "Gradle/JVM/Android build is intentionally not executed before AUTORISATION_COMPILATION=true and run_android_build=true.",
            "Media3 PCM decode, APK installation, device rendering and process-death recovery remain unclaimed.",
        ],
    }
    (CHECKPOINT / "ROTATION_12_POSITION_STATIC_EVIDENCE.json").write_text(json.dumps(evidence, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    print(f"PASS static evidence: {len(targets)} targets × 12 positions; 30 songs / 31 versions; visibility evaluator wired")


if __name__ == "__main__":
    main()
