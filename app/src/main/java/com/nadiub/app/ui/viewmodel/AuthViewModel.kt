package com.nadiub.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nadiub.app.data.local.SessionManager
import com.nadiub.app.data.model.User
import com.nadiub.app.data.repository.AuthRepository
import com.nadiub.app.data.repository.Resource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class AuthViewModel(
    private val repository: AuthRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _loginState = MutableStateFlow<Resource<Unit>?>(null)
    val loginState: StateFlow<Resource<Unit>?> = _loginState

    private val _registerState = MutableStateFlow<Resource<Unit>?>(null)
    val registerState: StateFlow<Resource<Unit>?> = _registerState

    fun isLoggedIn(): Boolean = sessionManager.isLoggedIn()

    fun login(email: String, password: String, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            repository.login(email, password).collect { result ->
                when (result) {
                    is Resource.Loading -> _loginState.value = Resource.Loading()
                    is Resource.Success -> {
                        val authResponse = result.data
                        sessionManager.saveSession(
                            token = authResponse.accessToken,
                            userId = authResponse.user.id,
                            email = authResponse.user.email
                        )
                        // Panggil callback agar ProfileViewModel bisa reload
                        onSuccess()
                        _loginState.value = Resource.Success(Unit)
                    }
                    is Resource.Error -> {
                        _loginState.value = Resource.Error(result.message)
                    }
                }
            }
        }
    }

    fun register(email: String, password: String, nama: String, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            repository.register(email, password).collect { result ->
                when (result) {
                    is Resource.Loading -> _registerState.value = Resource.Loading()
                    is Resource.Success -> {
                        val authResponse = result.data
                        sessionManager.saveSession(
                            token = authResponse.accessToken,
                            userId = authResponse.user.id,
                            email = authResponse.user.email
                        )
                        repository.insertUser(
                            User(
                                id = authResponse.user.id,
                                nama = nama,
                                email = authResponse.user.email,
                                foto = null
                            )
                        ).collect {}
                        // Panggil callback agar ProfileViewModel bisa reload
                        onSuccess()
                        _registerState.value = Resource.Success(Unit)
                    }
                    is Resource.Error -> {
                        _registerState.value = Resource.Error(result.message)
                    }
                }
            }
        }
    }

    fun logout() {
        sessionManager.clearSession()
    }

    fun resetLoginState() {
        _loginState.value = null
    }

    fun resetRegisterState() {
        _registerState.value = null
    }
}