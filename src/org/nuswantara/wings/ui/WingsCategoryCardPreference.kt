/*
 * Copyright (C) 2021 Nusantara Android Development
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
import android.content.res.ColorStateList
import android.util.AttributeSet
import android.view.View
import androidx.preference.Preference
import androidx.preference.PreferenceViewHolder
import org.nuswantara.wings.R

/**
 * NusantaraWings-signature 28dp rounded category card preference with a colorful squircle icon badge.
 */
class WingsCategoryCardPreference @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = androidx.preference.R.attr.preferenceStyle,
) : Preference(context, attrs, defStyleAttr) {

    private val badgeColor: Int

    init {
        layoutResource = R.layout.wings_category_card
        val ta = context.obtainStyledAttributes(attrs, R.styleable.WingsCategoryCardPreference)
        badgeColor = ta.getColor(
            R.styleable.WingsCategoryCardPreference_badgeColor,
            context.getColor(R.color.wings_badge_blue),
        )
        ta.recycle()
    }

    override fun onBindViewHolder(holder: PreferenceViewHolder) {
        super.onBindViewHolder(holder)
        holder.isDividerAllowedAbove = false
        holder.isDividerAllowedBelow = false
        val badge = holder.findViewById(R.id.wings_card_badge) as? View
        badge?.backgroundTintList = ColorStateList.valueOf(badgeColor)
    }
}
