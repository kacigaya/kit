# /// script
# requires-python = ">=3.10"
# dependencies = ["materialyoucolor==3.1.0"]
# ///
"""Run: uv run tools/test_gen_color_schemes.py"""
import sys
import tempfile
import unittest
from pathlib import Path

sys.path.insert(0, str(Path(__file__).parent))
import gen_color_schemes as gen

ROOT = Path(__file__).resolve().parent.parent
SAMPLE = ROOT / "theme/src/test/kotlin/app/kit/theme/SampleBrand.kt"


class GenColorSchemesTest(unittest.TestCase):
    def test_round_trip_matches_committed_sample(self):
        with tempfile.TemporaryDirectory() as tmp:
            out = Path(tmp) / "src/test/kotlin/app/kit/theme/SampleBrand.kt"
            gen.main(["gen", "#3D5A98", str(out)])
            self.assertEqual(out.read_text(), SAMPLE.read_text())

    def test_six_schemes_with_every_role(self):
        text = gen.render("#3D5A98", "app.example", "ExampleBrand")
        self.assertIn("package app.example", text)
        self.assertIn("val ExampleBrand = KitBrand(", text)
        self.assertEqual(text.count("ColorScheme("), 6)
        self.assertEqual(text.count("= Color(0x"), 6 * len(gen.ROLES))

    def test_rejects_bad_input(self):
        with self.assertRaises(SystemExit):
            gen.parse_seed("blue")
        with self.assertRaises(SystemExit):
            gen.package_of(Path("/tmp/Brand.kt"))


if __name__ == "__main__":
    unittest.main()
