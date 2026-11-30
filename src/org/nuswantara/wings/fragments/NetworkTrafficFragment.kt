package org.nuswantara.wings.fragments

import android.os.Bundle
import androidx.preference.ListPreference
import androidx.preference.Preference
import org.nuswantara.wings.R

class NetworkTrafficFragment : WingsBaseFragment(), Preference.OnPreferenceChangeListener {

    override val xmlResId: Int = R.xml.wings_network_traffic
    override val titleResId: Int = R.string.wings_net_traffic_category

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
