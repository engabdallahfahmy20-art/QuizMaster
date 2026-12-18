package com.example.quizmaster.data.remote

import com.example.quizmaster.model.Admin
import com.example.quizmaster.model.Instructor
import com.example.quizmaster.model.Question
import com.example.quizmaster.model.Quiz
import com.example.quizmaster.model.Student

/** Maps transport DTOs to domain models at the data boundary. */
fun AdminInstructorDto.toDomain() = Instructor(
    UserId, FullName, Email, IsActive, CreatedAt, College, Department,
    Specialization, AcademicDegree, PhoneNumber, IsApproved, ApprovedAt, ApprovedBy
)

fun AdminStudentDto.toDomain() = Student(
    UserId, FullName, Email, IsActive, CreatedAt, Age, AcademicYear,
    College, Department, Specialization, PhoneNumber
)

fun QuizDto.toDomain() = Quiz(
    QuizId, Title, Description, DurationMinutes, AllowMultipleAttempts, IsPublished
)

fun InstructorQuestionRowDto.toDomain() = Question(
    QuestionId, QuestionText, QuestionType, Points, QuestionOrder,
    OptionId, OptionText, IsCorrect
)

fun QuestionRowDto.toDomain() = Question(
    QuestionId, QuestionText, QuestionType, Points, QuestionOrder,
    OptionId, OptionText
)

fun LoginUser.toAdminDomain() = Admin(userId = userId, fullName = fullName, email = email)
