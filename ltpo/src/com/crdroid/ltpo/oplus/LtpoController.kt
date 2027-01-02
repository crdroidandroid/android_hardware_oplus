/*
 * Copyright (C) 2025-2026 crDroid Android Project
 * SPDX-License-Identifier: Apache-2.0
 */

package com.crdroid.ltpo.oplus

import android.content.Context
import android.content.SharedPreferences
import android.os.SystemProperties
import android.os.UserHandle
import android.util.Log
import androidx.preference.PreferenceManager

object LtpoController {
    private const val TAG = "LtpoController"

    const val KEY_LTPO_SWITCH = "ltpo_enabled"
    private const val KEY_DEFAULT_CONFIG = "ltpo_default_config"

    private const val FILE_LTPO = "/sys/kernel/oplus_display/adfr_config"
    private const val FILE_MIN_FPS = "/sys/kernel/oplus_display/min_fps"

    private const val CONFIG_DISABLED = 0x0
    private const val CONFIG_FALLBACK = 0x109f

    private const val MIN_FPS_ENABLED = "1"
    private const val MIN_FPS_DISABLED = "120"

    private const val PROP_IDLE_TIMER_DISABLED = "sys.surface_flinger.idle_timer_disabled"

    val isSupported: Boolean
        get() = UserHandle.myUserId() == UserHandle.USER_SYSTEM && Utils.fileWritable(FILE_LTPO)

    val isEnabled: Boolean
        get() = readConfig() != CONFIG_DISABLED

    @Synchronized
    fun setEnabled(context: Context, enabled: Boolean): Boolean {
        if (!isSupported) {
            return false
        }
        val prefs = getPrefs(context)
        saveDefaultConfig(prefs, readConfig())
        if (!apply(prefs, enabled)) {
            return false
        }
        prefs.edit().putBoolean(KEY_LTPO_SWITCH, enabled).apply()
        return true
    }

    @Synchronized
    fun restore(context: Context) {
        if (!isSupported) {
            return
        }
        val prefs = getPrefs(context)
        val bootConfig = readConfig()
        saveDefaultConfig(prefs, bootConfig)
        apply(prefs, prefs.getBoolean(KEY_LTPO_SWITCH, bootConfig != CONFIG_DISABLED))
    }

    private fun apply(prefs: SharedPreferences, enabled: Boolean): Boolean {
        val config = if (enabled) getEnabledConfig(prefs) else CONFIG_DISABLED
        val value = "0x" + Integer.toHexString(config)
        if (!Utils.writeValue(FILE_LTPO, value)) {
            Log.e(TAG, "Failed to write adfr config $value")
            return false
        }
        if (Utils.fileWritable(FILE_MIN_FPS)) {
            Utils.writeValue(FILE_MIN_FPS, if (enabled) MIN_FPS_ENABLED else MIN_FPS_DISABLED)
        }
        try {
            SystemProperties.set(PROP_IDLE_TIMER_DISABLED, if (enabled) "1" else "0")
        } catch (e: RuntimeException) {
            Log.e(TAG, "Failed to set $PROP_IDLE_TIMER_DISABLED", e)
        }
        return true
    }

    private fun saveDefaultConfig(prefs: SharedPreferences, config: Int) {
        if (config != CONFIG_DISABLED &&
            prefs.getInt(KEY_DEFAULT_CONFIG, CONFIG_DISABLED) != config
        ) {
            prefs.edit().putInt(KEY_DEFAULT_CONFIG, config).apply()
        }
    }

    private fun getEnabledConfig(prefs: SharedPreferences): Int =
        prefs.getInt(KEY_DEFAULT_CONFIG, CONFIG_DISABLED)
            .takeIf { it != CONFIG_DISABLED } ?: CONFIG_FALLBACK

    private fun readConfig(): Int {
        val value = Utils.readLine(FILE_LTPO) ?: return CONFIG_DISABLED
        return try {
            Integer.decode(value.trim())
        } catch (e: NumberFormatException) {
            Log.w(TAG, "Unexpected adfr config value: $value")
            CONFIG_DISABLED
        }
    }

    private fun getPrefs(context: Context): SharedPreferences =
        PreferenceManager.getDefaultSharedPreferences(context.createDeviceProtectedStorageContext())
}
