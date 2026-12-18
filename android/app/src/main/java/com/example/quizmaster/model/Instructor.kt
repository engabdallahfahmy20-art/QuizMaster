package com.example.quizmaster.model

/** Domain instructor profile; API-specific serialization stays in data.remote. */
data class Instructor(
    val UserId: Int,
    val FullName: String,
    val Email: String,
    val IsActive: Boolean,
    val CreatedAt: String? = null,
    val College: String? = null,
    val Department: String? = null,
    val Specialization: String? = null,
    val AcademicDegree: String? = null,
    val PhoneNumber: String? = null,
    val IsApproved: Boolean,
    val ApprovedAt: String? = null,
    val ApprovedBy: Int? = null
)
