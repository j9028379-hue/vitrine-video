#!/usr/bin/env python3
"""Regression tests for the pinned Beauté T2 source intake audit."""
import tempfile
import unittest
from pathlib import Path

from beauty_t2_source_audit import audit

SOURCE = Path(__file__).resolve().parents[1] / "integration-sources/beauty-t2/T2-ingenierie-sans-videos.zip"


class BeautyT2SourceAuditTest(unittest.TestCase):
    def test_pinned_archive_and_complete_layer_inventory(self):
        summary, matrix = audit(SOURCE)
        self.assertEqual(summary["source_version"], "2.0.4-rc.1")
        self.assertEqual(summary["plan_sha256"], "a4bcb1974da1bebb095a4e4b8b9edbbb7f3a889bf2adc7ad75a51afbe212054d")
        self.assertEqual((summary["segment_count"], summary["layer_count"], summary["impact_count"]), (18, 23, 7))
        self.assertEqual(len(matrix), 23)
        self.assertEqual(sum(1 for row in matrix if row["conditional_window"]), 5)
        self.assertEqual(sum(1 for row in matrix if row["reuse_source"]), 6)
        self.assertEqual({row["segment_id"] for row in matrix}, {
            "accroche-texture", "accroche-profil", "avant-volume", "avant-separation",
            "geste-ensemble", "geste-doigts", "geste-profil", "geste-en-cadres",
            "detail-plein-cadre", "detail-raies", "detail-pointes", "travail-vers-resultat",
            "resultat-dos", "resultat-profil", "resultat-compare", "resultat-contours",
            "resultat-porte", "resultat-final",
        })

    def test_matrix_keeps_source_layer_payload_losslessly(self):
        _, matrix = audit(SOURCE)
        layer = next(row for row in matrix if row["segment_id"] == "geste-en-cadres" and row["layer_index"] == 1)
        self.assertEqual(layer["source_scene"], "S3")
        self.assertEqual(layer["conditional_window"], "[17,73]")
        self.assertIn('"reuse"', layer["source_layer_json"])
        self.assertIn('"rect"', layer["source_layer_json"])

    def test_wrong_source_hash_fails_closed(self):
        with tempfile.TemporaryDirectory() as temp:
            wrong = Path(temp) / "not-the-pinned-source.zip"
            wrong.write_bytes(SOURCE.read_bytes() + b"\n")
            with self.assertRaisesRegex(ValueError, "SHA-256 archive mismatch"):
                audit(wrong)


if __name__ == "__main__":
    unittest.main()
