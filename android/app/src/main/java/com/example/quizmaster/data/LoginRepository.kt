
package com.example.quizmaster.data

import kotlinx.coroutines.CancellationException

import com.example.quizmaster.data.local.TokenManager
import com.example.quizmaster.data.remote.ApiService
import com.example.quizmaster.data.remote.LoginRequest
import com.example.quizmaster.data.remote.LoginUser

/**
 * Handles login API access and persistence of the authenticated session.
 */
class LoginRepository(
    private val apiService: ApiService,
    private val tokenManager: TokenManager
) {
    suspend fun login(
        email: String,
        password: String
    ): Result<LoginUser> {
        return try {
            val response = apiService.login(
                LoginRequest(email, password)
            )

            if (!response.isSuccessful) {
                return Result.failure(
                    IllegalStateException("Invalid email or password")
                )
            }

            val result = response.body()
                ?: return Result.failure(
                    IllegalStateException("Empty login response")
                )

            if (
                result.token.isBlank() ||
                result.refreshToken.isBlank()
            ) {
                return Result.failure(
                    IllegalStateException("Invalid authentication response")
                )
            }

            tokenManager.saveTokens(
                accessToken = result.token,
                refreshToken = result.refreshToken
            )

            tokenManager.saveUserData(
                role = result.user.role.trim().lowercase(),
                name = result.user.fullName,
                email = result.user.email
            )

            Result.success(result.user)

        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: Exception) {
            Result.failure(exception)
        }
    }
}
