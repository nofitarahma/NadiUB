package com.nadiub.app.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nadiub.app.data.local.SessionManager
import com.nadiub.app.data.model.User
import com.nadiub.app.data.repository.ProfileRepository
import com.nadiub.app.data.repository.Resource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class ProfileViewModel(
    private val repository: ProfileRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _profileState = MutableStateFlow<Resource<User>?>(null)
    val profileState: StateFlow<Resource<User>?> = _profileState

    private val _updateState = MutableStateFlow<Resource<Unit>?>(null)
    val updateState: StateFlow<Resource<Unit>?> = _updateState

    fun loadProfile() {
        val userId = sessionManager.getUserId()
        Log.d("ProfileViewModel", "userId dari session: $userId")
        if (userId == null) {
            _profileState.value = Resource.Error("Sesi tidak valid, silakan login ulang")
            return
        }
        viewModelScope.launch {
            repository.getUserById(userId).collect { result ->
                _profileState.value = result
            }
        }
    }

    fun updateProfile(nama: String, foto: String?) {
        val userId = sessionManager.getUserId() ?: return
        val email = sessionManager.getEmail() ?: return
        val updatedUser = User(
            id = userId,
            nama = nama,
            email = email,
            foto = foto
        )
        viewModelScope.launch {
            repository.updateUser(userId, updatedUser).collect { result ->
                _updateState.value = result
                if (result is Resource.Success) {
                    // Reset state dulu agar UI tahu data sudah berubah
                    _profileState.value = null
                    // Fetch ulang dari Supabase
                    loadProfile()
                }
            }
        }
    }

    fun getUserId(): String? = sessionManager.getUserId()

    fun clearProfile() {
        _profileState.value = null
        _updateState.value = null
    }

    fun resetUpdateState() {
        _updateState.value = null
    }
}