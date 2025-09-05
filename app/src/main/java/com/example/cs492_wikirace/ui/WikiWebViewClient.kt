package com.example.cs492_wikirace.ui

import android.graphics.Bitmap
import android.util.Log
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData

class WikiWebViewClient() : WebViewClient() {

    private val _currentTitle = MutableLiveData<String?>()

    val currentTitle: LiveData<String?> = _currentTitle

    private val _pageLoading = MutableLiveData<Boolean>(false)
    val pageLoading: LiveData<Boolean> = _pageLoading

    override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest): Boolean {
        val url = request.url.toString()
        val urlSplit = url.substringBeforeLast("/")
        if (urlSplit == "https://en.m.wikipedia.org/wiki") {
            val pageTitle = url.substringAfter("https://en.m.wikipedia.org/wiki/")
            _currentTitle.value = pageTitle
            return false
        }
        else {
            return true
        }
    }

    override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
        _pageLoading.value = true
    }


    override fun onPageFinished(view: WebView?, url: String?) {
        _pageLoading.value = false
    }


}