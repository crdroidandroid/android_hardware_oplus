/*
 * Copyright (C) 2016 The CyanogenMod Project
 * Copyright (C) 2017 The LineageOS Project
 * Copyright (C) 2025-2026 crDroid Android Project
 * SPDX-License-Identifier: Apache-2.0
 */

package com.crdroid.ltpo.oplus

import android.database.Cursor
import android.database.MatrixCursor
import android.provider.SearchIndexablesContract.COLUMN_INDEX_RAW_INTENT_ACTION
import android.provider.SearchIndexablesContract.COLUMN_INDEX_RAW_INTENT_TARGET_PACKAGE
import android.provider.SearchIndexablesContract.COLUMN_INDEX_RAW_KEY
import android.provider.SearchIndexablesContract.COLUMN_INDEX_RAW_KEYWORDS
import android.provider.SearchIndexablesContract.COLUMN_INDEX_RAW_RANK
import android.provider.SearchIndexablesContract.COLUMN_INDEX_RAW_SCREEN_TITLE
import android.provider.SearchIndexablesContract.COLUMN_INDEX_RAW_SUMMARY_ON
import android.provider.SearchIndexablesContract.COLUMN_INDEX_RAW_TITLE
import android.provider.SearchIndexablesContract.INDEXABLES_RAW_COLUMNS
import android.provider.SearchIndexablesContract.INDEXABLES_XML_RES_COLUMNS
import android.provider.SearchIndexablesContract.NON_INDEXABLES_KEYS_COLUMNS
import android.provider.SearchIndexablesProvider
import android.provider.Settings

class ConfigPanelSearchIndexablesProvider : SearchIndexablesProvider() {

    override fun onCreate(): Boolean = true

    override fun queryXmlResources(projection: Array<String>?): Cursor =
        MatrixCursor(INDEXABLES_XML_RES_COLUMNS)

    override fun queryRawData(projection: Array<String>?): Cursor {
        val context = requireContext()
        val ref = arrayOfNulls<Any>(INDEXABLES_RAW_COLUMNS.size).apply {
            this[COLUMN_INDEX_RAW_RANK] = 0
            this[COLUMN_INDEX_RAW_TITLE] = context.getString(R.string.ltpo_enabled_title)
            this[COLUMN_INDEX_RAW_SUMMARY_ON] = context.getString(R.string.ltpo_enabled_summary)
            this[COLUMN_INDEX_RAW_KEYWORDS] = context.getString(R.string.ltpo_keywords)
            this[COLUMN_INDEX_RAW_SCREEN_TITLE] = context.getString(R.string.display_settings_title)
            this[COLUMN_INDEX_RAW_INTENT_ACTION] = Settings.ACTION_DISPLAY_SETTINGS
            this[COLUMN_INDEX_RAW_INTENT_TARGET_PACKAGE] = SETTINGS_PACKAGE
            this[COLUMN_INDEX_RAW_KEY] = LtpoController.KEY_LTPO_SWITCH
        }
        return MatrixCursor(INDEXABLES_RAW_COLUMNS).apply { addRow(ref) }
    }

    override fun queryNonIndexableKeys(projection: Array<String>?): Cursor =
        MatrixCursor(NON_INDEXABLES_KEYS_COLUMNS).apply {
            if (!LtpoController.isSupported) {
                addRow(arrayOf<Any>(LtpoController.KEY_LTPO_SWITCH))
            }
        }

    companion object {
        private const val SETTINGS_PACKAGE = "com.android.settings"
    }
}
