package com.example.quizmaster.model

/** Domain representation of an authenticated administrator account. */
data class Admin(
    val userId: Int,
    val fullName: String,
    val email: String
)
