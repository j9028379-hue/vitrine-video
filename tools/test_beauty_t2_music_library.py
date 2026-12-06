#!/usr/bin/env python3
"""Conformance tests for deterministic BEAUTE-T2 sealed audio assets."""
import base64
import hashlib
import hmac
import json
from pathlib import Path
import unittest
import zipfile

ROOT = Path(__file__).resolve().parents[1]
SOURCE = ROOT / "integration-sources/beauty-t2/T2-ingenierie-sans-videos.zip"
ASSETS = ROOT / "vitrine-video-app/src/main/assets/music/BEAUTE-T2/2.0.4-rc.1"
STAGING = ROOT / "build/beauty-t2-music"
LABEL = "vitrine-internal-music-v1"
EXPECTED_IDS = ["fma-279239", "fma-277070", "fma-228953", "fma-224058"]


def key(number, suffix=""):
    return hashlib.sha256(f"{LABEL}|BEAUTE-T2|2.0.4-rc.1|{number}|{suffix}".encode()).digest()


def decrypt(vault, number, iv):
    assert vault[:4] == b"VMP1"
    assert vault[4:16] == iv
    body, tag = vault[:-32], vault[-32:]
    assert hmac.compare_digest(tag, hmac.new(key(number, "hmac"), body, hashlib.sha256).digest())
    encrypted = vault[16:-32]
    plain = bytearray(len(encrypted))
    offset = 0
    counter = 0
    while offset < len(encrypted):
        block = hmac.new(key(number), counter.to_bytes(4, "big") + iv, hashlib.sha256).digest()
        for index, value in enumerate(block):
            if offset >= len(encrypted):
                break
            plain[offset] = encrypted[offset] ^ value
            offset += 1
        counter += 1
    return bytes(plain)


class BeautyT2MusicLibraryTest(unittest.TestCase):
    def test_catalogue_and_internal_library_are_isolated_and_complete(self):
        catalogue = json.loads((STAGING / "catalogue.json").read_text(encoding="utf-8"))
        voice = json.loads((STAGING / "voix.json").read_text(encoding="utf-8"))
        library = json.loads((ASSETS / "library.json").read_text(encoding="utf-8"))
        self.assertEqual(catalogue["audio_profile"], "coiffure-en-etapes")
        self.assertEqual(catalogue["catalogue_version"], "1.0.0")
        self.assertEqual(catalogue["pack_version"], "2.0.4-rc.1")
        self.assertEqual([x["id"] for x in catalogue["pistes"]], EXPECTED_IDS)
        self.assertEqual([x["numero"] for x in catalogue["pistes"]], [1, 2, 3, 4])
        self.assertEqual(library["template_id"], "BEAUTE-T2")
        self.assertEqual(library["version"], "2.0.4-rc.1")
        self.assertEqual([x["candidate_id"] for x in library["tracks"]], EXPECTED_IDS)
        self.assertEqual(voice["mix"]["master_target_lufs"], -20.0)
        self.assertEqual(voice["mix"]["master_true_peak_dbtp_max"], -2.0)
        self.assertEqual(voice["voice_mode"], "captured_camera_x_voice_enabled")
        self.assertEqual([clip["source"] for clip in voice["clips"]], ["camera_x_capture_audio"] * 4)
        self.assertEqual(voice["mix"]["music_open_gain_db"], -3.0)
        self.assertEqual(voice["mix"]["music_under_voice_gain_db"], -10.0)
        self.assertEqual(voice["mix"]["duck_attack_ms"], 120)
        self.assertEqual(voice["mix"]["duck_release_ms"], 450)
        self.assertEqual(voice["mix"]["voice_gain_db"], 0.0)
        self.assertEqual(voice["mix"]["delivery_audio"], "AAC-LC stereo 48 kHz")
        self.assertFalse(any("T1" in str(track) for track in library["tracks"]))
        self.assertFalse(any("commun" in track["resource"] for track in library["tracks"]))

    def test_runtime_package_is_response_only_and_keeps_the_official_plan_verbatim(self):
        package = ROOT / "vitrine-video-app/src/main/assets/packages/BEAUTE-T2-2.0.4-rc.1.zip"
        with zipfile.ZipFile(SOURCE) as source, zipfile.ZipFile(package) as runtime:
            plan = source.read("T2/ingenierie/plan.json")
            self.assertEqual(hashlib.sha256(plan).hexdigest(), "a4bcb1974da1bebb095a4e4b8b9edbbb7f3a889bf2adc7ad75a51afbe212054d")
            self.assertEqual(runtime.read("ingenierie/plan.json"), plan)
            self.assertNotIn("formulaire/habillage.json", runtime.namelist())
            partition = json.loads(runtime.read("montage/partition.json"))
            self.assertTrue(partition["audio"]["include_capture_audio"])
            windows = partition["texte"]["fenetres"]
            self.assertEqual([w["champ"] for w in windows], ["salon", "ville", "prix", "contact"])
            self.assertEqual([w["entree"] for w in windows], ["vague"] * 4)
            self.assertEqual([w["debut"] for w in windows], sorted(w["debut"] for w in windows))
            self.assertTrue(all(not any(k in w for k in ("editions", "debut_par_edition", "fin_par_edition")) for w in windows))
            self.assertTrue(all(w["fin_exclue"] <= n["debut"] for w, n in zip(windows, windows[1:])))
            self.assertEqual(partition["texte"]["liaison_champs"], {k: [k] for k in ("salon", "ville", "prix", "contact")})
            self.assertEqual(len(partition["texte"]["vague"]["echantillons"]), 3)
            questions = json.loads(runtime.read("form/questions.json"))
            self.assertEqual([f["id"] for f in questions["fields"]], ["salon", "ville", "contact", "prix"])
            self.assertEqual([f["id"] for f in questions["fields"] if f["required"]], ["salon", "ville", "contact"])
            schema = json.loads(runtime.read("schemas/render-job.json"))
            self.assertEqual(schema["properties"]["reponses"]["required"], ["salon", "ville", "contact"])
            self.assertNotIn("Chaque geste compte", runtime.read("montage/partition.json").decode())

    def test_each_vault_decrypts_to_the_exact_pinned_active_track(self):
        with zipfile.ZipFile(SOURCE) as source:
            src_catalogue = json.loads(source.read("T2/audio/music/catalogue.json"))
            tracks = {track["id"]: track for track in src_catalogue["tracks"]}
            library = json.loads((ASSETS / "library.json").read_text(encoding="utf-8"))
            for number, letter in enumerate("ABCD", start=1):
                entry = library["tracks"][number - 1]
                iv = base64.b64decode(entry["iv_b64"])
                vault = (ASSETS / entry["vault"]).read_bytes()
                plaintext = decrypt(vault, number, iv)
                source_track = tracks[letter]
                source_bytes = source.read(f"T2/audio/music/{source_track['path']}")
                self.assertEqual(plaintext, source_bytes)
                self.assertEqual(hashlib.sha256(plaintext).hexdigest(), entry["sha256"])
                self.assertEqual(entry["candidate_id"], source_track["track_id"])
                self.assertEqual(entry["bytes"], source_track["bytes"])
                self.assertTrue(plaintext[4:8] == b"ftyp")

    def test_rotation_contract_is_explicit_and_compatible_with_transactional_store(self):
        catalogue = json.loads((STAGING / "catalogue.json").read_text(encoding="utf-8"))
        self.assertTrue(catalogue["selection"]["no_immediate_repeat"])
        self.assertTrue(catalogue["selection"]["last_success_only"])
        self.assertTrue(catalogue["selection"]["pending_job_is_idempotent"])
        self.assertEqual([row["numero"] for row in catalogue["pistes"]], [1, 2, 3, 4])


if __name__ == "__main__":
    unittest.main()
