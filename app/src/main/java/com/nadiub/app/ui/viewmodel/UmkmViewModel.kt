package com.nadiub.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nadiub.app.data.model.Umkm
import com.nadiub.app.data.repository.Resource
import com.nadiub.app.data.repository.UmkmRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class UmkmViewModel(
    private val repository: UmkmRepository
) : ViewModel() {

    private val _umkmListState = MutableStateFlow<Resource<List<Umkm>>>(Resource.Loading())
    val umkmListState: StateFlow<Resource<List<Umkm>>> = _umkmListState

    private val _umkmDetailState = MutableStateFlow<Resource<Umkm>?>(null)
    val umkmDetailState: StateFlow<Resource<Umkm>?> = _umkmDetailState

    private val _insertState = MutableStateFlow<Resource<Unit>?>(null)
    val insertState: StateFlow<Resource<Unit>?> = _insertState

    init {
        getAllUmkm()
    }

    fun getAllUmkm() {
        viewModelScope.launch {
            repository.getAllUmkm().collect { result ->
                _umkmListState.value = result
            }
        }
    }

    fun getUmkmById(id: String) {
        viewModelScope.launch {
            repository.getUmkmById(id).collect { result ->
                _umkmDetailState.value = result
            }
        }
    }

    fun insertUmkm(umkm: Umkm) {
        viewModelScope.launch {
            repository.insertUmkm(umkm).collect { result ->
                _insertState.value = result
            }
        }
    }

    fun resetInsertState() {
        _insertState.value = null
    }
}