package com.example.quizmaster.model

/** Domain student profile; API-specific serialization stays in data.remote. */
data class Student(
    val UserId: Int,
    val FullName: String,
    val Email: String,
    val IsActive: Boolean,
    val CreatedAt: String? = null,
    val Age: Int,
    val AcademicYear: String,
    val College: String,
    val Department: String,
    val Specialization: String,
    val PhoneNumber: String
)
