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
        SENSOR_PORTRAIT,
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
     * When unlocked on the phone, retain upstream's sensor orientation derived from the
     * guest panel's aspect ratio. A missing panel specification remains unspecified.
     * An active external presentation keeps the existing sensor-landscape behavior and
     * is never changed by the phone-only lock.
     */
    static WindowOrientation resolve(boolean macGuest, boolean phoneDisplay,
                                     boolean externalDisplayActive, boolean forceLandscape,
                                     Boolean panelPortrait) {
        if (!macGuest || !phoneDisplay) return WindowOrientation.UNSPECIFIED;
        if (externalDisplayActive) return WindowOrientation.SENSOR_LANDSCAPE;
        if (forceLandscape) return WindowOrientation.LANDSCAPE;
        if (panelPortrait == null) return WindowOrientation.UNSPECIFIED;
        return panelPortrait ? WindowOrientation.SENSOR_PORTRAIT : WindowOrientation.SENSOR_LANDSCAPE;
    }
}
