package com.example.cs492_wikirace.ui

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cs492_wikirace.data.RandomWikiRepository
import com.example.cs492_wikirace.data.RandomWiki
import com.example.cs492_wikirace.data.WikiService
import kotlinx.coroutines.launch

class RandomWikiViewModel : ViewModel() {
    private val repository = RandomWikiRepository(WikiService.create())

    private val _randomWiki1 = MutableLiveData<RandomWiki?>(null)
    val randomWiki1: LiveData<RandomWiki?> = _randomWiki1
    private val _randomWiki2 = MutableLiveData<RandomWiki?>(null)
    val randomWiki2: LiveData<RandomWiki?> = _randomWiki2

    private val _error = MutableLiveData<Throwable?>(null)
    val error: LiveData<Throwable?> = _error

    private val _loading = MutableLiveData<Boolean>(false)
    val loading: LiveData<Boolean> = _loading

    fun loadRandomWiki() {
        viewModelScope.launch {
            _loading.value = true
            val result1 = repository.loadRandomWiki()
            val result2 = repository.loadRandomWiki()
            _loading.value = false
            _error.value = result1.exceptionOrNull()
            _randomWiki1.value = result1.getOrNull()
            _error.value = result2.exceptionOrNull()
            _randomWiki2.value = result2.getOrNull()
        }
    }

    fun clearData() {
        _randomWiki1.value = null
        _randomWiki2.value = null
        _error.value = null
        _loading.value = false
    }
}