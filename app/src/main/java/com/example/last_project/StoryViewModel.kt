package com.example.last_project

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import db.Story
import kotlinx.coroutines.launch

class StoryViewModel : ViewModel() {

    private val repository = StoryRepository()

    private val _stories = MutableLiveData<List<Story>>()
    val stories: LiveData<List<Story>> = _stories

    private val _isLoading = MutableLiveData<Boolean>(false)
    val isLoading: LiveData<Boolean> = _isLoading

    init {
        loadStories()
    }

    fun loadStories() {
        viewModelScope.launch {
            _isLoading.value = true
            val list = repository.getAllStories()
            _stories.value = list
            _isLoading.value = false
        }
    }

    fun uploadDefaultData() {
        viewModelScope.launch {
            _isLoading.value = true
            repository.uploadInitialData {
                loadStories()
            }
        }
    }
}