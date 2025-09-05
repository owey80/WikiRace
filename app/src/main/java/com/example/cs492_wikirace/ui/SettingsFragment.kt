package com.example.cs492_wikirace.ui

import android.os.Bundle
import android.view.View
import androidx.core.view.isVisible
import androidx.preference.PreferenceFragmentCompat
import com.example.cs492_wikirace.R
import com.google.android.material.appbar.MaterialToolbar

class SettingsFragment : PreferenceFragmentCompat(){
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        requireActivity().findViewById<MaterialToolbar>(R.id.top_app_bar).isVisible = true
        requireActivity().findViewById<MaterialToolbar>(R.id.top_app_bar_layout).isVisible = false
    }

    override fun onCreatePreferences(savedInstanceState: Bundle?, rootKey: String?) {
        setPreferencesFromResource(R.xml.settings, rootKey)
    }
}