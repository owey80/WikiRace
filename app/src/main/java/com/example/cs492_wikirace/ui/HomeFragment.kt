package com.example.cs492_wikirace.ui

import android.os.Bundle
import android.view.View
import android.widget.Button
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.example.cs492_wikirace.R
import com.google.android.material.appbar.MaterialToolbar

class HomeFragment: Fragment(R.layout.home) {
    private val viewModel: RandomWikiViewModel by activityViewModels()

    private lateinit var appBarConfigResult: MaterialToolbar

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        requireActivity().findViewById<MaterialToolbar>(R.id.top_app_bar).isVisible = false


        // Set up navigation for play button
        view.findViewById<Button>(R.id.b_play).setOnClickListener {
            viewModel.loadRandomWiki()
            findNavController().navigate(R.id.action_to_game)
        }

        // Set up navigation for settings button
        view.findViewById<Button>(R.id.b_settings).setOnClickListener {
            findNavController().navigate(R.id.action_to_settings)
        }
    }

}