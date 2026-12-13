package es.lasalle.endterm.data.auth

import es.lasalle.endterm.BuildConfig
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST

data class LoginRequest(
    val email: String,
    val password: String
)

data class LoginResponse(
    val ok: Boolean = false,
    val message: String? = null,
    val token: String? = null,
    val error: String? = null
)

interface AuthApi {
    @POST("login")
    suspend fun login(
        @Header("X-Api-Key") apiKey: String,
        @Body request: LoginRequest
    ): Response<LoginResponse>
}

object AuthApiProvider {
    val service: AuthApi by lazy {
        Retrofit.Builder()
            .baseUrl("https://authfunction-vqjksimkta-ew.a.run.app/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(AuthApi::class.java)
    }
}