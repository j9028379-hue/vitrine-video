#!/usr/bin/env python3
"""Generate the Mission B V1.7 architecture map from the checked-out sources.

The map is deliberately source-derived: every runtime edge names a checked-in source file and
records its byte size/SHA-256. It is an inventory, not a claim that Android or a device executed.
"""
from __future__ import annotations

import hashlib
import json
import subprocess
from datetime import date
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
OUT = ROOT / "docs/checkpoints/MISSION_B_V17"


def sha256(path: Path) -> str:
    return hashlib.sha256(path.read_bytes()).hexdigest()


def source(path: str, role: str, symbols: list[str], responsibility: str) -> dict:
    file = ROOT / path
    if not file.is_file():
        raise FileNotFoundError(path)
    return {
        "path": path,
        "bytes": file.stat().st_size,
        "sha256": sha256(file),
        "role": role,
        "symbols": symbols,
        "responsibility": responsibility,
    }


def git(*args: str) -> str:
    return subprocess.check_output(["git", *args], cwd=ROOT, text=True).strip()


def package_inventory() -> tuple[list[dict], dict]:
    inventory = json.loads((OUT / "package_inventory.json").read_text(encoding="utf-8"))
    packages = []
    for row in inventory["packages"]:
        packages.append({
            "template_id": row["template_id"],
            "version": row["version"],
            "zip": f"vitrine-video-app/src/main/assets/packages/{row['package_file']}",
            "zip_sha256": row["package_sha256"],
            "questions": row.get("question_count"),
        })
    return packages, inventory["visible_target_to_package"]


def main() -> None:
    packages, visible_targets = package_inventory()
    paths = {
        "web_shell": source(
            "vitrine-video-app/src/main/assets/mockup/v17/android-v17-bridge.js",
            "WebView/native contract",
            ["evaluateNativeFormVisibility", "validateNativeFormAnswers", "requestRender", "requestRenderRetry", "receiveRender", "restoreSessionUi"],
            "Keeps the existing V1.7 routes and controls, evaluates visible form questions, correlates render/capture callbacks, and restores pending UI state.",
        ),
        "activity": source(
            "vitrine-video-app/src/main/kotlin/com/vitrinevideo/app/MainActivity.kt",
            "Android host",
            ["openSceneCamera", "launchRealMontageRender", "restoreSessionUiInWeb", "processHostRenderRequest", "processHostActionRequest", "processHostPaymentRequest"],
            "Owns the WebView, native overlays, four-scene capture flow, render callbacks, private result playback, local test-only output actions, and Pass ledger bridge.",
        ),
        "camera": source(
            "vitrine-video-app/src/main/kotlin/com/vitrinevideo/app/camera/CameraXSceneRecorder.kt",
            "CameraX capture",
            ["bindPreview", "startRecording", "stopRecording", "hasPermissions"],
            "Uses CameraX Preview/Recorder only, validates permissions/storage and returns completed scene takes.",
        ),
        "package_loader": source(
            "vitrine-render-engine/src/main/kotlin/com/vitrinevideo/engine/pkg/TemplatePackageLoader.kt",
            "Package loader",
            ["importZip", "load"],
            "Loads and verifies the physical merchant packages without mutating their ZIP bytes.",
        ),
        "form_contract": source(
            "vitrine-render-engine/src/main/kotlin/com/vitrinevideo/engine/form/TemplateFormContract.kt",
            "Form contract",
            ["TemplateFormSpec.evaluateVisibility", "TemplateFormParser", "RenderJobSchemaConstraints"],
            "Preserves target-package questions, optional flags, groups, display order and executable visibility conditions.",
        ),
        "job_assembler": source(
            "vitrine-render-engine/src/main/kotlin/com/vitrinevideo/engine/form/TemplateJobAssembler.kt",
            "RenderJob assembly",
            ["assemble", "validateResponses", "validateCaptures"],
            "Validates target answers and exactly four validated scene captures, omitting optional fields rather than inventing values.",
        ),
        "interpreter": source(
            "vitrine-render-engine/src/main/kotlin/com/vitrinevideo/engine/interpreter/UniversalJsonInterpreter.kt",
            "Universal interpreter",
            ["parsePartitionJson", "parseAudioProfileJson", "resolveAudioProfileForRender"],
            "Converts package JSON into the common RenderPlan/audio contract consumed by Media3.",
        ),
        "render_engine": source(
            "vitrine-render-engine/src/main/kotlin/com/vitrinevideo/engine/api/VitrineRenderEngine.kt",
            "Render orchestration",
            ["render", "validateGuidedSession", "commitAfterVerifiedRender", "writeMusicAlternativeFailure"],
            "Connects preflight, target-scoped reservations, alternative PCM decode, Media3 export, PostRender verification, credits and durable commit.",
        ),
        "media3_pipeline": source(
            "vitrine-render-engine/src/main/kotlin/com/vitrinevideo/engine/export/Media3RenderPipeline.kt",
            "Media3 export",
            ["execute", "executeLayered", "lastAudioMixTelemetry"],
            "Builds the Media3 composition, applies target plan geometry/effects and streams audio through the mixer.",
        ),
        "post_verify": source(
            "vitrine-render-engine/src/main/kotlin/com/vitrinevideo/engine/export/PostRenderVerifier.kt",
            "Post-render gate",
            ["verifyAndBuildReport"],
            "Rejects invalid/incomplete MP4 output before rotation or delivery state is committed.",
        ),
        "catalog": source(
            "vitrine-render-engine/src/main/kotlin/com/vitrinevideo/engine/audio/GlobalMusicCatalog.kt",
            "Global music catalogue",
            ["load", "materialize", "materializeAndDecodeWithAlternatives"],
            "Enforces 30 stable songs/31 integrated versions, source SHA verification and same-stableTrackId PCM alternatives.",
        ),
        "music_selector": source(
            "vitrine-render-engine/src/main/kotlin/com/vitrinevideo/engine/audio/MusicAlternativeSelector.kt",
            "Audio alternative selector",
            ["MusicAlternativeSelector.select", "MusicAlternativeExhaustedException"],
            "Records each materialization/PCM attempt and advances only within the same stableTrackId; exhaustion is an AUDIO_DECODE failure.",
        ),
        "pcm_decoder": source(
            "vitrine-render-engine/src/main/kotlin/com/vitrinevideo/engine/audio/PcmTrackDecoder.kt",
            "PCM decoder",
            ["decodeTo48kStereoPcm"],
            "Decodes compressed approved audio through MediaCodec into bounded 48 kHz stereo PCM.",
        ),
        "ducking": source(
            "vitrine-render-engine/src/main/kotlin/com/vitrinevideo/engine/audio/AudioDuckingEngine.kt",
            "Voice/music DSP",
            ["processInterleavedPcm16", "effectiveDuckGainDb", "maxPeakLinear"],
            "Applies smoothed voice-triggered ducking, records measured gains/margin and soft-limits output without flat clipping.",
        ),
        "audio_processor": source(
            "vitrine-render-engine/src/main/kotlin/com/vitrinevideo/engine/audio/VitrineAudioProcessor.kt",
            "Media3 audio processor",
            ["onConfigure", "queueInput", "telemetrySnapshot"],
            "Streams capture PCM plus selected music PCM into Media3 and exposes ducking/peak telemetry.",
        ),
        "montage_profiles": source(
            "vitrine-render-engine/src/main/kotlin/com/vitrinevideo/engine/rotation/MontageProfiles.kt",
            "Montage catalogue/adaptation",
            ["InternalMontageRecipe.fromTargetVariants", "CreativePlanFingerprint.sha256", "TemplateMontageCompatibilityRegistry.evaluate"],
            "Keeps native slot 1, creates eleven internal positions 2..12 from the target RenderPlan, and deduplicates by semantic creative fingerprint independent of technical IDs.",
        ),
        "rotation_coordinator": source(
            "vitrine-render-engine/src/main/kotlin/com/vitrinevideo/engine/rotation/RenderRotationCoordinator.kt",
            "Independent rotation coordinator",
            ["reserve", "commitAfterVerifiedRender", "release"],
            "Reserves montage and music independently per targetTemplateId, releases failed attempts and commits only verified output.",
        ),
        "rotation_store": source(
            "vitrine-render-engine/src/main/kotlin/com/vitrinevideo/engine/rotation/RotationStateStore.kt",
            "Durable rotation state",
            ["AndroidRotationStateStore", "reserveMontage", "reserveMusic", "recordVerifiedResult", "commit"],
            "Stores target-scoped reservations, result hashes and idempotent delivery rows in SQLite.",
        ),
        "entitlements": source(
            "vitrine-video-app/src/main/kotlin/com/vitrinevideo/app/flow/LocalTestEntitlementStore.kt",
            "TEST_ONLY local credits/Pass",
            ["beginOutput", "acceptOutput", "finishOperation", "resetGiftCredits"],
            "Keeps fictitious credits/Pass local and idempotent by videoId; it is not a backend or real payment implementation.",
        ),
        "private_video": source(
            "vitrine-video-app/src/main/kotlin/com/vitrinevideo/app/flow/LatestPrivateVideoStore.kt",
            "Private result store",
            ["save", "latest", "open"],
            "Maintains the app-private latest MP4 pointer and prevents public/gallery publication by default.",
        ),
        "camera_test": source(
            "vitrine-render-engine/src/main/kotlin/com/vitrinevideo/engine/capture/SceneCaptureValidator.kt",
            "Capture validation",
            ["validate", "SceneCaptureValidationSnapshot"],
            "Validates scene identity, SHA, duration, status and target/session ownership before render.",
        ),
    }

    source_hashes = {key: {"path": value["path"], "bytes": value["bytes"], "sha256": value["sha256"]} for key, value in paths.items()}
    architecture = {
        "document_id": "MISSION_B_V17_SYSTEM_INTERNAL_ARCHITECTURE_MAP",
        "version": "1.0.0",
        "generated_date": date.today().isoformat(),
        "generated_from": "checked-out source files and committed package inventories",
        "repository": {
            "name": "j9028379-hue/vitrine-video",
            "branch": git("branch", "--show-current"),
            "source_commit": git("rev-parse", "HEAD"),
            "working_tree": "CLEAN" if not git("status", "--porcelain") else "DIRTY",
        },
        "founder_boundaries": {
            "physical_package_count": len(packages),
            "visible_target_count": len(visible_targets),
            "camera_contract": ["S1", "S2", "S3", "S4"],
            "native_montage_slot": 1,
            "internal_montage_slots": list(range(2, 13)),
            "global_music_stable_song_count": 30,
            "global_music_version_count": 31,
            "no_backend_or_real_payment": True,
            "no_donor_answers_or_captures": True,
        },
        "physical_packages": packages,
        "visible_target_to_physical_package": visible_targets,
        "layers": [
            {
                "id": "v17_webview_shell",
                "sources": ["web_shell"],
                "receives_from": ["activity"],
                "sends_to": ["activity"],
                "contract": "Existing V1.7 routes/IDs/controls retained; native bridge is the only runtime boundary.",
            },
            {
                "id": "native_capture_and_session",
                "sources": ["activity", "camera", "camera_test", "package_loader", "form_contract", "job_assembler"],
                "receives_from": ["v17_webview_shell"],
                "sends_to": ["render_orchestrator", "v17_webview_shell"],
                "contract": "Target-owned answers plus four completed CameraX takes; guide Parle fort precedes each camera opening.",
            },
            {
                "id": "render_orchestrator",
                "sources": ["render_engine", "interpreter", "montage_profiles", "rotation_coordinator", "rotation_store"],
                "receives_from": ["native_capture_and_session"],
                "sends_to": ["audio_and_media3", "post_render_and_delivery"],
                "contract": "Reserve, preflight, render, verify, then commit; failed/retried attempts release without advancing cursors.",
            },
            {
                "id": "audio_and_media3",
                "sources": ["catalog", "music_selector", "pcm_decoder", "ducking", "audio_processor", "media3_pipeline"],
                "receives_from": ["render_orchestrator"],
                "sends_to": ["post_render_and_delivery"],
                "contract": "Same stableTrackId alternatives cover source/SHA/PCM failure; selected PCM is the only Media3 music input.",
            },
            {
                "id": "post_render_and_delivery",
                "sources": ["post_verify", "private_video", "entitlements", "activity"],
                "receives_from": ["render_orchestrator", "audio_and_media3"],
                "sends_to": ["v17_webview_shell", "rotation_store"],
                "contract": "Verified private MP4 and local TEST_ONLY output ledger; idempotent by videoId and no real PSP/backend.",
            },
        ],
        "runtime_paths": {
            "form_and_visibility": ["web_shell", "form_contract", "job_assembler"],
            "camera_s1_to_s4": ["web_shell", "activity", "camera", "camera_test"],
            "render_and_retry": ["web_shell", "activity", "render_engine", "rotation_coordinator", "post_verify"],
            "music_rotation_and_pcm_fallback": ["rotation_coordinator", "catalog", "music_selector", "pcm_decoder", "audio_processor"],
            "voice_music_ducking": ["audio_processor", "ducking", "media3_pipeline"],
            "private_result_and_credits": ["activity", "private_video", "entitlements", "web_shell"],
        },
        "source_hashes": source_hashes,
        "proof_sources": {
            "host_contracts": [
                "tools/test_v10_native_flow.js",
                "tools/test_v17_phase1.js",
                "tools/test_v17_remediation_contract.js",
                "tools/test_v17_visibility_contract.js",
            ],
            "jvm_contracts": [
                "vitrine-render-engine/src/test/kotlin/com/vitrinevideo/engine/MusicAlternativeSelectorTest.kt",
                "vitrine-render-engine/src/test/kotlin/com/vitrinevideo/engine/UniversalMontageCreativeFingerprintTest.kt",
                "vitrine-render-engine/src/test/kotlin/com/vitrinevideo/engine/T4AudioMixFidelityTest.kt",
                "vitrine-video-app/src/test/kotlin/com/vitrinevideo/app/LocalTestEntitlementStoreTest.kt",
            ],
            "static_inventories": [
                "docs/checkpoints/MISSION_B_V17/package_inventory.json",
                "docs/checkpoints/MISSION_B_V17/questionnaire_inventory.json",
                "docs/checkpoints/MISSION_B_V17/music_inventory.json",
            ],
        },
    }
    (OUT / "SYSTEM_INTERNAL_ARCHITECTURE_MAP.json").write_text(json.dumps(architecture, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")

    md = [
        "# Mission B V1.7 — cartographie interne système",
        "",
        f"> Générée depuis les sources réelles le **{architecture['generated_date']}**. Commit source observé : `{architecture['repository']['source_commit']}`. État de l’arbre au moment de la génération : `{architecture['repository']['working_tree']}`.",
        "",
        "## Frontières fondatrices",
        "",
        f"- **{len(packages)} packages physiques** et **{len(visible_targets)} cibles visibles** ; les alias visibles réutilisent un package physique sans créer de ZIP.",
        "- Capture native CameraX uniquement, quatre scènes `S1`, `S2`, `S3`, `S4`; le guide « Parle fort » est présenté avant chaque ouverture caméra.",
        "- Rotation montage : slot natif `1`, recette interne `2..12`; la distinction est calculée par `CreativePlanFingerprint` sémantique, sans dépendre des `shotId`/`sceneId`.",
        "- Rotation musique : 30 `stableTrackId`, 31 versions audio intégrées ; les alternatives d’un même titre ne créent pas de nouveaux slots.",
        "- Aucun backend, authentification distante, PSP ou paiement réel : les crédits/Pass restent TEST_ONLY et locaux.",
        "",
        "## Flux runtime",
        "",
        "```text",
        "WebView V1.7 → MainActivity/bridge → formulaire cible + quatre captures CameraX",
        "  → TemplateJobAssembler + RenderRotationCoordinator (réservations indépendantes)",
        "  → GlobalMusicCatalog + alternatives matériel/SHA/PCM → Media3RenderPipeline",
        "  → PostRenderVerifier → MP4 privé + crédits/Pass local → résultat HTML final",
        "  → commit SQLite seulement après vérification; échec/retry = release sans avancer.",
        "```",
        "",
        "## Tableau des couches",
        "",
        "| Couche | Sources | Contrat |",
        "|---|---|---|",
    ]
    for layer in architecture["layers"]:
        names = ", ".join(f"`{key}`" for key in layer["sources"])
        md.append(f"| `{layer['id']}` | {names} | {layer['contract']} |")
    md += [
        "",
        "## Points de preuve et limites",
        "",
        "- Les chemins de sources, symboles, tailles et SHA-256 sont dans `SYSTEM_INTERNAL_ARCHITECTURE_MAP.json`; ils sont régénérables par `tools/generate_v17_architecture_map.py`.",
        "- Les contrats Node/browser, les tests JVM, la construction Gradle/APK et la disponibilité appareil sont suivis séparément dans le rapport d’exécution final; cette carte ne transforme jamais une preuve statique en preuve runtime.",
        "- Un appareil/émulateur absent est documenté comme indisponible; aucune capture ou installation n’est simulée.",
        "",
        "## Sources principales",
        "",
    ]
    for key, value in paths.items():
        md.append(f"- `{key}` — `{value['path']}` — `{value['bytes']}` octets — `{value['sha256']}`")
    (OUT / "SYSTEM_INTERNAL_ARCHITECTURE_MAP.md").write_text("\n".join(md) + "\n", encoding="utf-8")
    print(f"PASS architecture map: {len(paths)} source nodes, {len(architecture['layers'])} layers, {len(visible_targets)} visible targets")


if __name__ == "__main__":
    main()
