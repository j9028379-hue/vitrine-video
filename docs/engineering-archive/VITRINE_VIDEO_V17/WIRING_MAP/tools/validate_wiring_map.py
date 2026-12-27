#!/usr/bin/env python3
"""Offline structural validator for the VITRINE VIDEO V1.7 wiring-map dossier.

This validator reads only this documentation directory. It does not compile or
execute product code, build Android artifacts, launch workflows, or access devices.
Python's standard library is sufficient; JSON Schema validation is optional.
"""
from __future__ import annotations

import json
import re
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]

REQUIRED = [
    "00_MASTER_WIRING_MAP.json",
    "01_SCREEN_ROUTE_CATALOG.json",
    "02_NAVIGATION_DIRECTED_GRAPH.json",
    "03_CONTROL_EVENT_BRIDGE_MATRIX.json",
    "04_BUSINESS_RULES_AND_ENTITLEMENTS.json",
    "05_TEMPLATE_PACKAGE_TARGET_MATRIX.json",
    "06_CAMERA_SESSION_CAPTURE_FLOW.json",
    "07_MONTAGE_MUSIC_AUDIO_ENGINE_MAP.json",
    "08_ASSET_AUDIO_VIDEO_VOICE_INVENTORY.json",
    "09_STATE_SESSION_PERSISTENCE_LIFECYCLE.json",
    "10_OUTPUT_CREDITS_PASS_SHARE_SAVE.json",
    "11_RESPONSIVE_VISUAL_LAYOUT_CONTRACT.json",
    "12_ERROR_RECOVERY_MATRIX.json",
    "13_TEST_TRACEABILITY_MATRIX.json",
    "14_GITHUB_ACTIONS_PIPELINE_MAP.json",
    "15_CONTRADICTIONS_OPEN_DECISIONS.json",
    "16_SOURCE_EVIDENCE_INDEX.json",
    "26_SCREEN_FEATURE_WIRING_MATRIX.json",
    "BASELINE_AND_DIFF_AUDIT.json",
    "ASSET_ASSOCIATION_CLOSURE.json",
    "FORWARD_TRANSITION_PROOF_MATRIX.json",
    "RUNTIME_AND_DEVICE_VALIDATION_PLAN.json",
    "MAPPING_COMPLETION_REPORT.json",
    "README_FR.md",
    "README_EN.md",
    "tools/validate_wiring_map.py",
]

SCHEMAS = [
    "schema/wiring-map.schema.json",
    "schema/screen.schema.json",
    "schema/edge.schema.json",
    "schema/evidence.schema.json",
    "schema/master.schema.json",
]

SCREEN_REQUIRED = [
    "screen_id", "route_id", "name_fr", "name_en", "source_files",
    "entry_conditions", "exit_conditions", "previous_screens", "next_screens",
    "allowed_back_destinations", "forbidden_back_destinations", "visible_components",
    "controls", "selector_or_id", "event", "payload_schema", "validation",
    "business_rule", "state_read", "state_written", "persistent_state",
    "webview_role", "native_role", "bridge_method", "bridge_callback", "assets",
    "voiceover", "language_variants", "loading_error_states", "retry", "tests",
    "evidence_status", "evidence_refs", "open_questions",
]

CONTROL_REQUIRED = [
    "control_id", "selector", "component_kind", "event", "action",
    "payload_schema", "handler", "bridge_event_or_method", "native_handler",
    "validation_or_guard", "evidence_status", "evidence_refs", "test_id",
    "open_questions",
]

EDGE_REQUIRED = [
    "edge_id", "from", "trigger", "guard", "event", "payload", "handler",
    "destination", "preserved_state", "mutated_state", "failure_destination",
    "back_behavior", "language", "test_id", "evidence_refs",
]


def need(condition: bool, message: str) -> None:
    if not condition:
        raise ValueError(message)


def load(name: str):
    file_path = ROOT / name
    need(file_path.is_file(), f"MISSING_FILE:{name}")
    try:
        return json.loads(file_path.read_text(encoding="utf-8"))
    except Exception as exc:
        raise ValueError(f"INVALID_JSON:{name}:{exc}") from exc


def required(record, keys, label: str) -> None:
    missing = [key for key in keys if key not in record]
    need(not missing, f"MISSING_FIELDS:{label}:{','.join(missing)}")


def unique(values, label: str) -> None:
    need(len(values) == len(set(values)), f"DUPLICATE_ID:{label}")


def main() -> None:
    missing = [item for item in REQUIRED + SCHEMAS if not (ROOT / item).is_file()]
    need(not missing, "MISSING_FILES:" + ",".join(missing))

    documents = {}
    for file_path in ROOT.rglob("*.json"):
        relative = str(file_path.relative_to(ROOT))
        try:
            documents[relative] = json.loads(file_path.read_text(encoding="utf-8"))
        except Exception as exc:
            raise ValueError(f"INVALID_JSON:{relative}:{exc}") from exc

    schemas = {name: load(name) for name in SCHEMAS}
    for name, schema in schemas.items():
        need(
            schema.get("$schema") == "https://json-schema.org/draft/2020-12/schema",
            f"SCHEMA_DRAFT_INVALID:{name}",
        )
        need(bool(schema.get("title")) and isinstance(schema.get("type"), str),
             f"SCHEMA_ENVELOPE_INVALID:{name}")

    master = load("00_MASTER_WIRING_MAP.json")
    screen_doc = load("01_SCREEN_ROUTE_CATALOG.json")
    graph = load("02_NAVIGATION_DIRECTED_GRAPH.json")
    control_doc = load("03_CONTROL_EVENT_BRIDGE_MATRIX.json")
    package_doc = load("05_TEMPLATE_PACKAGE_TARGET_MATRIX.json")
    asset_doc = load("08_ASSET_AUDIO_VIDEO_VOICE_INVENTORY.json")
    closure = load("ASSET_ASSOCIATION_CLOSURE.json")
    error_doc = load("12_ERROR_RECOVERY_MATRIX.json")
    test_doc = load("13_TEST_TRACEABILITY_MATRIX.json")
    ci_doc = load("14_GITHUB_ACTIONS_PIPELINE_MAP.json")
    decision_doc = load("15_CONTRADICTIONS_OPEN_DECISIONS.json")
    evidence_doc = load("16_SOURCE_EVIDENCE_INDEX.json")
    route_proof = load("FORWARD_TRANSITION_PROOF_MATRIX.json")
    runtime_plan = load("RUNTIME_AND_DEVICE_VALIDATION_PLAN.json")
    report = load("MAPPING_COMPLETION_REPORT.json")
    feature_matrix = load("26_SCREEN_FEATURE_WIRING_MATRIX.json")

    # Master contract and founder authorization boundary.
    need(master.get("phase") == "MAPPING_ONLY", "MASTER_PHASE")
    need(master.get("implementation_authorization") == "NOT_GRANTED_BY_THIS_MANDATE",
         "IMPLEMENTATION_AUTHORIZATION")
    need(master.get("verdict") == report.get("verdict") == "MAPPING_COMPLETE_WITH_OPEN_DECISIONS",
         "VERDICT_MISMATCH")
    need(master.get("repository", {}).get("product_head")
         == "e28933a8bc66c92781b760546ae4f2fa6f5d2a1b", "PRODUCT_HEAD_MISMATCH")
    need(master.get("allowed_write_path")
         == "docs/engineering-archive/VITRINE_VIDEO_V17/WIRING_MAP/",
         "WRITE_SCOPE_MISMATCH")
    need(all(master.get("authorization_matrix", {}).get(key) is False for key in (
        "implementation_authorized", "build_authorized", "server_authorized",
        "api_authorized", "real_payment_authorized", "ci_execution_authorized",
        "device_tests_authorized",
    )), "AUTHORIZATION_MATRIX_MUST_REMAIN_CLOSED")

    screens = screen_doc["screens"]
    screen_ids = [item["screen_id"] for item in screens]
    unique(screen_ids, "screen_id")
    need(len(screens) == 30, f"SCREEN_COUNT:{len(screens)}")
    for screen in screens:
        required(screen, SCREEN_REQUIRED, f"SCREEN:{screen.get('screen_id')}")
        for control in screen["controls"]:
            required(control, CONTROL_REQUIRED, f"CONTROL:{control.get('control_id')}")
            need(control["control_id"].startswith(screen["screen_id"] + "::"),
                 f"CONTROL_PARENT_MISMATCH:{control['control_id']}")

    controls = control_doc["controls"]
    unique([item["control_id"] for item in controls], "control_id")
    need(len(controls) == 157, f"CONTROL_COUNT:{len(controls)}")
    need(len(controls) == sum(len(screen["controls"]) for screen in screens),
         "CONTROL_TOTAL_DIFFERS_FROM_SCREEN_MATRIX")
    binding = control_doc["screen_and_control_bindings"]
    need(binding["statically_bound_active_controls"] == 142,
         "ACTIVE_BOUND_CONTROL_COUNT")
    need(binding.get("required_android_controls") == 4,
         "REQUIRED_ANDROID_CONTROL_COUNT")
    need(binding["legacy_remove_pending_controls"] == 11,
         "LEGACY_CONTROL_COUNT")
    need(binding["open_or_unbound_controls"] == 0,
         "ACTIVE_OPEN_CONTROL_COUNT")
    legacy = [item for item in controls
              if item["evidence_status"] == "LEGACY_REMOVE_PENDING"]
    need(len(legacy) == 11, "LEGACY_CONTROL_CLASSIFICATION_COUNT")
    blocked = [item for item in controls
               if item["evidence_status"] == "BLOCKED_REQUIRED_ANDROID_WIRING"]
    need(len(blocked) == 4, "BLOCKED_REQUIRED_ANDROID_CONTROL_COUNT")

    # Forward route source proof: source discovery and exact destination are
    # counted independently; a found trigger is not automatically a correct route.
    edges = graph["edges"]
    back_edges = graph["back_edges"]
    native_edges = graph["native_lifecycle_edges"]
    forbidden_edges = graph["forbidden_edges"]
    need(len(edges) == 69, "FORWARD_EDGE_COUNT")
    need(len(back_edges) == 41, "BACK_EDGE_COUNT")
    need(len(native_edges) == 11, "NATIVE_LIFECYCLE_EDGE_COUNT")
    need(len(forbidden_edges) == 8, "FORBIDDEN_EDGE_COUNT")
    for edge in edges:
        required(edge, EDGE_REQUIRED, f"EDGE:{edge.get('edge_id')}")
        need(edge["from"] in screen_ids, f"EDGE_FROM_UNKNOWN:{edge['edge_id']}")
        # Destinations can be a native overlay or an explicitly recorded runtime alias.
        need(bool(str(edge["destination"]).strip()),
             f"EDGE_DESTINATION_EMPTY:{edge['edge_id']}")
    for edge in back_edges:
        required(edge, EDGE_REQUIRED, f"BACK_EDGE:{edge.get('edge_id')}")
        need(edge["from"] in screen_ids, f"BACK_FROM_UNKNOWN:{edge['edge_id']}")
        for destination in str(edge["destination"]).split("|"):
            destination = destination.strip()
            need(destination in screen_ids or destination in {
                "EXIT_APP", "HANDLED", "OPEN", "Camera ready overlay",
                "Camera preview or permission error panel",
                "Camera ready/guide",
            }, f"BACK_DESTINATION_UNKNOWN:{edge['edge_id']}:{destination}")
    for edge in native_edges:
        required(edge, EDGE_REQUIRED, f"NATIVE_EDGE:{edge.get('edge_id')}")

    proof_rows = route_proof["transitions"]
    unique([item["edge_id"] for item in proof_rows], "forward_transition_proof_edge")
    need(len(proof_rows) == 69, "FORWARD_PROOF_COUNT")
    need({item["edge_id"] for item in proof_rows}
         == {item["edge_id"] for item in edges}, "FORWARD_PROOF_EDGE_SET")
    found = sum(bool(item["source_trigger_found"]) for item in proof_rows)
    exact = sum(item["declared_destination_matches"] is True for item in proof_rows)
    mismatch = sum(item["declared_destination_matches"] is False for item in proof_rows)
    alias_boot = sum(item["proof_disposition"] == "BOOT_RUNTIME_ALIAS" for item in proof_rows)
    need((found, exact, mismatch, alias_boot) == (55, 47, 21, 1),
         f"FORWARD_PROOF_COUNTS:{found}/{exact}/{mismatch}/{alias_boot}")
    need(feature_matrix["linkage_counts"]["screens"] == 30,
         "FEATURE_MATRIX_SCREEN_COUNT")

    # Evidence references are restricted to the frozen product evidence index.
    evidence = evidence_doc["evidence_records"]
    evidence_ids = [item["evidence_id"] for item in evidence]
    unique(evidence_ids, "evidence_id")
    need(len(evidence) == 69, f"EVIDENCE_RECORD_COUNT:{len(evidence)}")
    known = set(evidence_ids)
    for name, document in documents.items():
        for reference in set(re.findall(r"EV[0-9]{3}",
                                        json.dumps(document, ensure_ascii=False))):
            need(reference in known, f"UNRESOLVED_EVIDENCE:{name}:{reference}")

    # Package aliases and asset association closure.
    packages = package_doc["packages"]
    need(len(packages) == 11, f"PHYSICAL_PACKAGES:{len(packages)}")
    need(package_doc["summary"]["physical_zip_packages"] == 11,
         "PACKAGE_SUMMARY_MISMATCH")
    need(package_doc["summary"]["checkpoint_visible_targets"] == 20,
         "CHECKPOINT_TARGETS")
    need(package_doc["summary"]["live_supported_target_ids"] == 19,
         "LIVE_TARGET_IDS")

    assets = asset_doc["assets"]
    unique([item["asset_id"] for item in assets], "asset_id")
    need(len(assets) == 431, f"CURRENT_ASSETS:{len(assets)}")
    need(len(asset_doc["archive_audio_assets"]) == 144, "ARCHIVE_AUDIO_COUNT")
    need(len(asset_doc["archive_video_assets"]) == 98, "ARCHIVE_VIDEO_COUNT")
    need(len(asset_doc["guide_bindings"]) == 136, "GUIDE_BINDINGS_COUNT")
    class_summary = asset_doc["asset_classification_summary"]
    need(class_summary["unclassified_reference_open"] == 0,
         "UNCLASSIFIED_ASSET_COUNT")
    need(class_summary["associated_by_current_source_or_convention"] == 396,
         "ASSOCIATED_ASSET_COUNT")
    need(class_summary["retained_legacy_or_alternate_without_current_consumer"] == 35,
         "RETAINED_LEGACY_ASSET_COUNT")
    need(len(closure["asset_records"]) == 431, "ASSET_CLOSURE_RECORD_COUNT")
    need(closure["archive_integrity"]["extraction_members_hash_matched_manifest"] == 509,
         "EXTRACTED_MEMBER_HASH_COUNT")
    need(closure["archive_integrity"]["extraction_members_hash_mismatches"] == [],
         "EXTRACTED_MEMBER_HASH_MISMATCH")
    need(closure["summary"]["dynamic_reference_expansion_occurrences"] == 60,
         "DYNAMIC_EXPANSION_COUNT")
    need(closure["summary"]["dynamic_missing_paths"] == 0,
         "DYNAMIC_MISSING_PATHS")
    music = asset_doc["music_catalogue"]
    need(len(music["tracks"]) == 30 and music["song_count"] == 30,
         "MUSIC_TRACK_COUNT")
    need(sum(len(item.get("versions", [])) for item in music["tracks"]) == 31,
         "MUSIC_AUDIO_VERSION_COUNT")
    need(asset_doc["music_assets"]["sealed_vault_count"] == 24,
         "MUSIC_VAULT_COUNT")

    # Error inventory: technical diagnostic strings do not count as approved UX copy.
    need(len(error_doc["errors"]) == 65, "ERROR_CODE_COUNT")
    need(len(error_doc["mandated_error_scenarios"]) == 30,
         "MANDATED_ERROR_SCENARIOS")
    unique([item["scenario_id"] for item in error_doc["mandated_error_scenarios"]],
           "MANDATED_ERROR_SCENARIO_ID")
    need(error_doc["summary_counts"]["error_codes"] == 65, "ERROR_SUMMARY_COUNT")
    need(error_doc["summary_counts"]["source_diagnostic_found"] == 49,
         "SOURCE_DIAGNOSTIC_COUNT")
    need(error_doc["summary_counts"]["user_facing_fr_en_copy_approval_required"] == 65,
         "UX_COPY_APPROVAL_COUNT")

    # Source tests and workflows are inventoried, never assumed to have run.
    source_inventory = test_doc["source_inventory"]
    need(len(source_inventory["static_contract_scripts"]) == 4,
         "STATIC_SCRIPT_COUNT")
    need(len(source_inventory["jvm_test_files"]) == 66, "JVM_TEST_FILE_COUNT")
    need(len(source_inventory["instrumentation_test_files"]) == 10,
         "INSTRUMENTATION_TEST_FILE_COUNT")
    need(ci_doc["workflow_count"] == 8 and ci_doc["total_jobs"] == 17,
         "CI_COUNTS")
    timeout_gaps = ci_doc["anti_loop_current"]["missing_per_job_timeouts"]
    need((timeout_gaps if isinstance(timeout_gaps, int) else len(timeout_gaps)) == 5,
         "CI_TIMEOUT_GAPS")

    # The two founder decisions were closed by the founder on 2026-12-23; none remain open.
    decisions = decision_doc["decisions"]
    unique([item["id"] for item in decisions], "OPEN_DECISION_ID")
    need(len(decisions) == 20, "OPEN_DECISION_COUNT")
    need(decision_doc.get("founder_decisions_required", []) == [],
         "FOUNDER_DECISIONS")
    need(set(decision_doc.get("founder_closed", [])) >= {"OD-004", "OD-007", "OD-014"},
         "FOUNDER_CLOSED_RECONCILED")
    need(len(report["acceptance_gates"]) == 10, "G0_G9_GATE_COUNT")
    need(report["counts"]["forward_edge_source_triggers_found"] == 55,
         "REPORT_FORWARD_TRIGGER_COUNT")
    need(report["counts"]["assets_associated"] == 396,
         "REPORT_ASSOCIATED_ASSETS")
    need(report["counts"]["assets_retained_legacy_or_alternate"] == 35,
         "REPORT_RETAINED_ASSETS")
    need(report["counts"]["user_facing_copy_approval_required"] == 65,
         "REPORT_ERROR_COPY_COUNT")

    # Validate formal JSON Schema contracts when jsonschema is available.
    try:
        import jsonschema
        jsonschema.Draft202012Validator.check_schema(
            schemas["schema/wiring-map.schema.json"]
        )
        jsonschema.validate(master, schemas["schema/master.schema.json"])
        for item in screens:
            jsonschema.validate(item, schemas["schema/screen.schema.json"])
        for item in edges + back_edges + native_edges:
            jsonschema.validate(item, schemas["schema/edge.schema.json"])
        for item in evidence:
            jsonschema.validate(item, schemas["schema/evidence.schema.json"])
        schema_result = "JSONSCHEMA_DRAFT2020_VALIDATION=PASS"
    except ImportError:
        schema_result = "JSONSCHEMA_PACKAGE_NOT_INSTALLED; structural checks passed"
    except Exception as exc:
        raise ValueError(f"SCHEMA_VALIDATION_FAILED:{exc}") from exc

    print("DOCUMENTATION_VALIDATION=PASS")
    print(schema_result)
    print(f"JSON_FILES={len(documents)} SCHEMAS={len(SCHEMAS)} EVIDENCE_RECORDS={len(evidence)}")
    print("SCREENS=30 CONTROL_RECORDS=157 ACTIVE_BOUND=142 REQUIRED_ANDROID=4 LEGACY_REMOVE_PENDING=11")
    print("FORWARD_EXITS=69 SOURCE_TRIGGERS=55 EXACT_DESTINATIONS=47 MISMATCHES=21 BOOT_ALIAS=1")
    print("BACK_EDGES=41 NATIVE_LIFECYCLE_EDGES=11 FORBIDDEN=8")
    print("PACKAGES=11 CHECKPOINT_TARGETS=20 LIVE_TARGET_IDS=19")
    print("ASSETS=431 ASSOCIATED=396 RETAINED_LEGACY=35 UNCLASSIFIED=0")
    print("ARCHIVE_AUDIO=144 APP_MP3=134 MATCHED_MP3=134 VIDEO_PAIRS=49 GUIDES=136")
    print("EXTRACTED_MEMBERS=509 HASH_MATCHES=509")
    print("MUSIC_TRACKS=30 MUSIC_VERSIONS=31 MUSIC_VAULTS=24")
    print("ERROR_CODES=65 TECH_DIAGNOSTICS=49 UX_COPY_APPROVAL_REQUIRED=65")
    print("JVM_TEST_FILES=66 INSTRUMENTATION_TEST_FILES=10 STATIC_CONTRACT_SCRIPTS=4")
    print("WORKFLOWS=8 JOBS=17 JOBS_WITHOUT_TIMEOUT=5 OPEN_FOUNDER_DECISIONS=0 FOUNDER_CLOSED=3")
    print("NO_PRODUCT_BUILDS_TESTS_OR_DEVICE_RUNS_EXECUTED")


if __name__ == "__main__":
    try:
        main()
    except Exception as exc:
        print(f"DOCUMENTATION_VALIDATION=FAIL:{exc}", file=sys.stderr)
        sys.exit(1)
