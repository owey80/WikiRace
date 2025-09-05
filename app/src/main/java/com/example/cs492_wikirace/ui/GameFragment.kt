package com.example.cs492_wikirace.ui

import android.animation.ValueAnimator
import android.content.SharedPreferences
import android.os.Bundle
import android.os.SystemClock
import android.util.Log
import android.view.View
import android.webkit.WebView
import android.widget.TextView
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import androidx.preference.PreferenceManager
import com.example.cs492_wikirace.R
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.progressindicator.CircularProgressIndicator

class GameFragment: Fragment(R.layout.game) {
    private val viewModel: RandomWikiViewModel by activityViewModels()
    private val pageWebViewClient = WikiWebViewClient()

    private lateinit var goalTextView: TextView
    private lateinit var timerTextView: TextView
    private lateinit var navigationsTextView: TextView
    private var timer: ValueAnimator? = null
    private var startTimeSeconds: Int = 0
    private var navigationCount = -1

    private lateinit var prefs: SharedPreferences
    private lateinit var pageWV: WebView
    private var startTitle: String = ""
    private var endTitle: String = ""
    private var currentTitleGlobal: String = ""
    private lateinit var loadingIndicator: CircularProgressIndicator

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        requireActivity().findViewById<MaterialToolbar>(R.id.top_app_bar).isVisible = true
        requireActivity().findViewById<MaterialToolbar>(R.id.top_app_bar_layout).isVisible = true

        prefs = PreferenceManager.getDefaultSharedPreferences(requireContext())

        goalTextView = requireActivity().findViewById(R.id.tv_goal)
        goalTextView.text = ""
        navigationsTextView = requireActivity().findViewById(R.id.tv_navigations)
        navigationsTextView.text = "0"
        timerTextView = requireActivity().findViewById(R.id.tv_timer)

        navigationsTextView.visibility = View.VISIBLE
        goalTextView.visibility = View.VISIBLE

        if (savedInstanceState != null) {
            startTimeSeconds = savedInstanceState.getString("timerSeconds", "0").toInt()
            timerTextView.text = startTimeSeconds.toString()
        }
        else
            timerTextView.text = "0"
        startTimer()

        val timerToggle = prefs.getString(getString(R.string.pref_toggle_timer_key), getString(R.string.pref_toggle_timer_default_value))
        if (timerToggle.toBoolean()) {
            timerTextView.visibility = View.VISIBLE
        }
        else
            timerTextView.visibility = View.INVISIBLE

        loadingIndicator = view.findViewById(R.id.page_loading_indicator)
        pageWV = view.findViewById(R.id.page_WV)
        pageWV.webViewClient = pageWebViewClient
        pageWV.settings.javaScriptEnabled = true
        pageWV.settings.loadWithOverviewMode = true
        pageWV.settings.useWideViewPort = true

        prefs = PreferenceManager.getDefaultSharedPreferences(requireContext())

        if (savedInstanceState != null) {
            pageWV.restoreState(savedInstanceState)
            startTitle = savedInstanceState.getString("startTitle", "")
            endTitle = savedInstanceState.getString("endTitle", "")
            currentTitleGlobal = savedInstanceState.getString("currentTitleGlobal", "")
            navigationCount = savedInstanceState.getInt("navigationCount", -1)
            goalTextView.text = endTitle
            navigationsTextView.text = navigationCount.toString()
        } else {
            val start = prefs.getString(getString(R.string.pref_start_point_key), null)
            val end = prefs.getString(getString(R.string.pref_end_point_key), null)

            if (start == null || start == "") {
                viewModel.randomWiki1.observe(viewLifecycleOwner) { wiki ->
                    if (wiki != null) {
                        startTitle = wiki.query.random[0].title
                        pageWV.loadUrl("https://en.wikipedia.org/wiki/${startTitle}")
                        Log.d("GameFragment", startTitle)
                    }
                }
            }
            else {
                startTitle = start
                pageWV.loadUrl("https://en.wikipedia.org/wiki/${start}")
                Log.d("GameFragment", startTitle)
            }
            if (end == null || end == "") {
                viewModel.randomWiki2.observe(viewLifecycleOwner) { wiki ->
                    if (wiki != null) {
                        endTitle = wiki.query.random[0].title
                        Log.d("GameFragment", endTitle)
                        goalTextView.text = endTitle
                    }
                }
            }
            else {
                endTitle = end
                Log.d("GameFragment", endTitle)
                goalTextView.text = endTitle
            }
        }

        pageWebViewClient.currentTitle.observe(viewLifecycleOwner) { currentTitle ->
            if (currentTitle != null) {
                val parsedTitle = currentTitle.replace("_".toRegex(), " ")
                if (parsedTitle.lowercase() == endTitle.lowercase()) {
                    // navigate to results screen
                    Log.d("GameFragment", "Victory")

                    val bundle = Bundle().apply {
                        if (timerToggle.toBoolean()){
                            putString("results", "It took you ${timerTextView.text} seconds and ${navigationCount + 2} navigation(s) to " +
                                    "navigate from ${startTitle} to ${endTitle} and beat Wikirace!" )
                        }
                        else{
                            putString("results", "It took you ${navigationCount + 2} navigation(s) to " +
                                    "navigate from ${startTitle} to ${endTitle} and beat Wikirace!" )
                        }

                    }

                    findNavController().navigate(R.id.game_to_results, bundle)
                }
                if (currentTitleGlobal.isNotEmpty() && startTitle.isNotEmpty() && endTitle.isNotEmpty()) {
                    navigationCount++
                    navigationsTextView.text = navigationCount.toString()
                }
                currentTitleGlobal = parsedTitle
            }
        }

        pageWebViewClient.pageLoading.observe(viewLifecycleOwner) { pageLoading ->
            if (pageLoading) {
                loadingIndicator.visibility = View.VISIBLE
                pageWV.visibility = View.INVISIBLE
            }
            else {
                loadingIndicator.visibility = View.INVISIBLE
                pageWV.visibility = View.VISIBLE
            }
        }


    }
    private fun startTimer() {
        val startTime = SystemClock.elapsedRealtime()

        Log.d("GameFragment", startTimeSeconds.toString())

        timer = ValueAnimator.ofInt(startTimeSeconds, Integer.MAX_VALUE).apply {
            duration = Long.MAX_VALUE
            addUpdateListener {
                val elapsedTime = SystemClock.elapsedRealtime() - startTime + startTimeSeconds * 1000
                val seconds = (elapsedTime / 1000).toInt()
                timerTextView.text = seconds.toString()
            }
            start()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        viewModel.clearData()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        if (::pageWV.isInitialized) {
            pageWV.saveState(outState)
        }
        outState.putString("startTitle", startTitle)
        outState.putString("endTitle", endTitle)
        outState.putString("currentTitleGlobal", currentTitleGlobal)
        if (navigationCount > -1)
            outState.putInt("navigationCount", navigationCount)
        else
            outState.putInt("navigationCount", 0)
        if (::timerTextView.isInitialized) {
            outState.putString("timerSeconds", timerTextView.text.toString())
        }
    }
}