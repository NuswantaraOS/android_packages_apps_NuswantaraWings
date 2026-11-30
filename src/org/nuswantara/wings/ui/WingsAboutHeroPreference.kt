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

package org.nuswantara.wings.ui

import android.content.Context
import android.os.Build
import android.os.SystemProperties
import android.util.AttributeSet
import android.widget.TextView
import androidx.preference.Preference
import androidx.preference.PreferenceViewHolder
import org.nuswantara.wings.R

/** NusantaraOS hero banner card rendered at the top of AboutFragment. */
class WingsAboutHeroPreference @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
) : Preference(context, attrs, defStyleAttr) {

    init {
        layoutResource = R.layout.wings_about_hero
        isSelectable = false
    }

    override fun onBindViewHolder(holder: PreferenceViewHolder) {
        super.onBindViewHolder(holder)
        holder.isDividerAllowedAbove = false
        holder.isDividerAllowedBelow = false

        val version = SystemProperties.get("ro.nuswantara.build.version", "6.0")
        val codename = SystemProperties.get("ro.nuswantara.codename", "Majapahit").replace('_', ' ')
        val subtitle = holder.findViewById(R.id.wings_about_hero_subtitle) as? TextView
        subtitle?.text = "v$version · $codename · Android ${Build.VERSION.RELEASE}"
    }
}
