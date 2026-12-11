/*
 * Copyright (C) 2016 The CyanogenMod Project
 * Copyright (C) 2017 The LineageOS Project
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

import static android.provider.SearchIndexablesContract.COLUMN_INDEX_RAW_INTENT_ACTION;
import static android.provider.SearchIndexablesContract.COLUMN_INDEX_RAW_INTENT_TARGET_PACKAGE;
import static android.provider.SearchIndexablesContract.COLUMN_INDEX_RAW_KEY;
import static android.provider.SearchIndexablesContract.COLUMN_INDEX_RAW_KEYWORDS;
import static android.provider.SearchIndexablesContract.COLUMN_INDEX_RAW_RANK;
import static android.provider.SearchIndexablesContract.COLUMN_INDEX_RAW_SCREEN_TITLE;
import static android.provider.SearchIndexablesContract.COLUMN_INDEX_RAW_SUMMARY_ON;
import static android.provider.SearchIndexablesContract.COLUMN_INDEX_RAW_TITLE;
import static android.provider.SearchIndexablesContract.INDEXABLES_RAW_COLUMNS;
import static android.provider.SearchIndexablesContract.INDEXABLES_XML_RES_COLUMNS;
import static android.provider.SearchIndexablesContract.NON_INDEXABLES_KEYS_COLUMNS;

import android.content.Context;
import android.database.Cursor;
import android.database.MatrixCursor;
import android.provider.SearchIndexablesProvider;
import android.provider.Settings;

/**
 * Makes the LTPO switch, which lives in Settings > Display, searchable.
 */
public class ConfigPanelSearchIndexablesProvider extends SearchIndexablesProvider {

    private static final String SETTINGS_PACKAGE = "com.android.settings";

    @Override
    public boolean onCreate() {
        return true;
    }

    @Override
    public Cursor queryXmlResources(String[] projection) {
        return new MatrixCursor(INDEXABLES_XML_RES_COLUMNS);
    }

    @Override
    public Cursor queryRawData(String[] projection) {
        final MatrixCursor cursor = new MatrixCursor(INDEXABLES_RAW_COLUMNS);
        final Context context = getContext();

        final Object[] ref = new Object[INDEXABLES_RAW_COLUMNS.length];
        ref[COLUMN_INDEX_RAW_RANK] = 0;
        ref[COLUMN_INDEX_RAW_TITLE] = context.getString(R.string.ltpo_enabled_title);
        ref[COLUMN_INDEX_RAW_SUMMARY_ON] = context.getString(R.string.ltpo_enabled_summary);
        ref[COLUMN_INDEX_RAW_KEYWORDS] = context.getString(R.string.ltpo_keywords);
        ref[COLUMN_INDEX_RAW_SCREEN_TITLE] = context.getString(R.string.display_settings_title);
        ref[COLUMN_INDEX_RAW_INTENT_ACTION] = Settings.ACTION_DISPLAY_SETTINGS;
        ref[COLUMN_INDEX_RAW_INTENT_TARGET_PACKAGE] = SETTINGS_PACKAGE;
        ref[COLUMN_INDEX_RAW_KEY] = LtpoController.KEY_LTPO_SWITCH;
        cursor.addRow(ref);
        return cursor;
    }

    @Override
    public Cursor queryNonIndexableKeys(String[] projection) {
        final MatrixCursor cursor = new MatrixCursor(NON_INDEXABLES_KEYS_COLUMNS);
        if (!LtpoController.isSupported()) {
            cursor.addRow(new Object[] { LtpoController.KEY_LTPO_SWITCH });
        }
        return cursor;
    }
}
