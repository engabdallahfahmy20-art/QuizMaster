package com.example.quizmaster.viewmodel

import com.example.quizmaster.data.remote.LoginUser

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val loginError: String = "",
    val loggedInUser: LoginUser? = null
)
