// SPDX-License-Identifier: GPL-3.0-or-later
package dev.idroid.panel;

import java.util.HashMap;
import java.util.Map;

public final class MacOrientationPolicyTest {
    private static final class MemoryPreferences implements MacOrientationPolicy.BooleanPreferences {
        private final Map<String, Boolean> values;

        MemoryPreferences(Map<String, Boolean> values) {
            this.values = values;
        }

        @Override
        public boolean getBoolean(String key, boolean defaultValue) {
            Boolean value = values.get(key);
            return value != null ? value : defaultValue;
        }

        @Override
        public void putBoolean(String key, boolean value) {
            values.put(key, value);
        }
    }

    private static void expect(MacOrientationPolicy.WindowOrientation expected,
                               MacOrientationPolicy.WindowOrientation actual, String label) {
        if (expected != actual) {
            throw new AssertionError(label + ": expected " + expected + ", got " + actual);
        }
    }

    private static void expect(boolean expected, boolean actual, String label) {
        if (expected != actual) throw new AssertionError(label + ": expected " + expected + ", got " + actual);
    }

    public static void main(String[] args) {
        Map<String, Boolean> disk = new HashMap<>();
        MemoryPreferences beforeRestart = new MemoryPreferences(disk);
        expect(false, MacOrientationPolicy.forceLandscapeOnPhone(beforeRestart), "default is off");

        MacOrientationPolicy.setForceLandscapeOnPhone(beforeRestart, true);
        MemoryPreferences afterRestart = new MemoryPreferences(disk);
        expect(true, MacOrientationPolicy.forceLandscapeOnPhone(afterRestart), "enabled setting survives restart");
        MacOrientationPolicy.setForceLandscapeOnPhone(afterRestart, false);
        expect(false, MacOrientationPolicy.forceLandscapeOnPhone(new MemoryPreferences(disk)), "disabled setting survives restart");

        expect(MacOrientationPolicy.WindowOrientation.SENSOR_LANDSCAPE,
                MacOrientationPolicy.resolve(true, true, false, false), "macOS phone display, setting off retains existing behavior");
        expect(MacOrientationPolicy.WindowOrientation.LANDSCAPE,
                MacOrientationPolicy.resolve(true, true, false, true), "macOS phone display, setting on locks landscape");
        expect(MacOrientationPolicy.WindowOrientation.UNSPECIFIED,
                MacOrientationPolicy.resolve(true, false, false, false), "activity on external display with setting off");
        expect(MacOrientationPolicy.WindowOrientation.UNSPECIFIED,
                MacOrientationPolicy.resolve(true, false, false, true), "activity on external display with setting on");
        expect(MacOrientationPolicy.WindowOrientation.SENSOR_LANDSCAPE,
                MacOrientationPolicy.resolve(true, true, true, false), "external presentation retains current phone orientation behavior");
        expect(MacOrientationPolicy.WindowOrientation.SENSOR_LANDSCAPE,
                MacOrientationPolicy.resolve(true, true, true, true), "external presentation is not overridden by the lock");
        expect(MacOrientationPolicy.WindowOrientation.UNSPECIFIED,
                MacOrientationPolicy.resolve(false, true, false, true), "non-mac guest is unaffected");
    }
}
