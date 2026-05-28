package com.nadiub.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nadiub.app.data.model.Service
import com.nadiub.app.data.repository.Resource
import com.nadiub.app.data.repository.ServiceRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class ServiceViewModel(
    private val repository: ServiceRepository
) : ViewModel() {

    private val _serviceListState = MutableStateFlow<Resource<List<Service>>>(Resource.Loading())
    val serviceListState: StateFlow<Resource<List<Service>>> = _serviceListState

    private val _insertState = MutableStateFlow<Resource<Unit>?>(null)
    val insertState: StateFlow<Resource<Unit>?> = _insertState

    fun getServicesByUmkmId(umkmId: String) {
        viewModelScope.launch {
            repository.getServicesByUmkmId(umkmId).collect { result ->
                _serviceListState.value = result
            }
        }
    }

    fun insertService(service: Service) {
        viewModelScope.launch {
            repository.insertService(service).collect { result ->
                _insertState.value = result
            }
        }
    }

    fun resetInsertState() {
        _insertState.value = null
    }
}