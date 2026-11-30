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

import android.os.Bundle
import androidx.preference.ListPreference
import androidx.preference.Preference
import org.nuswantara.wings.R

class StatusBarFragment : WingsBaseFragment(), Preference.OnPreferenceChangeListener {

    override val xmlResId: Int = R.xml.wings_statusbar
    override val titleResId: Int = R.string.wings_statusbar_title

    private var netTrafficMode: ListPreference? = null
    private var netTrafficDependents: List<Preference?> = emptyList()

    override fun onCreatePreferences(savedInstanceState: Bundle?, rootKey: String?) {
        super.onCreatePreferences(savedInstanceState, rootKey)

        netTrafficMode = findPreference(KEY_NET_TRAFFIC_MODE)
        netTrafficDependents = listOf(
            findPreference(KEY_NET_TRAFFIC_POSITION),
            findPreference(KEY_NET_TRAFFIC_AUTOHIDE),
            findPreference(KEY_NET_TRAFFIC_HIDE_ARROWS),
            findPreference(KEY_NET_TRAFFIC_UNITS),
            findPreference(KEY_NET_TRAFFIC_SHOW_UNITS),
        )

        netTrafficMode?.let { pref ->
            pref.onPreferenceChangeListener = this
            updateNetTrafficDependents(pref.value)
        }
    }

    override fun onPreferenceChange(preference: Preference, newValue: Any?): Boolean {
        if (preference.key == KEY_NET_TRAFFIC_MODE) {
            updateNetTrafficDependents(newValue as? String)
            return true
        }
        return false
    }

    private fun updateNetTrafficDependents(modeValue: String?) {
        val enabled = modeValue != null && modeValue != "0"
        netTrafficDependents.forEach { it?.isEnabled = enabled }
    }

    companion object {
        private const val KEY_NET_TRAFFIC_MODE = "network_traffic_mode"
        private const val KEY_NET_TRAFFIC_POSITION = "network_traffic_position"
        private const val KEY_NET_TRAFFIC_AUTOHIDE = "network_traffic_autohide"
        private const val KEY_NET_TRAFFIC_HIDE_ARROWS = "network_traffic_hide_arrows"
        private const val KEY_NET_TRAFFIC_UNITS = "network_traffic_units"
        private const val KEY_NET_TRAFFIC_SHOW_UNITS = "network_traffic_show_units"
    }
}
