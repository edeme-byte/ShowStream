package es.lasalle.endterm.data.auth

import es.lasalle.endterm.BuildConfig
import org.json.JSONObject

class AuthRepository(
    private val api: AuthApi = AuthApiProvider.service
) {
    suspend fun login(email: String, password: String): LoginResponse {
        check(BuildConfig.AUTH_API_KEY.isNotBlank()) {
            "Configura AUTH_API_KEY en local.properties."
        }

        val response = api.login(
            apiKey = BuildConfig.AUTH_API_KEY,
            request = LoginRequest(
                email = email.trim(),
                password = password
            )
        )

        val body = response.body()
        if (response.isSuccessful && body != null && body.ok) {
            return body
        }

        val errorJson = response.errorBody()?.string()
        val message = try {
            errorJson?.let { JSONObject(it).optString("error") }
                ?.takeIf { it.isNotBlank() }
        } catch (_: Exception) {
            null
        } ?: body?.error
        ?: body?.message
        ?: "No se pudo iniciar sesión. Revisa tus credenciales."

        throw IllegalStateException(message)
    }
}