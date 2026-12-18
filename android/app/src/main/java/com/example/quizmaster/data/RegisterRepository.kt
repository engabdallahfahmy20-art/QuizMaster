package com.example.quizmaster.data

import kotlinx.coroutines.CancellationException

import com.example.quizmaster.data.remote.ApiService
import com.example.quizmaster.data.remote.RegisterRequest

/** Owns registration API access. */
class RegisterRepository(private val apiService: ApiService) {
    suspend fun register(request: RegisterRequest): Result<String> = try {
        val response = apiService.register(request)
        if (response.isSuccessful) {
            Result.success(response.body()?.message ?: "Account created successfully")
        } else {
            Result.failure(IllegalStateException("Registration failed: ${response.code()}"))
        }
    } catch (exception: CancellationException) {
        throw exception
    } catch (exception: Exception) {
        Result.failure(exception)
    }
}
