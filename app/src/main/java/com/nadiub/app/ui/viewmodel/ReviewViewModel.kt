package com.nadiub.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nadiub.app.data.model.Review
import com.nadiub.app.data.repository.Resource
import com.nadiub.app.data.repository.ReviewRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class ReviewViewModel(
    private val repository: ReviewRepository
) : ViewModel() {

    private val _reviewListState = MutableStateFlow<Resource<List<Review>>>(Resource.Loading())
    val reviewListState: StateFlow<Resource<List<Review>>> = _reviewListState

    private val _insertState = MutableStateFlow<Resource<Unit>?>(null)
    val insertState: StateFlow<Resource<Unit>?> = _insertState

    fun getReviewsByUmkmId(umkmId: String) {
        viewModelScope.launch {
            repository.getReviewsByUmkmId(umkmId).collect { result ->
                _reviewListState.value = result
            }
        }
    }

    fun insertReview(review: Review) {
        viewModelScope.launch {
            repository.insertReview(review).collect { result ->
                _insertState.value = result
            }
        }
    }

    fun resetInsertState() {
        _insertState.value = null
    }
}