package com.example.quizmaster.viewmodel

import com.example.quizmaster.data.SessionRepository

data class SessionUiState(
    val isCheckingSession: Boolean = true,
    val isInitialNavigationReady: Boolean = false,
    val session: SessionRepository.Session? = null,
    val logoutCompleted: Boolean = false,
    val errorMessage: String? = null
)
