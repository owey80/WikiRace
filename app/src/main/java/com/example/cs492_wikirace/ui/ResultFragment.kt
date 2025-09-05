package com.example.cs492_wikirace.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.activity.OnBackPressedCallback
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.navigation.ui.AppBarConfiguration
import com.example.cs492_wikirace.R
import com.google.android.material.appbar.MaterialToolbar

class ResultFragment : Fragment(R.layout.fragment_results) {
    private lateinit var resultsMessageTV: TextView

    private lateinit var appBarConfigResult: MaterialToolbar

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        appBarConfigResult = requireActivity().findViewById(R.id.top_app_bar)
        appBarConfigResult.visibility = View.INVISIBLE

        resultsMessageTV = view.findViewById(R.id.results_message_TV)

        val message = requireArguments().getString("results")


        resultsMessageTV.text = message

        view.findViewById<Button>(R.id.btn_share).setOnClickListener {
            share(message)
        }

        view.findViewById<Button>(R.id.btn_navigate_back).setOnClickListener {
            findNavController().navigate(R.id.home)
        }

        requireActivity().onBackPressedDispatcher.addCallback(
            viewLifecycleOwner,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {}
            }
        )
    }

    private fun share(message: String?) {
        val shareText = message
        val intent: Intent = Intent().apply {
            action = Intent.ACTION_SEND
            putExtra(Intent.EXTRA_TEXT, shareText)
            type = "text/plain"
        }
        startActivity(Intent.createChooser(intent, null))
    }
}