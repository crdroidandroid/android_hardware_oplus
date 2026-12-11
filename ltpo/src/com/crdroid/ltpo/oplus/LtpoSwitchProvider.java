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

import android.os.Binder;
import android.os.Bundle;
import android.os.Process;

import com.android.settingslib.drawer.EntriesProvider;
import com.android.settingslib.drawer.EntryController;
import com.android.settingslib.drawer.ProviderSwitch;

import java.util.ArrayList;
import java.util.List;

/**
 * Injects the LTPO switch directly into Settings > Display, right above the
 * refresh rate controls.
 */
public class LtpoSwitchProvider extends EntriesProvider {

    private static final String CATEGORY_DISPLAY = "com.android.settings.category.ia.display";
    private static final String GROUP_KEY = "category_other";
    /* Keep in sync with the order of the refresh rate prefs in Settings' display_settings.xml */
    private static final int ORDER = -100;

    private static final String META_DATA_PREFERENCE_GROUP_KEY =
            "com.android.settings.group_key";

    @Override
    protected List<? extends EntryController> createEntryControllers() {
        final List<EntryController> controllers = new ArrayList<>();
        controllers.add(new LtpoSwitchController());
        return controllers;
    }

    @Override
    public Bundle call(String method, String uriString, Bundle extras) {
        if (Binder.getCallingUid() != Process.SYSTEM_UID) {
            throw new SecurityException("Only Settings may access LTPO switch");
        }
        if (!LtpoController.isSupported()
                && (METHOD_GET_ENTRY_DATA.equals(method) || METHOD_GET_SWITCH_DATA.equals(method))) {
            // Hide the tile when the kernel node is not available
            final Bundle bundle = new Bundle();
            bundle.putParcelableList(EXTRA_ENTRY_DATA, new ArrayList<Bundle>());
            bundle.putParcelableList(EXTRA_SWITCH_DATA, new ArrayList<Bundle>());
            return bundle;
        }
        return super.call(method, uriString, extras);
    }

    private final class LtpoSwitchController extends EntryController implements ProviderSwitch {

        @Override
        public String getKey() {
            return LtpoController.KEY_LTPO_SWITCH;
        }

        @Override
        protected MetaData getMetaData() {
            return new GroupMetaData(CATEGORY_DISPLAY, GROUP_KEY)
                    .setOrder(ORDER)
                    .setTitle(R.string.ltpo_enabled_title)
                    .setSummary(R.string.ltpo_enabled_summary);
        }

        @Override
        public boolean isSwitchChecked() {
            return LtpoController.isEnabled();
        }

        @Override
        public boolean onSwitchCheckedChanged(boolean checked) {
            return LtpoController.setEnabled(getContext(), checked);
        }

        @Override
        public String getSwitchErrorMessage(boolean attemptedChecked) {
            return getContext().getString(R.string.ltpo_error);
        }

        /* SettingsLib's MetaData has no setter for the group key yet */
        private final class GroupMetaData extends MetaData {
            private final String mGroupKey;

            GroupMetaData(String category, String groupKey) {
                super(category);
                mGroupKey = groupKey;
            }

            @Override
            protected Bundle build() {
                final Bundle bundle = super.build();
                bundle.putString(META_DATA_PREFERENCE_GROUP_KEY, mGroupKey);
                return bundle;
            }
        }
    }
}
