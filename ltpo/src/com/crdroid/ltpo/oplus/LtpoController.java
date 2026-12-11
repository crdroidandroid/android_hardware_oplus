/*
 * Copyright (C) 2025-2026 crDroid Android Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.crdroid.ltpo.oplus;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import androidx.preference.PreferenceManager;

/**
 * Owns the LTPO (oplus ADFR) state: reads/writes the kernel nodes and persists
 * the user's choice so it can be restored on boot.
 */
public final class LtpoController {
    private static final String TAG = "LtpoController";

    public static final String KEY_LTPO_SWITCH = "ltpo_enabled";
    private static final String KEY_DEFAULT_CONFIG = "ltpo_default_config";

    private static final String FILE_LTPO = "/sys/kernel/oplus_display/adfr_config";
    private static final String FILE_MIN_FPS = "/sys/kernel/oplus_display/min_fps";

    private static final int CONFIG_DISABLED = 0x0;
    /* Used only when the panel does not ship a default ADFR config. */
    private static final int CONFIG_FALLBACK = 0x109f;

    private static final String MIN_FPS_ENABLED = "1";
    private static final String MIN_FPS_DISABLED = "120";

    private LtpoController() {}

    public static boolean isSupported() {
        return Utils.fileWritable(FILE_LTPO);
    }

    /** Current kernel state, which is the source of truth for the switch. */
    public static boolean isEnabled() {
        return readConfig() != CONFIG_DISABLED;
    }

    public static synchronized boolean setEnabled(Context context, boolean enabled) {
        if (!isSupported()) {
            return false;
        }
        saveDefaultConfig(getPrefs(context), readConfig());
        if (!apply(context, enabled)) {
            return false;
        }
        getPrefs(context).edit().putBoolean(KEY_LTPO_SWITCH, enabled).apply();
        return true;
    }

    /**
     * Called once per boot, before anything else touches the node, so the value
     * read here is the panel's default config from the device tree.
     */
    public static synchronized void restore(Context context) {
        if (!isSupported()) {
            return;
        }
        final SharedPreferences prefs = getPrefs(context);
        final int bootConfig = readConfig();
        saveDefaultConfig(prefs, bootConfig);
        final boolean enabled = prefs.getBoolean(KEY_LTPO_SWITCH,
                bootConfig != CONFIG_DISABLED);
        apply(context, enabled);
    }

    private static boolean apply(Context context, boolean enabled) {
        final int config = enabled ? getEnabledConfig(context) : CONFIG_DISABLED;
        if (!Utils.writeValue(FILE_LTPO, "0x" + Integer.toHexString(config))) {
            Log.e(TAG, "Failed to write adfr config 0x" + Integer.toHexString(config));
            return false;
        }
        /* min_fps is only honoured while ADFR is enabled, so write it after the config */
        if (Utils.fileWritable(FILE_MIN_FPS)) {
            Utils.writeValue(FILE_MIN_FPS, enabled ? MIN_FPS_ENABLED : MIN_FPS_DISABLED);
        }
        return true;
    }

    /*
     * Any non-zero value read before we have written to the node is the panel default
     * from the device tree, and we only ever write that same value back.
     */
    private static void saveDefaultConfig(SharedPreferences prefs, int config) {
        if (config != CONFIG_DISABLED && prefs.getInt(KEY_DEFAULT_CONFIG, CONFIG_DISABLED) != config) {
            prefs.edit().putInt(KEY_DEFAULT_CONFIG, config).apply();
        }
    }

    private static int getEnabledConfig(Context context) {
        final int config = getPrefs(context).getInt(KEY_DEFAULT_CONFIG, CONFIG_DISABLED);
        return config != CONFIG_DISABLED ? config : CONFIG_FALLBACK;
    }

    private static int readConfig() {
        final String value = Utils.readLine(FILE_LTPO);
        if (value == null) {
            return CONFIG_DISABLED;
        }
        try {
            return Integer.decode(value.trim());
        } catch (NumberFormatException e) {
            Log.w(TAG, "Unexpected adfr config value: " + value);
            return CONFIG_DISABLED;
        }
    }

    private static SharedPreferences getPrefs(Context context) {
        return PreferenceManager.getDefaultSharedPreferences(
                context.createDeviceProtectedStorageContext());
    }
}
