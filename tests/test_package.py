import hashlib
import json
import os
from pathlib import Path
import struct
import sys
import unittest
import zipfile


ROOT = Path(__file__).resolve().parents[1]
sdk = os.environ.get("KS_PLUGIN_SDK")
if not sdk:
    raise SystemExit("Set KS_PLUGIN_SDK to the Kiosk Satellite plugin SDK checkout")
sys.path.insert(0, str(Path(sdk) / "tools"))
from community_plugins import validate_manifest, validate_package


class PackageTest(unittest.TestCase):
    def test_built_package_matches_valid_manifest(self):
        manifest = json.loads((ROOT / "kiosk-satellite-plugin.json").read_text(encoding="utf-8"))
        path = ROOT / "dist" / f"{manifest['id']}-{manifest['version']}.zip"
        data = path.read_bytes()
        validate_manifest(manifest)
        validate_package(data, manifest)
        with zipfile.ZipFile(path) as archive:
            self.assertIsNone(archive.testzip())
            icon = archive.read(f"assets/{manifest['icon']}")
            self.assertEqual(icon[:8], b"\x89PNG\r\n\x1a\n")
            self.assertEqual(struct.unpack(">II", icon[16:24]), (256, 256))
            self.assertLessEqual(len(icon), 256 * 1024)
        expected = path.with_suffix(".zip.sha256").read_text(encoding="utf-8").split()[0]
        self.assertEqual(hashlib.sha256(data).hexdigest(), expected)

    def test_summary_and_popup_use_same_mode_scope_and_lock_targets(self):
        cards = ROOT / "assets" / "cards"
        summary = json.loads((cards / "door.json").read_text(encoding="utf-8"))
        popup = json.loads((cards / "door-details.json").read_text(encoding="utf-8"))
        for key in ("mode", "doors", "actionable", "alert", "warning"):
            self.assertEqual(summary["let"][key], popup["let"][key])

        def lock_action(children):
            return next(child["tap"] for child in children
                        if child.get("tap", {}).get("perform_action") == "lock.lock")

        self.assertEqual(lock_action(summary["child"]["children"]),
                         lock_action(popup["child"]["children"]))

    def test_removed_alert_suffix_setting_cannot_change_summary(self):
        manifest = json.loads((ROOT / "kiosk-satellite-plugin.json").read_text(encoding="utf-8"))
        settings = manifest["dashboard"]["cards"][0]["settings"]
        self.assertNotIn("show_alert_state", [setting["key"] for setting in settings])
        summary = (ROOT / "assets" / "cards" / "door.json").read_text(encoding="utf-8")
        self.assertNotIn("show_alert_state", summary)


if __name__ == "__main__":
    unittest.main()
