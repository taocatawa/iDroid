// SPDX-License-Identifier: GPL-3.0-or-later
package dev.idroid.panel;

/** Policy for the Android window that hosts a macOS guest. */
final class MacOrientationPolicy {
    static final String KEY_FORCE_LANDSCAPE_ON_PHONE = "force_landscape_on_phone";

    interface BooleanPreferences {
        boolean getBoolean(String key, boolean defaultValue);
        void putBoolean(String key, boolean value);
    }

    enum WindowOrientation {
        UNSPECIFIED,
        SENSOR_LANDSCAPE,
        LANDSCAPE
    }

    private MacOrientationPolicy() { }

    static boolean forceLandscapeOnPhone(BooleanPreferences preferences) {
        return preferences.getBoolean(KEY_FORCE_LANDSCAPE_ON_PHONE, false);
    }

    static void setForceLandscapeOnPhone(BooleanPreferences preferences, boolean enabled) {
        preferences.putBoolean(KEY_FORCE_LANDSCAPE_ON_PHONE, enabled);
    }

    /**
     * The disabled state deliberately retains the existing sensor-landscape behavior.
     * An active external presentation also retains that behavior, even when the activity
     * itself remains on the built-in display as a trackpad.
     */
    static WindowOrientation resolve(boolean macGuest, boolean phoneDisplay,
                                     boolean externalDisplayActive, boolean forceLandscape) {
        if (!macGuest || !phoneDisplay) return WindowOrientation.UNSPECIFIED;
        if (externalDisplayActive) return WindowOrientation.SENSOR_LANDSCAPE;
        return forceLandscape ? WindowOrientation.LANDSCAPE : WindowOrientation.SENSOR_LANDSCAPE;
    }
}
