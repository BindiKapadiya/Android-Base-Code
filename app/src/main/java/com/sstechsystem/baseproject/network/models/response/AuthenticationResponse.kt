package com.sstechsystem.baseproject.network.models.response

import com.google.gson.annotations.SerializedName
import com.sstechsystem.baseproject.util.defaultValue

class AuthenticationResponse {
    @SerializedName("status_code")
    var statusCode: Int = 0
        get() = field.defaultValue(0)

    @SerializedName("data")
    val data: AuthenticationData? = null

    @SerializedName("token")
    var token: String = ""
        get() = field.defaultValue("")

    data class AuthenticationData(
        @field:SerializedName("google_id") val googleId: Any? = null,

        @field:SerializedName("gender") var gender: String? = null,

        @field:SerializedName("date_of_birth") var dateOfBirth: String? = null,

        @field:SerializedName("timezone") val timezone: Any? = null,

        @field:SerializedName("about_practice") val aboutPractice: String? = null,

        @field:SerializedName("created_at") val createdAt: String? = null,

        @field:SerializedName("is_completed") val isCompleted: Int? = null,

        @field:SerializedName("role_in_practice") val roleInPractice: String? = null,

        @field:SerializedName("zip_code") val zipCode: Int? = null,

        @field:SerializedName("gps_location") val gpsLocation: Any? = null,

        @field:SerializedName("award") val award: String? = null,

        @field:SerializedName("updated_at") val updatedAt: String? = null,

        @field:SerializedName("barcode") val barcode: String? = null,

        @field:SerializedName("role_id") val roleId: Int? = null,

        @field:SerializedName("id") val id: Int? = null,

        @field:SerializedName("first_name") var firstName: String? = null,

        @field:SerializedName("email") val email: String? = null,

        @field:SerializedName("lastlogin") val lastlogin: String? = null,

        @field:SerializedName("profile_pic") var profilePic: Any? = null,

        @field:SerializedName("last_name") var lastName: String? = null,

        @field:SerializedName("email_verified_at") val emailVerifiedAt: Any? = null,

        @field:SerializedName("apple_id") val appleId: Any? = null,

        @field:SerializedName("deleted_at") val deletedAt: Any? = null,

        @field:SerializedName("facebook_id") val facebookId: Any? = null,

        @field:SerializedName("role_name") val roleName: String? = null,

        @field:SerializedName("video_link") val video_link: String? = null,

        @field:SerializedName("push_notifictaion") val pushNotifictaion: String? = null,

        @field:SerializedName("is_approved") val isApproved: Int? = null,

        @field:SerializedName("phone_number") val phoneNumber: String? = null,

        @field:SerializedName("is_notification") val is_notification: String? = null,

        @field:SerializedName("experience") val experience: String? = null,

        @field:SerializedName("country") val country: String? = null,

        @field:SerializedName("state") val state: String? = null,

        @field:SerializedName("city") val city: String? = null,

        @field:SerializedName("job_profile") val jobProfile: String? = null,

        @field:SerializedName("status") val status: Int? = null
    )
}
