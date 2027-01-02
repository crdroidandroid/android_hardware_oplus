/*
 * Copyright (C) 2025-2026 crDroid Android Project
 * SPDX-License-Identifier: Apache-2.0
 */

package com.crdroid.ltpo.oplus

import android.os.Binder
import android.os.Bundle
import android.os.Process
import android.os.UserHandle
import com.android.settingslib.drawer.EntriesProvider
import com.android.settingslib.drawer.EntryController
import com.android.settingslib.drawer.ProviderSwitch
import com.android.settingslib.drawer.TileUtils.META_DATA_PREFERENCE_GROUP_KEY

class LtpoSwitchProvider : EntriesProvider() {

    override fun createEntryControllers(): List<EntryController> = listOf(LtpoSwitchController())

    override fun call(method: String, uriString: String?, extras: Bundle?): Bundle? {
        if (UserHandle.getAppId(Binder.getCallingUid()) != Process.SYSTEM_UID) {
            throw SecurityException("Only Settings may access LTPO switch")
        }
        if (!LtpoController.isSupported &&
            (method == METHOD_GET_ENTRY_DATA || method == METHOD_GET_SWITCH_DATA)
        ) {
            return Bundle().apply {
                putParcelableList(EXTRA_ENTRY_DATA, ArrayList<Bundle>())
                putParcelableList(EXTRA_SWITCH_DATA, ArrayList<Bundle>())
            }
        }
        return super.call(method, uriString, extras)
    }

    private inner class LtpoSwitchController : EntryController(), ProviderSwitch {

        override fun getKey(): String = LtpoController.KEY_LTPO_SWITCH

        override fun getMetaData(): EntryController.MetaData =
            GroupMetaData(CATEGORY_DISPLAY, GROUP_KEY)
                .setOrder(ORDER)
                .setTitle(R.string.ltpo_enabled_title)
                .setSummary(R.string.ltpo_enabled_summary)

        override fun isSwitchChecked(): Boolean = LtpoController.isEnabled

        override fun onSwitchCheckedChanged(checked: Boolean): Boolean =
            LtpoController.setEnabled(requireContext(), checked)

        override fun getSwitchErrorMessage(attemptedChecked: Boolean): String =
            requireContext().getString(R.string.ltpo_error)

        private inner class GroupMetaData(
            category: String,
            private val groupKey: String,
        ) : EntryController.MetaData(category) {
            override fun build(): Bundle =
                super.build().apply { putString(META_DATA_PREFERENCE_GROUP_KEY, groupKey) }
        }
    }

    companion object {
        private const val CATEGORY_DISPLAY = "com.android.settings.category.ia.display"
        private const val GROUP_KEY = "category_other"
        private const val ORDER = -100
    }
}
