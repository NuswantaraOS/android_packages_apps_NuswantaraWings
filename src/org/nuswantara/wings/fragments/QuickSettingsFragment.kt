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

class QuickSettingsFragment : WingsBaseFragment(), Preference.OnPreferenceChangeListener {

    override val xmlResId: Int = R.xml.wings_quick_settings
    override val titleResId: Int = R.string.wings_qs_title

    private var brightnessSlider: ListPreference? = null
    private var brightnessPosition: Preference? = null
    private var autoBrightness: Preference? = null

    override fun onCreatePreferences(savedInstanceState: Bundle?, rootKey: String?) {
        super.onCreatePreferences(savedInstanceState, rootKey)

        brightnessSlider = findPreference(KEY_QS_SHOW_BRIGHTNESS_SLIDER)
        brightnessPosition = findPreference(KEY_QS_BRIGHTNESS_SLIDER_POSITION)
        autoBrightness = findPreference(KEY_QS_SHOW_AUTO_BRIGHTNESS)

        brightnessSlider?.let { pref ->
            pref.onPreferenceChangeListener = this
            updateBrightnessDependents(pref.value)
        }
    }

    override fun onPreferenceChange(preference: Preference, newValue: Any?): Boolean {
        if (preference.key == KEY_QS_SHOW_BRIGHTNESS_SLIDER) {
            updateBrightnessDependents(newValue as? String)
            return true
        }
        return false
    }

    private fun updateBrightnessDependents(sliderValue: String?) {
        val enabled = sliderValue != null && sliderValue != "0"
        brightnessPosition?.isEnabled = enabled
        autoBrightness?.isEnabled = enabled
    }

    companion object {
        private const val KEY_QS_SHOW_BRIGHTNESS_SLIDER = "qs_show_brightness_slider"
        private const val KEY_QS_BRIGHTNESS_SLIDER_POSITION = "qs_brightness_slider_position"
        private const val KEY_QS_SHOW_AUTO_BRIGHTNESS = "qs_show_auto_brightness"
    }
}
