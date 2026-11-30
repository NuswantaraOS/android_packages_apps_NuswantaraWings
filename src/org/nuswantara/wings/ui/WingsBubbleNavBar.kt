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
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.transition.AutoTransition
import android.transition.TransitionManager
import android.util.AttributeSet
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.annotation.ColorRes
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import org.nuswantara.wings.R

/**
 * NusantaraWings-signature expanding colorful bubble pill navigation bar.
 * Active tab expands smoothly to reveal a tinted pill with icon + bold label;
 * inactive tabs remain compact colored icons.
 */
class WingsBubbleNavBar @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
) : LinearLayout(context, attrs, defStyleAttr) {

    data class TabSpec(
        @StringRes val titleRes: Int,
        @DrawableRes val iconRes: Int,
        @ColorRes val activeColorRes: Int,
        @ColorRes val pillBgColorRes: Int,
    )

    private data class TabHolder(
        val spec: TabSpec,
        val container: LinearLayout,
        val icon: ImageView,
        val label: TextView,
    )

    private val holders = mutableListOf<TabHolder>()
    private var selectedIndex: Int = 0
    private var onTabSelectedListener: ((Int) -> Unit)? = null

    init {
        orientation = HORIZONTAL
        gravity = Gravity.CENTER
        setBackgroundResource(R.drawable.wings_nav_bar_bg)
        val pad = dp(6)
        setPadding(pad, pad, pad, pad)
    }

    fun setTabs(tabs: List<TabSpec>, initialIndex: Int = 0) {
        removeAllViews()
        holders.clear()

        tabs.forEachIndexed { index, spec ->
            val tabView = LinearLayout(context).apply {
                orientation = HORIZONTAL
                gravity = Gravity.CENTER
                isClickable = true
                isFocusable = true
                setPadding(dp(14), dp(10), dp(14), dp(10))
                layoutParams = LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f)
            }

            val icon = ImageView(context).apply {
                layoutParams = LayoutParams(dp(20), dp(20))
                setImageResource(spec.iconRes)
                importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_NO
            }

            val label = TextView(context).apply {
                layoutParams = LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT).apply {
                    marginStart = dp(8)
                }
                setText(spec.titleRes)
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f)
                setTypeface(typeface, Typeface.BOLD)
                maxLines = 1
                isSingleLine = true
            }

            tabView.addView(icon)
            tabView.addView(label)
            tabView.setOnClickListener {
                setSelectedTab(index, notify = true, animate = true)
            }

            addView(tabView)
            holders.add(TabHolder(spec, tabView, icon, label))
        }

        selectedIndex = initialIndex.coerceIn(0, (tabs.size - 1).coerceAtLeast(0))
        applySelectionState(animate = false)
    }

    fun setOnTabSelectedListener(listener: (Int) -> Unit) {
        onTabSelectedListener = listener
    }

    fun setSelectedTab(index: Int, notify: Boolean = false, animate: Boolean = true) {
        if (index !in holders.indices) return
        if (index == selectedIndex && !notify) return
        val changed = index != selectedIndex
        selectedIndex = index
        applySelectionState(animate)
        if (notify && changed) {
            onTabSelectedListener?.invoke(index)
        }
    }

    private fun applySelectionState(animate: Boolean) {
        if (animate && isLaidOut) {
            val transition = AutoTransition().apply { duration = 180L }
            TransitionManager.beginDelayedTransition(this, transition)
        }

        holders.forEachIndexed { index, holder ->
            val isActive = index == selectedIndex
            val activeColor = context.getColor(holder.spec.activeColorRes)
            val pillColor = context.getColor(holder.spec.pillBgColorRes)

            val lp = holder.container.layoutParams as LayoutParams
            lp.weight = if (isActive) 1.85f else 1f
            holder.container.layoutParams = lp

            if (isActive) {
                holder.container.background = GradientDrawable().apply {
                    shape = GradientDrawable.RECTANGLE
                    cornerRadius = dp(100).toFloat()
                    setColor(pillColor)
                }
                holder.icon.imageTintList = ColorStateList.valueOf(activeColor)
                holder.label.setTextColor(activeColor)
                holder.label.visibility = View.VISIBLE
            } else {
                holder.container.setBackgroundColor(Color.TRANSPARENT)
                holder.icon.imageTintList = ColorStateList.valueOf(activeColor)
                holder.label.visibility = View.GONE
            }
        }
    }

    private fun dp(value: Int): Int =
        TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP,
            value.toFloat(),
            resources.displayMetrics,
        ).toInt()
}
