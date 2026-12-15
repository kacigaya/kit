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

    def test_package_starts_after_source_root(self):
        cases = {
            "/a/app/src/main/java/org/kotlin/theme/Brand.kt": "org.kotlin.theme",
            "/x/kotlin/app/src/main/java/app/demo/Brand.kt": "app.demo",
            "/x/app/src/debug/kotlin/app/demo/ui/Brand.kt": "app.demo.ui",
        }
        for path, package in cases.items():
            self.assertEqual(gen.package_of(Path(path)), package, path)

    def test_rejects_bad_input(self):
        bad_paths = [
            "/tmp/Brand.kt",
            "/a/src/main/kotlin/Brand.kt",
            "/a/src/main/kotlin/app/my-app/Brand.kt",
            "/a/src/main/kotlin/app/in/Brand.kt",
        ]
        for path in bad_paths:
            with self.assertRaises(SystemExit, msg=path):
                gen.package_of(Path(path))
        for argv in (["gen", "blue", "/a/src/main/kotlin/app/Brand.kt"], ["gen", "#3D5A98", "/a/src/main/kotlin/app/class.kt"]):
            with tempfile.TemporaryDirectory() as tmp, self.assertRaises(SystemExit, msg=argv[2]):
                gen.main([argv[0], argv[1], tmp + argv[2]])


if __name__ == "__main__":
    unittest.main()
