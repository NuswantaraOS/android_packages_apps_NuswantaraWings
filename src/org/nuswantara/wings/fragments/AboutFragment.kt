/*
 * Copyright (C) 2026 NuswantaraOS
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

package org.nuswantara.wings.fragments

import android.os.Build
import android.os.Bundle
import android.os.SystemProperties
import androidx.preference.Preference
import org.nuswantara.wings.R

class AboutFragment : WingsBaseFragment() {

    override val xmlResId: Int = R.xml.wings_about
    override val titleResId: Int = R.string.wings_about_title

    override fun onCreatePreferences(savedInstanceState: Bundle?, rootKey: String?) {
        super.onCreatePreferences(savedInstanceState, rootKey)

        val unknown = getString(R.string.wings_unknown)
        val version = prop("ro.nuswantara.build.version", unknown)
        val codename = prop("ro.nuswantara.codename", unknown).replace('_', ' ')
        val buildType = prop("ro.nuswantara.build.type", unknown)
        val maintainer = prop("ro.nuswantara.maintainer", unknown).replace('_', ' ')
        val buildDate = prop("ro.nuswantara.build.date", unknown)
        val lineageBase = prop("ro.lineage.build.version", unknown)

        findPreference<Preference>("about_version")?.summary =
            getString(R.string.wings_about_version_format, version, codename)
        findPreference<Preference>("about_build_type")?.summary = buildType
        findPreference<Preference>("about_maintainer")?.summary = maintainer
        findPreference<Preference>("about_device")?.summary =
            "${Build.MODEL} (${Build.DEVICE})"
        findPreference<Preference>("about_android_base")?.summary =
            getString(R.string.wings_about_base_format, Build.VERSION.RELEASE, lineageBase)
        findPreference<Preference>("about_build_date")?.summary = buildDate
    }

    private fun prop(key: String, fallback: String): String {
        val value = SystemProperties.get(key, "")
        return if (value.isNotBlank()) value else fallback
    }
}
