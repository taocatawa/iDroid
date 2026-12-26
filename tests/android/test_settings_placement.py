# SPDX-License-Identifier: GPL-3.0-or-later

import xml.etree.ElementTree as ET
import unittest
from pathlib import Path


ROOT = Path(__file__).resolve().parents[2]
SETTINGS = ROOT / "app/src/dev/idroid/panel/SettingsActivity.java"
ZH_MAC = ROOT / "app/res/values-zh/mac_desktop.xml"


def java_method(source, signature):
    start = source.index(signature)
    opening = source.index("{", start)
    depth = 0
    quote = None
    line_comment = False
    block_comment = False
    escaped = False
    i = opening
    while i < len(source):
        ch = source[i]
        nxt = source[i + 1] if i + 1 < len(source) else ""
        if line_comment:
            if ch == "\n":
                line_comment = False
        elif block_comment:
            if ch == "*" and nxt == "/":
                block_comment = False
                i += 1
        elif quote:
            if escaped:
                escaped = False
            elif ch == "\\":
                escaped = True
            elif ch == quote:
                quote = None
        elif ch == "/" and nxt == "/":
            line_comment = True
            i += 1
        elif ch == "/" and nxt == "*":
            block_comment = True
            i += 1
        elif ch in ('"', "'"):
            quote = ch
        elif ch == "{":
            depth += 1
        elif ch == "}":
            depth -= 1
            if depth == 0:
                return source[opening:i + 1]
        i += 1
    raise AssertionError(f"Unclosed Java method: {signature}")


class SettingsPlacementTest(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.source = SETTINGS.read_text(encoding="utf-8")

    def test_switch_is_on_display_page_for_mac_only(self):
        display = java_method(self.source, "private void display() {")
        mac_desktop = java_method(self.source, "private void macDesktop() {")
        self.assertIn("if (current == Device.MAC)", display)
        self.assertIn("ui.row(rate, getString(R.string.settings_mac_orientation)", display)
        self.assertIn("Device.MacOrientation.current(this)", display)
        self.assertIn("ui.switchRow(orientation, getString(R.string.mac_desktop_force_landscape)", display)
        self.assertNotIn("mac_desktop_force_landscape", mac_desktop)

    def test_search_result_opens_display_and_graphics_page(self):
        start = self.source.index("indexSetting(R.string.mac_desktop_force_landscape")
        end = self.source.index(");", start) + 2
        search_entry = self.source[start:end]
        self.assertIn("Page.DISPLAY", search_entry)
        self.assertIn("R.drawable.ic_ui_home_display", search_entry)
        self.assertNotIn("Page.MAC_DESKTOP", search_entry)

    def test_chinese_copy_states_scope_and_external_display_behavior(self):
        root = ET.parse(ZH_MAC).getroot()
        strings = {node.attrib["name"]: "".join(node.itertext()) for node in root.findall("string")}
        self.assertEqual(strings["mac_desktop_orientation_heading"], "macOS 窗口方向")
        self.assertIn("仅 macOS guest", strings["mac_desktop_force_landscape_on"])
        self.assertIn("手机内屏", strings["mac_desktop_force_landscape_on"])
        self.assertIn("外接显示器和其他 guest 不受影响", strings["mac_desktop_force_landscape_on"])
        self.assertIn("来宾显示方向和传感器行为", strings["mac_desktop_force_landscape_off"])


if __name__ == "__main__":
    unittest.main()
