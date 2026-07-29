package com.elitefairway.golf.ui.auth

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.elitefairway.golf.data.local.entity.User
import com.elitefairway.golf.data.repository.AuthRepository
import com.elitefairway.golf.util.Resource
import kotlinx.coroutines.launch

class AuthViewModel(private val authRepository: AuthRepository) : ViewModel() {

    private val _authResult = MutableLiveData<Resource<User>>()
    val authResult: LiveData<Resource<User>> = _authResult

    fun login(email: String, password: String) {
        _authResult.value = Resource.Loading
        viewModelScope.launch {
            _authResult.value = authRepository.login(email, password)
        }
    }

    fun register(fullName: String, email: String, password: String) {
        _authResult.value = Resource.Loading
        viewModelScope.launch {
            _authResult.value = authRepository.register(fullName, email, password)
        }
    }
}
