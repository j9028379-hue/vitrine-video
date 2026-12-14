#!/usr/bin/env python3
"""Fast source-point and playable-duration regression tests for the global music index."""
import unittest
from build_global_music_catalog import PACKAGES, REQUIRED_MONTAGE_SEC, load_zip_rows

class GlobalMusicSourcePointTest(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.rows = [row for template in PACKAGES for row in load_zip_rows(template)]

    def test_commerce_t3_jungle_excerpt_seeks_from_embedded_start(self):
        row = next(r for r in self.rows if r['title'] == 'Jungle Frequency With Heavy Tribal Percussion')
        self.assertEqual('COMMERCE-T3', row['source_template'])
        self.assertAlmostEqual(18.47, row['original_start_sec'], places=2)
        self.assertEqual(0.0, row['start_sec'])
        self.assertGreater(row['duration_sec'], 30.0)
        self.assertLess(row['duration_sec'], 31.0)
        self.assertGreaterEqual(row['playable_duration_sec'], REQUIRED_MONTAGE_SEC)

    def test_full_commerce_t2_sources_keep_seek_offsets(self):
        rows = [r for r in self.rows if r['source_template'] == 'COMMERCE-T2']
        self.assertEqual(4, len(rows))
        self.assertTrue(all(r['original_start_sec'] > 0 for r in rows))
        self.assertTrue(all(r['start_sec'] == r['original_start_sec'] for r in rows))
        self.assertTrue(all(r['duration_sec'] > 30.0 for r in rows))
        self.assertTrue(all(r['playable_duration_sec'] >= REQUIRED_MONTAGE_SEC for r in rows))

    def test_every_shipped_audio_version_covers_the_montage_after_seek(self):
        self.assertEqual(31, len(self.rows))
        self.assertTrue(all(r['playable_duration_sec'] >= REQUIRED_MONTAGE_SEC for r in self.rows))

if __name__ == '__main__':
    unittest.main(verbosity=2)
