package com.sstechsystem.baseproject.ui.auth.login

import android.Manifest
import android.os.Build
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.sstechsystem.baseproject.MainNavDirections
import com.sstechsystem.baseproject.R
import com.sstechsystem.baseproject.base.BaseFragment
import com.sstechsystem.baseproject.databinding.FragmentLoginBinding
import com.sstechsystem.baseproject.util.Constants
import com.sstechsystem.baseproject.util.apiError
import com.sstechsystem.baseproject.util.areNotificationsEnabled
import com.sstechsystem.baseproject.util.isEmpty
import com.sstechsystem.baseproject.util.openNotificationSettings
import com.sstechsystem.baseproject.util.showError
import com.sstechsystem.baseproject.util.value
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class LoginFragment : BaseFragment<FragmentLoginBinding>(FragmentLoginBinding::inflate) {
    private val viewModel: LoginViewModel by viewModels()

    override fun setup() {
        setClickEvent()
        observer()
    }

    private fun setClickEvent() {
        permissionVM.onAllowPermission = { isAllow ->
            if (isAllow) {
                if (isPhoneNumber(binding.edtEmailPhone.value())) {
                    lifecycleScope.launch {
                        val email = binding.edtEmailPhone.value()
                        val password = "Test@123"
                        viewModel.loginIntent.send(
                            LoginViewModel.LoginIntent.LoginRequest(
                                email = email,
                                mobileNumber = Constants.BLANK_VALUE,
                                password = password,
                                loginWith = Constants.LOGIN_TYPE_EMAIL,
                                loginType = Constants.LOGIN_TYPE_EMAIL,
                                otp = Constants.BLANK_VALUE,
                                deviceType = Constants.DEVICE_TYPE,
                                appType = Constants.APP_TYPE
                            )
                        )
                    }
                } else {
                    lifecycleScope.launch {
                        val email = binding.edtEmailPhone.value()
                        val password = "Test@123"
                        viewModel.loginIntent.send(
                            LoginViewModel.LoginIntent.LoginRequest(
                                email = email,
                                mobileNumber = Constants.BLANK_VALUE,
                                password = password,
                                loginWith = Constants.LOGIN_TYPE_EMAIL,
                                loginType = Constants.LOGIN_TYPE_EMAIL,
                                otp = Constants.BLANK_VALUE,
                                deviceType = Constants.BLANK_VALUE,
                                appType = Constants.APP_TYPE
                            )
                        )
                    }
                }
            }
        }

        binding.textNext.setOnClickListener {
            hideKeyboard(binding.root)
            if (validation()) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    commonRuntimePermissions(
                        arrayOf(
                            Manifest.permission.POST_NOTIFICATIONS,
                        ), false
                    )
                } else {
                    if (!areNotificationsEnabled(requireContext().applicationContext)) {
                        openNotificationSettings(requireContext())
                    } else {
                        val email = binding.edtEmailPhone.value()
                        val password = "Test@123"
                        lifecycleScope.launch {
                            viewModel.loginIntent.send(
                                LoginViewModel.LoginIntent.LoginRequest(
                                    email = email,
                                    mobileNumber = Constants.BLANK_VALUE,
                                    password = password,
                                    loginWith = Constants.LOGIN_TYPE_EMAIL,
                                    loginType = Constants.LOGIN_TYPE_EMAIL,
                                    otp = Constants.BLANK_VALUE,
                                    deviceType = Constants.BLANK_VALUE,
                                    appType = Constants.APP_TYPE
                                )
                            )
                        }
                    }
                }
            }
        }
    }

    private fun validation(): Boolean {
        if (binding.edtEmailPhone.isEmpty()) {
            requireActivity().showError(getString(R.string.enter_your_email_or_phone))
            binding.edtEmailPhone.requestFocus()
            return false
        } else if (isPhone(binding.edtEmailPhone.value())) {
            if (binding.edtEmailPhone.value().length != 10) {
                requireActivity().showError(getString(R.string.error_valid_phone))
                binding.edtEmailPhone.requestFocus()
                return false
            }
        } else if (!isPhone(binding.edtEmailPhone.value())) {
            if (!isValidEmail(binding.edtEmailPhone.value())) {
                requireActivity().showError(getString(R.string.error_valid_email))
                binding.edtEmailPhone.requestFocus()
                return false
            }
        }
        return true
    }

    private fun observer() {
        lifecycleScope.launch {
            viewModel.stateFlow.collect { state ->
                when (state) {
                    LoginViewModel.LoginState.Idle -> {}

                    LoginViewModel.LoginState.Loading -> {
                        /* showLoader()*/ /*Show loader in fragment*/
                    }

                    is LoginViewModel.LoginState.Success -> {
                        sessionManager.setIsLogin(true)
                        /*Hide your loader and navigate to next responsible screen*/
                        findNavController().navigate(MainNavDirections.navigateToMainDashboard())
                    }

                    is LoginViewModel.LoginState.Error -> {
                        /*Hide your loader and show error message*/
                        requireActivity().apiError(state.requestError)
                    }

                    is LoginViewModel.LoginState.FailedMessage -> {
                        /*Hide your loader and show error message*/
                        requireActivity().showError(state.message)
                    }
                }
            }
        }
    }
}