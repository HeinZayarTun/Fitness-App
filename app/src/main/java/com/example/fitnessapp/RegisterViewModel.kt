package com.example.fitnessapp
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

class RegisterViewModel : ViewModel() {
    private val _registerResult = MutableLiveData<RegisterResult>()
    val registerResult: LiveData<RegisterResult> = _registerResult

    sealed class RegisterResult {
        object Success : RegisterResult()
        data class Error(val message: String) : RegisterResult()
    }

    fun register(registerRequest: SignUpRequest) {
        viewModelScope.launch {
            try {
                val response = MyRetrofitInstance.api.register(registerRequest)
                if (response.isSuccessful && response.body()?.status == "success") {
                    _registerResult.postValue(RegisterResult.Success)
                } else {
                    _registerResult.postValue(
                        RegisterResult.Error(
                            response.body()?.message ?: "Registration failed"
                        )
                    )
                }
            } catch (e: Exception) {
                _registerResult.postValue(RegisterResult.Error("Network error: ${e.message}"))
            }
        }
    }
}