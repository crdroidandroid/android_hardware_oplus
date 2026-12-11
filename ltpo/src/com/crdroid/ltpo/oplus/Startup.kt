/*
 * Copyright (C) 2018-2026 crDroid Android Project
 * SPDX-License-Identifier: Apache-2.0
 */

package com.crdroid.ltpo.oplus

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.UserHandle
import android.util.Log

class Startup : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_LOCKED_BOOT_COMPLETED &&
            intent.action != Intent.ACTION_BOOT_COMPLETED
        ) {
            return
        }

        if (UserHandle.myUserId() != UserHandle.USER_SYSTEM) {
            Log.d(TAG, "Not running as the system user")
            return
        }

        if (restored) {
            return
        }
        restored = true

        Log.d(TAG, "Restoring LTPO settings")
        LtpoController.restore(context)
    }

    companion object {
        private const val TAG = "Startup"
        private var restored = false
    }
}
