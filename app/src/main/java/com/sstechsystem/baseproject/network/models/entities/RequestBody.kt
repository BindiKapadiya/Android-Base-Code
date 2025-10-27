package com.sstechsystem.baseproject.network.models.entities

import com.google.gson.annotations.SerializedName

data class LoginBody(
    @SerializedName("email") val email: String,
    @SerializedName("password") val password: String,
    @SerializedName("mobile_number") val mobileNumber: String,
    @SerializedName("app_type") val appType: String,
    @SerializedName("login_type") val loginType: String,
    @SerializedName("login_with") val loginWith: String,
    @SerializedName("otp") val otp: String,
    @SerializedName("device_type") val deviceType: String,
)

