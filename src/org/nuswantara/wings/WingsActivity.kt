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

package org.nuswantara.wings

import android.os.Build
import android.os.Bundle
import android.os.SystemProperties
import android.view.MenuItem
import android.view.View
import android.widget.TextView
import androidx.activity.OnBackPressedCallback
import androidx.fragment.app.Fragment
import androidx.preference.Preference
import androidx.preference.PreferenceFragmentCompat
import androidx.viewpager2.adapter.FragmentStateAdapter
import androidx.viewpager2.widget.ViewPager2
import com.android.settingslib.collapsingtoolbar.CollapsingToolbarBaseActivity
import org.nuswantara.wings.fragments.AboutFragment
import org.nuswantara.wings.fragments.TabHardwareFragment
import org.nuswantara.wings.fragments.TabLockscreenFragment
import org.nuswantara.wings.fragments.TabStatusbarFragment
import org.nuswantara.wings.fragments.TabSystemFragment
import org.nuswantara.wings.fragments.WingsBaseFragment
import org.nuswantara.wings.ui.WingsBubbleNavBar

class WingsActivity :
    CollapsingToolbarBaseActivity(),
    PreferenceFragmentCompat.OnPreferenceStartFragmentCallback {

    private lateinit var hubContainer: View
    private lateinit var detailContainer: View
    private lateinit var bubbleNav: WingsBubbleNavBar
    private lateinit var viewPager: ViewPager2

    private var launchedDirectlyToDetail = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.wings_activity)
        setTitle(R.string.wings_title)

        hubContainer = findViewById(R.id.wings_hub_container)
        detailContainer = findViewById(R.id.wings_detail_container)
        bubbleNav = findViewById(R.id.wings_bubble_nav)
        viewPager = findViewById(R.id.wings_view_pager)

        setupBanner()
        setupTabsAndPager()

        supportFragmentManager.addOnBackStackChangedListener {
            syncContainerVisibilityAndTitle()
        }

        onBackPressedDispatcher.addCallback(
            this,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    handleBackNavigation()
                }
            },
        )

        val initialFragmentName = intent.getStringExtra(EXTRA_FRAGMENT)
        if (!initialFragmentName.isNullOrBlank()) {
            launchedDirectlyToDetail = true
            if (savedInstanceState == null) {
                val fragment = instantiateFragment(initialFragmentName)
                if (fragment != null) {
                    hubContainer.visibility = View.GONE
                    detailContainer.visibility = View.VISIBLE
                    supportFragmentManager
                        .beginTransaction()
                        .replace(R.id.wings_detail_container, fragment)
                        .commit()
                }
            }
        } else {
            syncContainerVisibilityAndTitle()
        }
    }

    private fun setupBanner() {
        val version = SystemProperties.get("ro.nuswantara.build.version", "6.0")
        val codename = SystemProperties.get("ro.nuswantara.codename", "Majapahit").replace('_', ' ')
        val subtitle = findViewById<TextView>(R.id.wings_banner_subtitle)
        subtitle.text = "v$version · $codename · Android ${Build.VERSION.RELEASE}"

        findViewById<View>(R.id.wings_header_banner).setOnClickListener {
            openDetailFragment(AboutFragment::class.java.name, getString(R.string.wings_about_title))
        }
    }

    private fun setupTabsAndPager() {
        val tabs = listOf(
            WingsBubbleNavBar.TabSpec(
                titleRes = R.string.wings_tab_system,
                iconRes = R.drawable.ic_wings_system,
                activeColorRes = R.color.wings_tab_system_active,
                pillBgColorRes = R.color.wings_tab_system_bg,
            ),
            WingsBubbleNavBar.TabSpec(
                titleRes = R.string.wings_tab_lockscreen,
                iconRes = R.drawable.ic_wings_lockscreen,
                activeColorRes = R.color.wings_tab_lockscreen_active,
                pillBgColorRes = R.color.wings_tab_lockscreen_bg,
            ),
            WingsBubbleNavBar.TabSpec(
                titleRes = R.string.wings_tab_statusbar,
                iconRes = R.drawable.ic_wings_statusbar,
                activeColorRes = R.color.wings_tab_statusbar_active,
                pillBgColorRes = R.color.wings_tab_statusbar_bg,
            ),
            WingsBubbleNavBar.TabSpec(
                titleRes = R.string.wings_tab_hardware,
                iconRes = R.drawable.ic_wings_buttons,
                activeColorRes = R.color.wings_tab_hardware_active,
                pillBgColorRes = R.color.wings_tab_hardware_bg,
            ),
        )

        viewPager.adapter = object : FragmentStateAdapter(this) {
            override fun getItemCount(): Int = tabs.size
            override fun createFragment(position: Int): Fragment =
                when (position) {
                    0 -> TabSystemFragment()
                    1 -> TabLockscreenFragment()
                    2 -> TabStatusbarFragment()
                    else -> TabHardwareFragment()
                }
        }
        viewPager.offscreenPageLimit = 3

        bubbleNav.setTabs(tabs, initialIndex = 0)
        bubbleNav.setOnTabSelectedListener { index ->
            if (viewPager.currentItem != index) {
                viewPager.setCurrentItem(index, true)
            }
        }

        viewPager.registerOnPageChangeCallback(
            object : ViewPager2.OnPageChangeCallback() {
                override fun onPageSelected(position: Int) {
                    bubbleNav.setSelectedTab(position, notify = false, animate = true)
                }
            },
        )
    }

    override fun onPreferenceStartFragment(
        caller: PreferenceFragmentCompat,
        pref: Preference,
    ): Boolean {
        val fragmentName = pref.fragment ?: return false
        return openDetailFragment(fragmentName, pref.title, pref.extras)
    }

    private fun openDetailFragment(
        fragmentName: String,
        titleText: CharSequence? = null,
        args: Bundle? = null,
    ): Boolean {
        val fragment = instantiateFragment(fragmentName) ?: return false
        if (args != null) {
            fragment.arguments = args
        }

        hubContainer.visibility = View.GONE
        detailContainer.visibility = View.VISIBLE

        supportFragmentManager
            .beginTransaction()
            .replace(R.id.wings_detail_container, fragment)
            .addToBackStack(fragmentName)
            .commit()

        if (!titleText.isNullOrBlank()) {
            title = titleText
        }
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) {
            handleBackNavigation()
            return true
        }
        return super.onOptionsItemSelected(item)
    }

    override fun onNavigateUp(): Boolean {
        handleBackNavigation()
        return true
    }

    private fun handleBackNavigation() {
        if (supportFragmentManager.backStackEntryCount > 0) {
            supportFragmentManager.popBackStack()
        } else {
            finish()
        }
    }

    private fun syncContainerVisibilityAndTitle() {
        val inDetail = launchedDirectlyToDetail || supportFragmentManager.backStackEntryCount > 0
        hubContainer.visibility = if (inDetail) View.GONE else View.VISIBLE
        detailContainer.visibility = if (inDetail) View.VISIBLE else View.GONE

        if (inDetail) {
            val current = supportFragmentManager.findFragmentById(R.id.wings_detail_container)
            if (current is WingsBaseFragment) {
                setTitle(current.titleResId)
            }
        } else {
            setTitle(R.string.wings_title)
        }
    }

    private fun instantiateFragment(fragmentName: String): Fragment? {
        return try {
            supportFragmentManager.fragmentFactory.instantiate(classLoader, fragmentName)
        } catch (e: Fragment.InstantiationException) {
            null
        }
    }

    companion object {
        const val EXTRA_FRAGMENT = "org.nuswantara.wings.EXTRA_FRAGMENT"
    }
}
