/*
 * Copyright (C) 2018-2026 crDroid Android Project
 * SPDX-License-Identifier: Apache-2.0
 */

package com.crdroid.ltpo.oplus

import android.util.Log
import java.io.File
import java.io.IOException

object Utils {
    private const val TAG = "LtpoUtils"

    fun writeValue(filename: String, value: String): Boolean =
        try {
            File(filename).writeText(value)
            true
        } catch (e: IOException) {
            Log.e(TAG, "Failed to write $filename", e)
            false
        }

    fun readLine(filename: String): String? =
        try {
            File(filename).bufferedReader().use { it.readLine() }
        } catch (e: IOException) {
            null
        }

    fun fileWritable(filename: String): Boolean =
        File(filename).let { it.exists() && it.canWrite() }
}
