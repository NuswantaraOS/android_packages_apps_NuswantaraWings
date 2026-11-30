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

package org.nuswantara.wings

import android.os.Bundle
import android.view.MenuItem
import androidx.fragment.app.Fragment
import androidx.preference.Preference
import androidx.preference.PreferenceFragmentCompat
import com.android.settingslib.collapsingtoolbar.CollapsingToolbarBaseActivity
import org.nuswantara.wings.fragments.WingsBaseFragment
import org.nuswantara.wings.fragments.WingsDashboardFragment

class WingsActivity :
    CollapsingToolbarBaseActivity(),
    PreferenceFragmentCompat.OnPreferenceStartFragmentCallback {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.wings_activity)

        supportFragmentManager.addOnBackStackChangedListener {
            updateToolbarTitleFromCurrentFragment()
        }

        if (savedInstanceState == null) {
            val initialFragmentName = intent.getStringExtra(EXTRA_FRAGMENT)
            val initialFragment: Fragment =
                if (!initialFragmentName.isNullOrBlank()) {
                    instantiateFragment(initialFragmentName) ?: WingsDashboardFragment()
                } else {
                    WingsDashboardFragment()
                }
            supportFragmentManager
                .beginTransaction()
                .replace(R.id.wings_content, initialFragment)
                .commit()
        }
    }

    override fun onPreferenceStartFragment(
        caller: PreferenceFragmentCompat,
        pref: Preference,
    ): Boolean {
        val fragmentName = pref.fragment ?: return false
        val fragment = instantiateFragment(fragmentName) ?: return false
        fragment.arguments = pref.extras

        supportFragmentManager
            .beginTransaction()
            .replace(R.id.wings_content, fragment)
            .addToBackStack(fragmentName)
            .commit()

        pref.title?.let { title = it }
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == android.R.id.home) {
            if (supportFragmentManager.backStackEntryCount > 0) {
                supportFragmentManager.popBackStack()
            } else {
                finish()
            }
            return true
        }
        return super.onOptionsItemSelected(item)
    }

    override fun onNavigateUp(): Boolean {
        if (supportFragmentManager.backStackEntryCount > 0) {
            supportFragmentManager.popBackStack()
            return true
        }
        finish()
        return true
    }

    private fun instantiateFragment(fragmentName: String): Fragment? {
        return try {
            supportFragmentManager.fragmentFactory.instantiate(classLoader, fragmentName)
        } catch (e: Fragment.InstantiationException) {
            null
        }
    }

    private fun updateToolbarTitleFromCurrentFragment() {
        val current = supportFragmentManager.findFragmentById(R.id.wings_content)
        if (current is WingsBaseFragment) {
            setTitle(current.titleResId)
        } else {
            setTitle(R.string.wings_title)
        }
    }

    companion object {
        const val EXTRA_FRAGMENT = "org.nuswantara.wings.EXTRA_FRAGMENT"
    }
}
