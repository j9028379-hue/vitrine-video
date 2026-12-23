#!/usr/bin/env python3
"""Offline structural validator for the VITRINE VIDEO V1.7 wiring map.

The validator only reads this documentation folder. It does not build, compile,
import product code, launch Android, or execute product tests. Python standard
library is sufficient; jsonschema is used opportunistically when installed.
"""
from __future__ import annotations
import json
import re
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
REQUIRED = [
 "00_MASTER_WIRING_MAP.json","01_SCREEN_ROUTE_CATALOG.json","02_NAVIGATION_DIRECTED_GRAPH.json",
 "03_CONTROL_EVENT_BRIDGE_MATRIX.json","04_BUSINESS_RULES_AND_ENTITLEMENTS.json",
 "05_TEMPLATE_PACKAGE_TARGET_MATRIX.json","06_CAMERA_SESSION_CAPTURE_FLOW.json",
 "07_MONTAGE_MUSIC_AUDIO_ENGINE_MAP.json","08_ASSET_AUDIO_VIDEO_VOICE_INVENTORY.json",
 "09_STATE_SESSION_PERSISTENCE_LIFECYCLE.json","10_OUTPUT_CREDITS_PASS_SHARE_SAVE.json",
 "11_RESPONSIVE_VISUAL_LAYOUT_CONTRACT.json","12_ERROR_RECOVERY_MATRIX.json",
 "13_TEST_TRACEABILITY_MATRIX.json","14_GITHUB_ACTIONS_PIPELINE_MAP.json",
 "15_CONTRADICTIONS_OPEN_DECISIONS.json","16_SOURCE_EVIDENCE_INDEX.json",
 "MAPPING_COMPLETION_REPORT.json","README_FR.md","README_EN.md",
 "tools/validate_wiring_map.py"
]
SCHEMAS = [
 "schema/wiring-map.schema.json","schema/screen.schema.json","schema/edge.schema.json",
 "schema/evidence.schema.json","schema/master.schema.json"
]
SCREEN_REQUIRED = [
 "screen_id","route_id","name_fr","name_en","source_files","entry_conditions","exit_conditions",
 "previous_screens","next_screens","allowed_back_destinations","forbidden_back_destinations",
 "visible_components","controls","selector_or_id","event","payload_schema","validation",
 "business_rule","state_read","state_written","persistent_state","webview_role","native_role",
 "bridge_method","bridge_callback","assets","voiceover","language_variants",
 "loading_error_states","retry","tests","evidence_status","evidence_refs"
]
CONTROL_REQUIRED = [
 "control_id","selector","component_kind","event","action","payload_schema","handler",
 "bridge_event_or_method","native_handler","validation_or_guard","evidence_status",
 "evidence_refs","test_id","open_questions"
]
EDGE_REQUIRED = [
 "edge_id","from","trigger","guard","event","payload","handler","destination",
 "preserved_state","mutated_state","failure_destination","back_behavior","language",
 "test_id","evidence_refs"
]

def need(ok: bool, message: str) -> None:
    if not ok:
        raise ValueError(message)

def load(name: str):
    path = ROOT / name
    need(path.is_file(), f"MISSING_FILE:{name}")
    try:
        return json.loads(path.read_text(encoding="utf-8"))
    except Exception as exc:
        raise ValueError(f"INVALID_JSON:{name}:{exc}") from exc

def required(row, keys, label):
    missing = [key for key in keys if key not in row]
    need(not missing, f"MISSING_FIELDS:{label}:{','.join(missing)}")

def unique(values, label):
    need(len(values) == len(set(values)), f"DUPLICATE_ID:{label}")

def main() -> None:
    missing = [x for x in REQUIRED + SCHEMAS if not (ROOT / x).is_file()]
    need(not missing, "MISSING_FILES:" + ",".join(missing))
    docs = {}
    for path in ROOT.rglob("*.json"):
        rel = str(path.relative_to(ROOT))
        try:
            docs[rel] = json.loads(path.read_text(encoding="utf-8"))
        except Exception as exc:
            raise ValueError(f"INVALID_JSON:{rel}:{exc}") from exc

    schemas = {name: load(name) for name in SCHEMAS}
    for name, schema in schemas.items():
        need(schema.get("$schema") == "https://json-schema.org/draft/2020-12/schema",
             f"SCHEMA_DRAFT_INVALID:{name}")
        need(bool(schema.get("title")) and isinstance(schema.get("type"), str),
             f"SCHEMA_ENVELOPE_INVALID:{name}")

    master = load("00_MASTER_WIRING_MAP.json")
    route = load("01_SCREEN_ROUTE_CATALOG.json")
    graph = load("02_NAVIGATION_DIRECTED_GRAPH.json")
    control_doc = load("03_CONTROL_EVENT_BRIDGE_MATRIX.json")
    package_doc = load("05_TEMPLATE_PACKAGE_TARGET_MATRIX.json")
    asset_doc = load("08_ASSET_AUDIO_VIDEO_VOICE_INVENTORY.json")
    error_doc = load("12_ERROR_RECOVERY_MATRIX.json")
    test_doc = load("13_TEST_TRACEABILITY_MATRIX.json")
    ci_doc = load("14_GITHUB_ACTIONS_PIPELINE_MAP.json")
    evidence_doc = load("16_SOURCE_EVIDENCE_INDEX.json")
    open_doc = load("15_CONTRADICTIONS_OPEN_DECISIONS.json")
    report = load("MAPPING_COMPLETION_REPORT.json")

    screens = route["screens"]
    screen_ids = [x["screen_id"] for x in screens]
    unique(screen_ids, "screen_id")
    need(len(screens) == 29, f"SCREEN_COUNT:{len(screens)}")
    for screen in screens:
        required(screen, SCREEN_REQUIRED, f"SCREEN:{screen.get('screen_id')}")
        for control in screen["controls"]:
            required(control, CONTROL_REQUIRED, f"CONTROL:{control.get('control_id')}")
            need(control["control_id"].startswith(screen["screen_id"] + "::"),
                 f"CONTROL_PARENT_MISMATCH:{control['control_id']}")

    controls = control_doc["controls"]
    unique([x["control_id"] for x in controls], "control_id")
    need(len(controls) == 156, f"CONTROL_COUNT:{len(controls)}")
    need(len(controls) == sum(len(s["controls"]) for s in screens),
         "CONTROL_TOTAL_DIFFERS_FROM_SCREEN_MATRIX")
    need(control_doc["screen_and_control_bindings"]["open_or_unbound_controls"] == 15,
         "OPEN_CONTROL_COUNT_MISMATCH")
    test_screen_ids = [x["screen_id"] for x in test_doc["screen_to_test"]]
    unique(test_screen_ids, "screen_to_test")
    need(set(test_screen_ids) == set(screen_ids), "SCREEN_TEST_MAP_DOES_NOT_MATCH_CATALOGUE")

    forward = graph["edges"]
    back = graph["back_edges"]
    native = graph["native_lifecycle_edges"]
    forbidden = graph["forbidden_edges"]
    need(len(forward) == 71, f"FORWARD_EDGES:{len(forward)}")
    need(len(back) == 38, f"BACK_EDGES:{len(back)}")
    need(len(native) == 11, f"NATIVE_LIFECYCLE_EDGES:{len(native)}")
    need(len(forbidden) == 8, f"FORBIDDEN_EDGES:{len(forbidden)}")
    for edge in forward:
        required(edge, EDGE_REQUIRED, f"EDGE:{edge.get('edge_id')}")
        need(edge["from"] in screen_ids, f"EDGE_FROM_UNKNOWN:{edge['edge_id']}")
        need(edge["destination"] in screen_ids, f"EDGE_TO_UNKNOWN:{edge['edge_id']}")
    for edge in back:
        required(edge, EDGE_REQUIRED, f"BACK_EDGE:{edge.get('edge_id')}")
        need(edge["from"] in screen_ids, f"BACK_FROM_UNKNOWN:{edge['edge_id']}")
        for d in str(edge["destination"]).split("|"):
            d = d.strip()
            need(d in screen_ids or d in {"EXIT_APP","HANDLED","OPEN","Camera ready overlay"},
                 f"BACK_DESTINATION_UNKNOWN:{edge['edge_id']}:{d}")
    for edge in native:
        required(edge, EDGE_REQUIRED, f"NATIVE_EDGE:{edge.get('edge_id')}")

    evidence = evidence_doc["evidence_records"]
    evidence_ids = [x["evidence_id"] for x in evidence]
    unique(evidence_ids, "evidence_id")
    need(len(evidence) == 59, f"EVIDENCE_RECORD_COUNT:{len(evidence)}")
    known = set(evidence_ids)
    for name, doc in docs.items():
        for ref in set(re.findall(r"EV[0-9]{3}", json.dumps(doc, ensure_ascii=False))):
            need(ref in known, f"UNRESOLVED_EVIDENCE:{name}:{ref}")

    packages = package_doc["packages"]
    need(len(packages) == 11, f"PHYSICAL_PACKAGES:{len(packages)}")
    need(package_doc["summary"]["physical_zip_packages"] == 11, "PACKAGE_SUMMARY_MISMATCH")
    need(package_doc["summary"]["checkpoint_visible_targets"] == 20, "CHECKPOINT_TARGETS")
    need(package_doc["summary"]["live_supported_ids"] == 19, "LIVE_TARGET_IDS")

    current_assets = asset_doc["assets"]
    unique([x["asset_id"] for x in current_assets], "asset_id")
    need(len(current_assets) == 431, f"CURRENT_ASSETS:{len(current_assets)}")
    need(len(asset_doc["archive_audio_assets"]) == 144, "ARCHIVE_AUDIO_COUNT")
    need(len(asset_doc["archive_video_assets"]) == 98, "ARCHIVE_VIDEO_COUNT")
    need(len(asset_doc["guide_bindings"]) == 136, "GUIDE_BINDINGS_COUNT")
    music = asset_doc["music_catalogue"]
    need(len(music["tracks"]) == 30 and music["song_count"] == 30, "MUSIC_TRACK_COUNT")
    need(sum(len(x.get("versions", [])) for x in music["tracks"]) == 31,
         "MUSIC_AUDIO_VERSION_COUNT")
    need(asset_doc["music_assets"]["sealed_vault_count"] == 24, "MUSIC_VAULT_COUNT")
    need(asset_doc["asset_classification_summary"]["unclassified_reference_open"] == 237,
         "UNCLASSIFIED_ASSET_COUNT")

    need(len(error_doc["errors"]) == 65, "SOURCE_ERROR_COUNT")
    need(len(error_doc["mandated_error_scenarios"]) == 30, "MANDATED_ERROR_SCENARIOS")
    unique([x["scenario_id"] for x in error_doc["mandated_error_scenarios"]],
           "mandated_error_scenario_id")
    src = test_doc["source_inventory"]
    need(len(src["static_contract_scripts"]) == 4, "STATIC_SCRIPT_COUNT")
    need(len(src["jvm_test_files"]) == 66, "JVM_TEST_FILE_COUNT")
    need(len(src["instrumentation_test_files"]) == 10, "INSTRUMENTATION_TEST_FILE_COUNT")
    need(ci_doc["workflow_count"] == 8 and ci_doc["total_jobs"] == 17, "CI_COUNTS")
    need(len(ci_doc["anti_loop_current"]["missing_per_job_timeouts"]) == 5,
         "CI_TIMEOUT_GAPS")

    need(len(open_doc["decisions"]) == 20, "OPEN_DECISION_COUNT")
    need(len(report["acceptance_gates"]) == 10, "G0_G9_GATE_COUNT")
    need(master["phase"] == "MAPPING_ONLY", "MAPPING_PHASE")
    need(master["implementation_authorization"] == "NOT_GRANTED_BY_THIS_MANDATE",
         "IMPLEMENTATION_AUTHORIZATION")
    need(master["verdict"] == report["verdict"] == "MAPPING_COMPLETE_WITH_OPEN_DECISIONS",
         "VERDICT_MISMATCH")

    # Validate the formal schemas against actual catalogue records when jsonschema
    # is installed; otherwise the same required-key/count invariants above still run.
    try:
        import jsonschema
        jsonschema.Draft202012Validator.check_schema(schemas["schema/wiring-map.schema.json"])
        jsonschema.validate(master, schemas["schema/master.schema.json"])
        for item in screens:
            jsonschema.validate(item, schemas["schema/screen.schema.json"])
        for item in forward + back + native:
            jsonschema.validate(item, schemas["schema/edge.schema.json"])
        for item in evidence:
            jsonschema.validate(item, schemas["schema/evidence.schema.json"])
        schema_result = "JSONSCHEMA_DRAFT2020_VALIDATION=PASS"
    except ImportError:
        schema_result = "JSONSCHEMA_PACKAGE_NOT_INSTALLED; structural validator checks passed"
    except Exception as exc:
        raise ValueError(f"SCHEMA_VALIDATION_FAILED:{exc}") from exc

    print("DOCUMENTATION_VALIDATION=PASS")
    print(schema_result)
    print(f"JSON_FILES={len(docs)} SCHEMAS={len(SCHEMAS)} EVIDENCE_RECORDS={len(evidence)}")
    print(f"SCREENS={len(screens)} CONTROLS={len(controls)} OPEN_CONTROLS=15")
    print(f"FORWARD_EDGES={len(forward)} BACK_EDGES={len(back)} NATIVE_EDGES={len(native)} FORBIDDEN={len(forbidden)}")
    print(f"PACKAGES={len(packages)} CHECKPOINT_TARGETS=20 LIVE_TARGET_IDS=19")
    print(f"CURRENT_ASSETS={len(current_assets)} ARCHIVE_AUDIO=144 ARCHIVE_VIDEO=98 GUIDES=136")
    print(f"MUSIC_TRACKS=30 MUSIC_VERSIONS=31 MUSIC_VAULTS=24")
    print(f"ERROR_CODES=65 MANDATED_ERROR_SCENARIOS=30")
    print(f"JVM_TESTS=66 INSTRUMENTATION_TESTS=10 STATIC_CONTRACT_SCRIPTS=4")
    print(f"WORKFLOWS=8 JOBS=17 JOBS_WITHOUT_TIMEOUT=5 OPEN_DECISIONS=20")
    print("NO_PRODUCT_BUILDS_OR_TESTS_EXECUTED")

if __name__ == "__main__":
    try:
        main()
    except Exception as exc:
        print(f"DOCUMENTATION_VALIDATION=FAIL:{exc}", file=sys.stderr)
        sys.exit(1)
