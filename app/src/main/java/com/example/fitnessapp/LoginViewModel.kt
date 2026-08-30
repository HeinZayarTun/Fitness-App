package com.example.fitnessapp

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

class LoginViewModel : ViewModel() {
    private val _loginResult = MutableLiveData<LoginResult>()
    val loginResult: LiveData<LoginResult> = _loginResult

    sealed class LoginResult {
        data class Success(val user: User, val verificationCode: String) : LoginResult()
        data class Error(val message: String) : LoginResult()
    }

    fun login(loginRequest: LoginRequest) {
        viewModelScope.launch {
            try {
                val response = MyRetrofitInstance.api.login(loginRequest)
                if (response.isSuccessful && response.body()?.status == "success") {
                    val body = response.body()!!
                    _loginResult.postValue(
                        LoginResult.Success(
                            user = body.user!!,
                            verificationCode = body.verification_code!!
                        )
                    )
                } else {
                    _loginResult.postValue(
                        LoginResult.Error(response.body()?.message ?: "Login failed")
                    )
                }
            } catch (e: Exception) {
                _loginResult.postValue(
                    LoginResult.Error("Network error: ${e.message}")
                )
            }
        }
    }
}
