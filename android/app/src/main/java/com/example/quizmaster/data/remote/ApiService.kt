
package com.example.quizmaster.data.remote

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.DELETE
import retrofit2.http.PATCH
import retrofit2.http.PUT


data class RegisterRequest(
    val fullName: String,
    val email: String,
    val password: String,
    val age: Int,
    val academicYear: String,
    val college: String,
    val department: String,
    val specialization: String,
    val phoneNumber: String
)

data class RegisterResponse(
    val message: String,
    val user: RegisterUserDto
)

data class RegisterUserDto(
    val UserId: Int,
    val FullName: String,
    val Email: String,
    val Role: String
)

data class LoginRequest(
    val email: String,
    val password: String
)

data class LoginUser(
    val userId: Int,
    val fullName: String,
    val email: String,
    val role: String,
    val isApproved: Boolean = false
)

data class LoginResponse(
    val message: String,
    val token: String,
    val refreshToken: String,
    val user: LoginUser
)

data class RefreshRequest(
    val refreshToken: String
)

data class RefreshResponse(
    val message: String,
    val token: String,
    val refreshToken: String
)

data class LogoutRequest(
    val refreshToken: String
)

data class CoursesResponse(
    val courses: List<CourseDto>
)

data class InstructorCourseDto(
    val CourseId: Int,
    val CourseName: String,
    val JoinCode: String,
    val CreatedAt: String? = null,
    val IsActive: Boolean
)

data class InstructorCoursesResponse(
    val courses: List<InstructorCourseDto>
)

data class CourseDto(
    val CourseId: Int,
    val CourseName: String,
    val InstructorName: String? = null,
    val CreatedAt: String? = null
)

data class JoinCourseRequest(
    val joinCode: String
)

data class CreateCourseRequest(
    val courseName: String,
    val joinCode: String
)

data class CreateQuizRequest(
    val courseId: Int,
    val title: String,
    val description: String,
    val durationMinutes: Int,
    val allowMultipleAttempts: Boolean
)

data class CreateQuizResponse(
    val message: String,
    val quizId: Int
)

data class ApiMessageResponse(
    val message: String
)

data class CourseDetailsResponse(
    val course: CourseDetailsDto
)

data class CourseDetailsDto(
    val CourseId: Int,
    val CourseName: String,
    val CreatedAt: String?,
    val InstructorName: String
)

// Quizzes models
data class QuizzesResponse(
    val quizzes: List<QuizDto>
)

data class QuizDto(
    val QuizId: Int,
    val Title: String,
    val Description: String?,
    val DurationMinutes: Int,
    val AllowMultipleAttempts: Boolean,
    val IsPublished: Boolean
)

// Questions models
data class QuestionsResponse(
    val questions: List<QuestionRowDto>
)

data class QuestionRowDto(
    val QuestionId: Int,
    val QuestionText: String,
    val QuestionType: String,
    val Points: Double,
    val QuestionOrder: Int,
    val OptionId: Int?,
    val OptionText: String?
)

data class InstructorQuestionsResponse(
    val questions: List<InstructorQuestionRowDto>
)

data class InstructorQuestionRowDto(
    val QuestionId: Int,
    val QuestionText: String,
    val QuestionType: String,
    val Points: Double,
    val QuestionOrder: Int,
    val OptionId: Int?,
    val OptionText: String?,
    val IsCorrect: Boolean?
)

data class CreateOptionRequest(
    val optionText: String,
    val isCorrect: Boolean
)

data class CreateQuestionRequest(
    val quizId: Int,
    val questionText: String,
    val questionType: String,
    val points: Double,
    val options: List<CreateOptionRequest>
)

data class CreateQuestionResponse(
    val message: String,
    val questionId: Int
)

// Attempt models
data class StartAttemptResponse(
    val message: String,
    val attemptId: Int,
    val startedAt: String? = null,
    val deadline: String? = null
)

data class SaveAnswerResponse(
    val message: String,
    val attemptId: Int,
    val questionId: Int,
    val saved: Boolean
)

data class SavedAttemptAnswerDto(
    val QuestionId: Int,
    val SelectedOptionId: Int?,
    val TextAnswer: String?,
    val AnsweredAt: String?
)

data class ActiveAttemptResponse(
    val message: String,
    val status: String,
    val attemptId: Int,
    val quizId: Int,
    val startedAt: String,
    val deadline: String,
    val answers: List<SavedAttemptAnswerDto>
)
data class StartAttemptRequest(
    val quizId: Int
)

data class SubmitAnswerDto(
    val questionId: Int,
    val selectedOptionId: Int? = null,
    val textAnswer: String? = null
)

data class SubmitAttemptRequest(
    val answers: List<SubmitAnswerDto>
)

data class SubmitAttemptResponse(
    val message: String,
    val score: Double? = null,
    val totalPoints: Double? = null,
    val passed: Boolean? = null,
    val status: String,
    val attemptsRemaining: Int?
)

data class QuizzesTakenResponse(
    val quizzesTaken: Int
)

data class UpdateQuestionRequest(
    val questionText: String,
    val questionType: String,
    val points: Double,
    val options: List<CreateOptionRequest>
)

data class ReorderQuestionsRequest(
    val questionIds: List<Int>
)

data class ReorderQuestionsResponse(
    val message: String,
    val questionIds: List<Int>
)

// Instructor course progress models
data class CourseProgressResponse(
    val course: CourseProgressCourseDto,
    val summary: CourseProgressSummaryDto,
    val students: List<CourseProgressStudentDto>
)

data class CourseProgressCourseDto(
    val CourseId: Int,
    val CourseName: String
)

data class CourseProgressSummaryDto(
    val enrolledStudents: Int,
    val startedStudents: Int,
    val submittedStudents: Int
)

data class CourseProgressStudentDto(
    val StudentId: Int,
    val StudentName: String,
    val TotalAttempts: Int,
    val SubmittedAttempts: Int,
    val HasStarted: Int,
    val HasSubmitted: Int
)

data class StudentResultsResponse(
    val results: List<StudentResultDto>
)

data class StudentResultDto(
    val AttemptId: Int,
    val QuizId: Int,
    val Title: String,
    val CourseName: String,
    val Score: Double?,
    val TotalPoints: Double,
    val GradingStatus: String? = null,
    val StartedAt: String?,
    val SubmittedAt: String?,
    val IsViolation: Boolean = false,
    val ViolationReason: String? = null
)

data class ViolationRequest(
    val reason: String
)

data class InstructorResultsResponse(
    val results: List<InstructorResultDto>
)

data class InstructorResultDto(
    val AttemptId: Int,
    val QuizId: Int,
    val Title: String,
    val CourseName: String,
    val StudentId: Int,
    val StudentName: String,
    val Score: Double?,
    val StartedAt: String?,
    val SubmittedAt: String?
)

data class PendingEssayAnswerDto(
    val AttemptId: Int,
    val QuestionId: Int,
    val QuizId: Int,
    val QuizTitle: String,
    val CourseName: String,
    val StudentId: Int,
    val StudentName: String,
    val QuestionText: String,
    val MaxPoints: Double,
    val TextAnswer: String,
    val AnsweredAt: String?
)

data class PendingEssayAnswersResponse(
    val answers: List<PendingEssayAnswerDto>
)

data class GradeEssayRequest(
    val pointsEarned: Double
)

data class GradeEssayResponse(
    val message: String,
    val score: Double,
    val gradingStatus: String,
    val pendingEssays: Int
)

data class EssaySubmissionDto(
    val AttemptId: Int,
    val QuizId: Int,
    val QuizTitle: String,
    val CourseName: String,
    val StudentId: Int,
    val StudentName: String,
    val SubmittedAt: String?,
    val PendingEssays: Int,
    val GradingStatus: String
)

data class EssaySubmissionsResponse(
    val submissions: List<EssaySubmissionDto>
)

data class EssayAnswerDetailDto(
    val AttemptId: Int,
    val QuizId: Int,
    val QuizTitle: String,
    val CourseName: String,
    val StudentId: Int,
    val StudentName: String,
    val SubmittedAt: String?,
    val QuestionId: Int,
    val QuestionText: String,
    val MaxPoints: Double,
    val TextAnswer: String,
    val AnsweredAt: String?,
    val IsGraded: Boolean,
    val PointsEarned: Double,
    val GradedAt: String?
)

data class EssayAnswersResponse(
    val answers: List<EssayAnswerDetailDto>
)

// =====================================
// Admin Models
// =====================================

data class CreateInstructorRequest(
    val fullName: String,
    val email: String,
    val password: String,
    val college: String? = null,
    val department: String? = null,
    val specialization: String? = null,
    val academicDegree: String? = null,
    val phoneNumber: String? = null
)

data class AdminInstructorDto(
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

data class AdminInstructorsResponse(
    val instructors: List<AdminInstructorDto>
)

data class CreateInstructorResponse(
    val message: String,
    val instructor: CreatedInstructorDto
)

data class CreatedInstructorDto(
    val UserId: Int,
    val FullName: String,
    val Email: String,
    val Role: String,
    val IsActive: Boolean
)

data class UpdateInstructorStatusRequest(
    val isActive: Boolean
)

data class UpdateInstructorStatusResponse(
    val message: String,
    val instructor: UpdatedInstructorDto
)

data class UpdatedInstructorDto(
    val UserId: Int,
    val FullName: String,
    val Email: String,
    val IsActive: Boolean
)


data class AdminStudentDto(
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

data class AdminStudentsResponse(
    val students: List<AdminStudentDto>,
    val count: Int
)

data class UpdateStudentStatusRequest(
    val isActive: Boolean
)

data class UpdateStudentStatusResponse(
    val message: String,
    val student: UpdatedStudentDto
)

data class UpdatedStudentDto(
    val UserId: Int,
    val FullName: String,
    val Email: String,
    val IsActive: Boolean
)


data class AdminCourseDto(
    val CourseId: Int,
    val CourseName: String,
    val JoinCode: String,
    val CreatedAt: String? = null,
    val InstructorId: Int,
    val InstructorName: String,
    val InstructorEmail: String,
    val StudentCount: Int
)

data class AdminCoursesResponse(
    val courses: List<AdminCourseDto>,
    val count: Int
)

data class AdminDashboardStatsDto(
    val totalQuizzes: Int,
    val totalStudents: Int,
    val averageSuccessRate: Double
)

data class AdminActivityDto(
    val ActivityId: String,
    val ActorUserId: Int?,
    val ActorName: String,
    val ActorRole: String,
    val ActivityType: String,
    val Description: String,
    val RelatedEntityType: String?,
    val RelatedEntityId: Int?,
    val CreatedAt: String
)

data class AdminDashboardResponse(
    val stats: AdminDashboardStatsDto,
    val recentActivities: List<AdminActivityDto>
)


// =====================================
// Admin Course Management Models
// =====================================

data class AdminCourseManagementDto(
    val CourseId: Int,
    val CourseName: String,
    val JoinCode: String,
    val CreatedAt: String?,
    val IsActive: Boolean,
    val InstructorId: Int,
    val InstructorName: String,
    val InstructorEmail: String,
    val StudentsCount: Int
)

data class AdminCourseManagementResponse(
    val courses: List<AdminCourseManagementDto>
)

data class AdminCourseStudentDto(
    val StudentId: Int,
    val FullName: String,
    val Email: String,
    val StudentIsActive: Boolean,
    val EnrolledAt: String?
)

data class AdminCourseDetailsDto(
    val CourseId: Int,
    val CourseName: String,
    val JoinCode: String,
    val CreatedAt: String?,
    val IsActive: Boolean,
    val InstructorId: Int,
    val InstructorName: String,
    val InstructorEmail: String
)

data class AdminCourseDetailsResponse(
    val course: AdminCourseDetailsDto,
    val students: List<AdminCourseStudentDto>,
    val studentsCount: Int
)

data class UpdateCourseStatusDto(
    val CourseId: Int,
    val CourseName: String,
    val IsActive: Boolean
)

data class UpdateCourseStatusResponse(
    val message: String,
    val course: UpdateCourseStatusDto
)



// =====================================
// API Service
// =====================================

interface ApiService {

    // Authentication
    @POST("api/auth/register")
    suspend fun register(
        @Body request: RegisterRequest
    ): Response<RegisterResponse>

    @POST("api/auth/login")
    suspend fun login(
        @Body request: LoginRequest
    ): Response<LoginResponse>

    @POST("api/auth/refresh")
    suspend fun refreshToken(
        @Body request: RefreshRequest
    ): Response<RefreshResponse>

    @POST("api/auth/logout")
    suspend fun logout(
        @Body request: LogoutRequest
    ): Response<ApiMessageResponse>

    // Courses
    @GET("api/courses")
    suspend fun getAllCourses(): Response<CoursesResponse>

    @GET("api/courses/student/my-courses")
    suspend fun getMyCourses(): Response<CoursesResponse>

    @POST("api/courses/join")
    suspend fun joinCourse(
        @Body request: JoinCourseRequest
    ): Response<ApiMessageResponse>

    @POST("api/courses")
    suspend fun createCourse(
        @Body request: CreateCourseRequest
    ): Response<ApiMessageResponse>

    @GET("api/courses/{courseId}")
    suspend fun getCourseDetails(
        @Path("courseId") courseId: Int
    ): Response<CourseDetailsResponse>

    @GET("api/courses/instructor/my-courses")
    suspend fun getInstructorCourses(): Response<InstructorCoursesResponse>

    // Quizzes
    @POST("api/quizzes")
    suspend fun createQuiz(
        @Body request: CreateQuizRequest
    ): Response<CreateQuizResponse>

    @PATCH("api/quizzes/{quizId}/publish")
    suspend fun publishQuiz(
        @Path("quizId") quizId: Int
    ): Response<ApiMessageResponse>

    @DELETE("api/quizzes/{quizId}")
    suspend fun deleteQuiz(
        @Path("quizId") quizId: Int
    ): Response<ApiMessageResponse>

    @GET("api/quizzes")
    suspend fun getAllQuizzes(): Response<QuizzesResponse>

    @GET("api/quizzes/course/{courseId}")
    suspend fun getCourseQuizzes(
        @Path("courseId") courseId: Int
    ): Response<QuizzesResponse>

    // Questions
    @GET("api/questions/quiz/{quizId}")
    suspend fun getQuizQuestions(
        @Path("quizId") quizId: Int
    ): Response<QuestionsResponse>

    @GET("api/questions/instructor/quiz/{quizId}")
    suspend fun getInstructorQuestions(
        @Path("quizId") quizId: Int
    ): Response<InstructorQuestionsResponse>

    @DELETE("api/questions/{questionId}")
    suspend fun deleteQuestion(
        @Path("questionId") questionId: Int
    ): Response<ApiMessageResponse>

    @POST("api/questions")
    suspend fun createQuestion(
        @Body request: CreateQuestionRequest
    ): Response<CreateQuestionResponse>

    // Update an existing question
    @PUT("api/questions/{questionId}")
    suspend fun updateQuestion(
        @Path("questionId") questionId: Int,
        @Body request: UpdateQuestionRequest
    ): Response<ApiMessageResponse>

    // Save question ordering
    @PATCH("api/questions/quiz/{quizId}/reorder")
    suspend fun reorderQuestions(
        @Path("quizId") quizId: Int,
        @Body request: ReorderQuestionsRequest
    ): Response<ReorderQuestionsResponse>

    // Attempts
    @POST("api/attempts/start")
    suspend fun startAttempt(
        @Body request: StartAttemptRequest
    ): Response<StartAttemptResponse>

    @POST("api/attempts/{attemptId}/submit")
    suspend fun submitAttempt(
        @Path("attemptId") attemptId: Int,
        @Body request: SubmitAttemptRequest
    ): Response<SubmitAttemptResponse>

    @POST("api/attempts/{attemptId}/violation")
    suspend fun reportViolation(
        @Path("attemptId") attemptId: Int,
        @Body request: ViolationRequest
    ): Response<ApiMessageResponse>

    @POST("api/attempts/{attemptId}/answers")
    suspend fun saveAnswer(
        @Path("attemptId") attemptId: Int,
        @Body request: SubmitAnswerDto
    ): Response<SaveAnswerResponse>

    @GET("api/attempts/student/quiz/{quizId}/active-attempt")
    suspend fun getActiveAttempt(
        @Path("quizId") quizId: Int
    ): Response<ActiveAttemptResponse>

    @GET("api/attempts/student/quizzes-taken")
    suspend fun getQuizzesTaken(): Response<QuizzesTakenResponse>

    @GET("api/attempts/student/my-results")
    suspend fun getMyResults(): Response<StudentResultsResponse>

    @GET("api/attempts/instructor/my-results")
    suspend fun getInstructorResults(): Response<InstructorResultsResponse>

    @GET("api/attempts/instructor/pending-essays")
    suspend fun getPendingEssayAnswers():
            Response<PendingEssayAnswersResponse>

    @POST("api/attempts/instructor/attempts/{attemptId}/questions/{questionId}/grade")
    suspend fun gradeEssayAnswer(
        @Path("attemptId") attemptId: Int,
        @Path("questionId") questionId: Int,
        @Body request: GradeEssayRequest
    ): Response<GradeEssayResponse>

    @GET("api/attempts/instructor/course/{courseId}/progress")
    suspend fun getCourseProgress(
        @Path("courseId") courseId: Int
    ): Response<CourseProgressResponse>

    @GET("api/attempts/instructor/quiz/{quizId}/essay-submissions")
    suspend fun getEssaySubmissions(
        @Path("quizId") quizId: Int
    ): Response<EssaySubmissionsResponse>

    @GET("api/attempts/instructor/attempts/{attemptId}/essay-answers")
    suspend fun getEssayAnswers(
        @Path("attemptId") attemptId: Int
    ): Response<EssayAnswersResponse>

    // =====================================
    // Admin
    // =====================================

    @GET("api/admin/instructors")
    suspend fun getAdminInstructors(): Response<AdminInstructorsResponse>

    @POST("api/admin/instructors")
    suspend fun createInstructor(
        @Body request: CreateInstructorRequest
    ): Response<CreateInstructorResponse>

    @PATCH("api/admin/instructors/{instructorId}/status")
    suspend fun updateInstructorStatus(
        @Path("instructorId") instructorId: Int,
        @Body request: UpdateInstructorStatusRequest
    ): Response<UpdateInstructorStatusResponse>

    @GET("api/admin/students")
    suspend fun getAdminStudents(
        @retrofit2.http.Query("search") search: String? = null
    ): Response<AdminStudentsResponse>

    @PATCH("api/admin/students/{studentId}/status")
    suspend fun updateStudentStatus(
        @Path("studentId") studentId: Int,
        @Body request: UpdateStudentStatusRequest
    ): Response<UpdateStudentStatusResponse>

    @GET("api/admin/courses")
    suspend fun getAdminCourses(): Response<AdminCoursesResponse>

    @GET("api/admin/dashboard")
    suspend fun getAdminDashboard(): Response<AdminDashboardResponse>


    // =====================================
    // Admin Course Management
    // =====================================

    @GET("api/courses/admin/all")
    suspend fun getAdminCourseManagement():
            Response<AdminCourseManagementResponse>

    @GET("api/courses/admin/{courseId}")
    suspend fun getAdminCourseDetails(
        @Path("courseId") courseId: Int
    ): Response<AdminCourseDetailsResponse>

    @PATCH("api/courses/admin/{courseId}/activate")
    suspend fun activateCourse(
        @Path("courseId") courseId: Int
    ): Response<UpdateCourseStatusResponse>

    @PATCH("api/courses/admin/{courseId}/deactivate")
    suspend fun deactivateCourse(
        @Path("courseId") courseId: Int
    ): Response<UpdateCourseStatusResponse>

}
