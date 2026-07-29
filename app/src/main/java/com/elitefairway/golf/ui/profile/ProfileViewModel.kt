package com.elitefairway.golf.ui.profile

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.elitefairway.golf.data.local.entity.User
import com.elitefairway.golf.data.repository.AuthRepository
import com.elitefairway.golf.util.Resource
import kotlinx.coroutines.launch

class ProfileViewModel(private val authRepository: AuthRepository) : ViewModel() {

    private val _user = MutableLiveData<User?>()
    val user: LiveData<User?> = _user

    private val _updateResult = MutableLiveData<Resource<User>?>()
    val updateResult: LiveData<Resource<User>?> = _updateResult

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            _user.value = authRepository.currentUser()
        }
    }

    fun updateProfile(fullName: String, email: String) {
        val current = _user.value ?: return
        _updateResult.value = Resource.Loading
        viewModelScope.launch {
            val result = authRepository.updateUser(current.copy(fullName = fullName, email = email))
            _updateResult.value = result
            if (result is Resource.Success) {
                _user.value = result.data
            }
        }
    }

    fun consumeUpdateResult() {
        _updateResult.value = null
    }

    fun logout() = authRepository.logout()
}
