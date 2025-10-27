package com.sstechsystem.baseproject.network

import com.sstechsystem.baseproject.network.models.entities.LoginBody
import com.sstechsystem.baseproject.network.models.response.AuthenticationResponse
import retrofit2.Response
import retrofit2.http.*

interface NetworkApiService {

    @Headers("Accept: */*")
    @POST("login")
    suspend fun login(
        @Header("Authorization") auth: String,
        @Body loginBody: LoginBody
    ): Response<AuthenticationResponse>


}