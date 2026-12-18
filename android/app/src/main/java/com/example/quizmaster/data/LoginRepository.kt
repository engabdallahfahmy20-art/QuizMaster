package com.example.quizmaster.data

import kotlinx.coroutines.CancellationException

import com.example.quizmaster.data.local.TokenManager
import com.example.quizmaster.data.remote.ApiService
import com.example.quizmaster.data.remote.LoginRequest
import com.example.quizmaster.data.remote.LoginUser

/** Handles login API access and persistence of the authenticated session. */
class LoginRepository(
    private val apiService: ApiService,
    private val tokenManager: TokenManager
) {
    suspend fun login(email: String, password: String): Result<LoginUser> {
        return try {
            val response = apiService.login(LoginRequest(email, password))
            if (!response.isSuccessful) {
                Result.failure(IllegalStateException("Invalid email or password"))
            } else {
                val result = response.body()
                    ?: return Result.failure(IllegalStateException("Empty login response"))

                tokenManager.saveToken(result.token)
                tokenManager.saveUserData(
                    role = result.user.role.trim().lowercase(),
                    name = result.user.fullName,
                    email = result.user.email
                )
                Result.success(result.user)
            }
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: Exception) {
            Result.failure(exception)
        }
    }
}
