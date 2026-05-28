package com.nadiub.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.nadiub.app.data.local.SessionManager
import com.nadiub.app.data.repository.AuthRepository
import com.nadiub.app.data.repository.ProductRepository
import com.nadiub.app.data.repository.ProfileRepository
import com.nadiub.app.data.repository.ReviewRepository
import com.nadiub.app.data.repository.ServiceRepository
import com.nadiub.app.data.repository.UmkmRepository

class ViewModelFactory(
    private val sessionManager: SessionManager
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(AuthViewModel::class.java) -> {
                AuthViewModel(
                    repository = AuthRepository(),
                    sessionManager = sessionManager
                ) as T
            }
            modelClass.isAssignableFrom(UmkmViewModel::class.java) -> {
                UmkmViewModel(
                    repository = UmkmRepository()
                ) as T
            }
            modelClass.isAssignableFrom(ProductViewModel::class.java) -> {
                ProductViewModel(
                    repository = ProductRepository()
                ) as T
            }
            modelClass.isAssignableFrom(ServiceViewModel::class.java) -> {
                ServiceViewModel(
                    repository = ServiceRepository()
                ) as T
            }
            modelClass.isAssignableFrom(ReviewViewModel::class.java) -> {
                ReviewViewModel(
                    repository = ReviewRepository()
                ) as T
            }
            modelClass.isAssignableFrom(ProfileViewModel::class.java) -> {
                ProfileViewModel(
                    repository = ProfileRepository(),
                    sessionManager = sessionManager
                ) as T
            }
            else -> throw IllegalArgumentException("ViewModel tidak dikenal: ${modelClass.name}")
        }
    }
}