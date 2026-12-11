/*
 * Copyright (C) 2018-2025 crDroid Android Project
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

import android.util.Log;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.IOException;

public class Utils {
    private static final String TAG = "LtpoUtils";

    /**
     * Write a string value to the specified file.
     * @param filename      The filename
     * @param value         The value
     * @return              Whether the write succeeded
     */
    public static boolean writeValue(String filename, String value) {
        if (filename == null || value == null) {
            return false;
        }
        try (FileOutputStream fos = new FileOutputStream(new File(filename))) {
            fos.write(value.getBytes());
            fos.flush();
            return true;
        } catch (IOException e) {
            Log.e(TAG, "Failed to write " + filename, e);
            return false;
        }
    }

    public static String readLine(String filename) {
        if (filename == null) {
            return null;
        }
        try (BufferedReader br = new BufferedReader(new FileReader(filename), 1024)) {
            return br.readLine();
        } catch (IOException e) {
            return null;
        }
    }

    /**
     * Check if the specified file exists.
     * @param filename      The filename
     * @return              Whether the file exists or not
     */
    public static boolean fileExists(String filename) {
        if (filename == null) {
            return false;
        }
        return new File(filename).exists();
    }

    public static boolean fileWritable(String filename) {
        return fileExists(filename) && new File(filename).canWrite();
    }
}
