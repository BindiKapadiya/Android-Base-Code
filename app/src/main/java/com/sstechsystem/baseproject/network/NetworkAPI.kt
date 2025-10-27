package com.sstechsystem.baseproject.network

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import com.sstechsystem.baseproject.network.models.response.AuthenticationResponse
import com.google.gson.*
import com.google.gson.stream.MalformedJsonException
import com.sstechsystem.baseproject.BuildConfig
import com.sstechsystem.baseproject.network.models.entities.LoginBody
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.HttpException
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.net.ConnectException
import java.net.HttpURLConnection
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import javax.inject.Inject

class NetworkAPI @Inject constructor(private val baseUrl: String, private val context: Context) {

    private val retrofit = Retrofit.Builder().apply {
        baseUrl(baseUrl)
        addConverterFactory(GsonConverterFactory.create())
        client(OkHttpClient.Builder().apply {
            if (BuildConfig.DEBUG) {
                addInterceptor(HttpLoggingInterceptor().setLevel(HttpLoggingInterceptor.Level.BODY))
            }
        }.build())
    }.build()

    private val service: NetworkApiService = retrofit.create(NetworkApiService::class.java)

    private fun isInternetConnected(): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        cm.activeNetwork?.let { network ->
            cm.getNetworkCapabilities(network)?.let { cap ->
                if (cap.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)) {
                    return true
                }
            }
        }
        return false
    }

    private fun handleFallback(e: Exception?, code: Int, errorResponse: String): RequestError {
        val statusCode: Int = if (e is HttpException) {
            e.code()
        } else {
            code
        }

        val errorMessage: String = try {
            Gson().fromJson(errorResponse, JsonObject::class.java).get("message").asString ?: ""
        } catch (e: Exception) {
            ""
        }

        return when {
            e is ConnectException || e is UnknownHostException -> {
                //unable to connect to the host - Failed to Connect or No Internet Connection
                if (isInternetConnected()) {
                    //host unreachable
                    RequestError.HostUnreachable
                } else {
                    //no internet connection
                    RequestError.NoInternetConnection
                }
            }

            e is SocketTimeoutException -> {
                //connection timed out - Unable to connect with the server
                RequestError.ConnectionTimeout
            }

            statusCode == HttpURLConnection.HTTP_UNAUTHORIZED -> {
                //401 UNAUTHORIZED - Unauthorized Access
                RequestError.UnauthorizedAccess
            }

            statusCode in 500..599 -> {
                //500 to 599 server errors
                RequestError.ServerError(statusCode)
            }

            statusCode != 0 -> {
                RequestError.ResponseError(statusCode, errorMessage.trim())
            }

            e is MalformedJsonException || e is JsonIOException || e is JsonSyntaxException || e is JsonParseException -> {
                RequestError.ServerError(statusCode)
            }

            else -> {
                //status code may be 0 or some other error from app side
                RequestError.UnknownError
            }
        }
    }

    //--------------------------------API IMPLEMENTATIONS--------------------------------

    suspend fun login(auth: String, loginBody: LoginBody): ResponseState<AuthenticationResponse> {
        return try {
            service.login(
                auth = auth,
                loginBody = loginBody
            ).let { remoteResponse ->
                val statusCode = remoteResponse.code()
                val responseBody = remoteResponse.body()
                val errorBody = remoteResponse.errorBody()
                if (statusCode in 200..299 && responseBody != null) {
                    if (statusCode == 200) {
                        ResponseState.Success(responseBody)
                    } else {
                        val stringResponse = Gson().toJson(responseBody) ?: ""
                        ResponseState.Error(
                            handleFallback(
                                null, responseBody.statusCode, stringResponse
                            )
                        )
                    }
                } else {
                    val errorResponse = kotlin.runCatching {
                        errorBody?.string()
                    }.getOrNull() ?: ""
                    ResponseState.Error(handleFallback(null, statusCode, errorResponse))
                }
            }
        } catch (e: Exception) {
            if (BuildConfig.DEBUG) {
                e.printStackTrace()
            }
            ResponseState.Error(handleFallback(e, 0, ""))
        }
    }
}