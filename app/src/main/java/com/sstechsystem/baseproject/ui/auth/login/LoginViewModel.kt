package com.sstechsystem.baseproject.ui.auth.login

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sstechsystem.baseproject.network.NetworkAPI
import com.sstechsystem.baseproject.network.RequestError
import com.sstechsystem.baseproject.network.ResponseState
import com.sstechsystem.baseproject.network.models.entities.LoginBody
import com.sstechsystem.baseproject.network.models.response.AuthenticationResponse
import com.sstechsystem.baseproject.util.Constants
import com.sstechsystem.baseproject.util.SessionManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.consumeAsFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val networkApi: NetworkAPI, private val sessionManager: SessionManager
) : ViewModel() {
    val loginIntent = Channel<LoginIntent>(Channel.UNLIMITED)

    private val state = MutableStateFlow<LoginState>(LoginState.Idle)
    val stateFlow: StateFlow<LoginState> get() = state

    sealed class LoginIntent {
        object Idle : LoginIntent()
        data class LoginRequest(
            val email: String,
            val password: String,
            val mobileNumber: String,
            val loginType: String,
            val loginWith: String,
            val deviceType: String,
            val appType: String,
            val otp: String
        ) : LoginIntent()

    }

    sealed class LoginState {
        object Idle : LoginState()
        object Loading : LoginState()
        data class Error(val requestError: RequestError) : LoginState()
        data class Success(val response: AuthenticationResponse) : LoginState()
        data class FailedMessage(val message: String) : LoginState()
    }

    init {
        handleIntent()
    }

    private fun handleIntent() {
        viewModelScope.launch {
            loginIntent.consumeAsFlow().collect { event ->
                when (event) {
                    is LoginIntent.Idle -> {
                        state.value = LoginState.Idle
                    }

                    is LoginIntent.LoginRequest -> {
                        userLogin(
                            email = event.email,
                            password = event.password,
                            mobileNumber = event.mobileNumber,
                            loginType = event.loginType,
                            loginWith = event.loginWith,
                            deviceType = event.deviceType,
                            appType = event.appType,
                            otp = event.otp
                        )
                    }
                }
            }
        }
    }

    private fun userLogin(
        email: String,
        password: String,
        mobileNumber: String,
        loginType: String,
        loginWith: String,
        deviceType: String,
        appType: String,
        otp: String) {
        viewModelScope.launch(Dispatchers.IO) {
            state.value = LoginState.Loading
            networkApi.login(
                auth = Constants.STATIC_AUTH,
                loginBody = LoginBody(
                    email = email,
                    password = password,
                    mobileNumber = mobileNumber,
                    loginType = loginType,
                    loginWith = loginWith,
                    deviceType = deviceType,
                    appType = appType,
                    otp = otp
                )
            ).let { responseState ->
                when (responseState) {
                    is ResponseState.Success -> {
                        state.value = LoginState.Success(responseState.response)
                    }

                    is ResponseState.Error -> {
                        if (responseState.error is RequestError.ResponseError) {
                            if (responseState.error.errorMessage.isNotEmpty()) {
                                state.value =
                                    LoginState.FailedMessage(responseState.error.errorMessage)
                            } else {
                                state.value = LoginState.Error(requestError = responseState.error)
                            }
                        } else {
                            state.value = LoginState.Error(requestError = responseState.error)
                        }
                    }
                }
            }
        }
    }

}