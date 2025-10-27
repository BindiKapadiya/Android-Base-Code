package com.sstechsystem.baseproject.util

import androidx.activity.result.ActivityResult
import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import javax.inject.Inject

@HiltViewModel
class PermissionViewModel @Inject constructor() : ViewModel() {

    var onAllowPermission: (isAllow:Boolean) -> Unit = {}

    var permissionState = MutableStateFlow<PermissionState>(PermissionState.Idle)

    sealed class PermissionState {
        object Idle : PermissionState()
        data class OnActivityResult(val activityResult: ActivityResult) : PermissionState()
    }

    fun allowPermission(isAllow: Boolean) {
        onAllowPermission(isAllow)
    }

    fun onActivityResult(activityResult: ActivityResult) {
        permissionState.value = PermissionState.OnActivityResult(activityResult)
    }
}

//Use onActivity result Like :
/*
lifecycleScope.launch {
    permissionVM.permissionState.collect { state ->
        if(state is PermissionViewModel.PermissionState.OnActivityResult){
            val data = state.activityResult

        }
    }
}*/
