
package com.example.quizmaster.ui.navigation

import android.widget.Toast
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import com.example.quizmaster.data.local.TokenManager
import com.example.quizmaster.data.remote.ApiHelper
import com.example.quizmaster.data.remote.LoginRequest
import com.example.quizmaster.data.remote.JoinCourseRequest
import com.example.quizmaster.data.remote.CreateCourseRequest
import com.example.quizmaster.data.remote.CourseDetailsDto
import com.example.quizmaster.data.remote.StartAttemptRequest
import com.example.quizmaster.data.remote.SubmitAnswerDto
import com.example.quizmaster.data.remote.SubmitAttemptRequest
import com.example.quizmaster.data.remote.InstructorCourseDto
import com.example.quizmaster.data.remote.QuizDto
import com.example.quizmaster.data.remote.CreateQuizRequest
import com.example.quizmaster.data.remote.CreateQuestionRequest
import com.example.quizmaster.data.remote.CreateOptionRequest
import com.example.quizmaster.data.remote.InstructorQuestionRowDto
import com.example.quizmaster.data.remote.CourseProgressResponse
import com.example.quizmaster.data.remote.StudentResultDto
import com.example.quizmaster.data.remote.InstructorResultDto
import com.example.quizmaster.data.remote.EssaySubmissionDto
import com.example.quizmaster.data.remote.EssayAnswerDetailDto
import com.example.quizmaster.data.remote.GradeEssayRequest
import com.example.quizmaster.data.remote.AdminInstructorDto
import com.example.quizmaster.data.remote.CreateInstructorRequest
import com.example.quizmaster.data.remote.UpdateInstructorStatusRequest
import com.example.quizmaster.ui.screens.*
import kotlinx.coroutines.launch
import com.example.quizmaster.data.remote.UpdateQuestionRequest
import com.example.quizmaster.data.remote.ReorderQuestionsRequest
import com.example.quizmaster.data.remote.RegisterRequest
import com.example.quizmaster.data.remote.AdminStudentDto
import com.example.quizmaster.data.remote.UpdateStudentStatusRequest
import com.example.quizmaster.ui.screens.AdminStudentsScreen
import com.example.quizmaster.data.remote.AdminCourseManagementDto
import com.example.quizmaster.data.remote.AdminCourseDetailsResponse
import com.example.quizmaster.data.remote.UpdateCourseStatusResponse
import com.example.quizmaster.data.remote.AdminDashboardStatsDto
import com.example.quizmaster.data.remote.AdminActivityDto
import com.example.quizmaster.ui.screens.StudentProgressScreen

private enum class AppScreen {
    Welcome,
    Login,
    Register,
    StudentHome,
    StudentCourses,
    StudentQuizzes,
    StudentResults,
    StudentProgress,
    InstructorHome,
    InstructorCourses,
    InstructorCourseDetails,
    InstructorCourseQuizzes,
    InstructorQuizzes,
    InstructorQuizQuestions,
    InstructorProgress,
    InstructorResults,
    InstructorEssaySubmissions,
    InstructorEssayAnswers,
    AdminActivities,
    AdminHome,
    AdminStudents,
    AdminCourses,
    Reports,
    AdminCourseDetails,
    CreateInstructor,
    CreateQuiz,
    CreateCourse,
    CourseDetails,
    CourseQuizzes,
    QuizTaking,
    Settings,
    Account,
    QuizResult
}

@Composable
fun AppNavigation(
    selectedTheme: String,
    onThemeChange: (String) -> Unit,
    selectedLanguage: String,
    onLanguageChange: (String) -> Unit
) {
    val context = LocalContext.current
    val api = remember { ApiHelper.getApiService(context) }
    val tokenManager = remember { TokenManager(context) }
    val scope = rememberCoroutineScope()

    var currentScreen by remember {
        mutableStateOf(AppScreen.Welcome)
    }

    var previousScreen by remember {
        mutableStateOf(AppScreen.Welcome)
    }

    var checkingSession by remember {
        mutableStateOf(true)
    }

    var loggedInUserName by remember {
        mutableStateOf("User")
    }

    var loggedInUserEmail by remember {
        mutableStateOf("")
    }

    var loggedInUserRole by remember {
        mutableStateOf("")
    }

    // Admin states
    var adminInstructors by remember {
        mutableStateOf<List<AdminInstructorDto>>(emptyList())
    }

    var adminLoading by remember {
        mutableStateOf(false)
    }

    var adminMessage by remember {
        mutableStateOf("")
    }

    var creatingInstructor by remember {
        mutableStateOf(false)
    }

    var adminStudents by remember {
        mutableStateOf<List<AdminStudentDto>>(emptyList())
    }

    var adminStudentsLoading by remember {
        mutableStateOf(false)
    }

    var adminStudentsMessage by remember {
        mutableStateOf("")
    }

    var adminStudentSearch by remember {
        mutableStateOf("")
    }

    // Student and instructor states
    var courses by remember {
        mutableStateOf(emptyList<StudentCourse>())
    }

    var quizzesTakenCount by remember {
        mutableIntStateOf(0)
    }

    var instructorCourses by remember {
        mutableStateOf(emptyList<InstructorCourseDto>())
    }

    var instructorCoursesCount by remember {
        mutableIntStateOf(0)
    }

    var instructorPublishedQuizzesCount by remember {
        mutableIntStateOf(0)
    }

    var selectedCourse by remember {
        mutableStateOf<CourseDetailsDto?>(null)
    }

    var availableCourses by remember {
        mutableStateOf<List<AvailableCourse>>(emptyList())
    }

    var isStudentQuiz by remember {
        mutableStateOf(false)
    }

    var selectedInstructorCourse by remember {
        mutableStateOf<InstructorCourseDto?>(null)
    }

    var isSelectingCourseForQuiz by remember {
        mutableStateOf(false)
    }

    var quizzes by remember {
        mutableStateOf(emptyList<CourseQuiz>())
    }

    var studentResults by remember {
        mutableStateOf<List<StudentResultDto>>(emptyList())
    }

    var instructorQuizzes by remember {
        mutableStateOf(emptyList<QuizDto>())
    }

    var studentQuizzes by remember {
        mutableStateOf(emptyList<QuizDto>())
    }

    var selectedQuiz by remember {
        mutableStateOf<CourseQuiz?>(null)
    }

    var savingQuestion by remember {
        mutableStateOf(false)
    }

    var questionMessage by remember {
        mutableStateOf("")
    }

    var questions by remember {
        mutableStateOf(emptyList<QuizQuestion>())
    }

    var instructorQuestions by remember {
        mutableStateOf<List<InstructorQuestionRowDto>>(emptyList())
    }

    var loadingInstructorQuestions by remember {
        mutableStateOf(false)
    }

    var currentAttemptId by remember {
        mutableIntStateOf(0)
    }

    var quizResultScore by remember {
        mutableDoubleStateOf(0.0)
    }

    var quizResultTotalPoints by remember {
        mutableDoubleStateOf(0.0)
    }

    var quizResultPassed by remember {
        mutableStateOf(false)
    }

    var courseProgress by remember {
        mutableStateOf<CourseProgressResponse?>(null)
    }

    var progressError by remember {
        mutableStateOf("")
    }

    var quizAttemptsRemaining by remember {
        mutableIntStateOf(0)
    }

    var completedQuizTitle by remember {
        mutableStateOf("")
    }

    var loading by remember {
        mutableStateOf(false)
    }

    var loginError by remember {
        mutableStateOf("")
    }

    var courseMessage by remember {
        mutableStateOf("")
    }

    var quizMessage by remember {
        mutableStateOf("")
    }

    var instructorResults by remember {
        mutableStateOf<List<InstructorResultDto>>(emptyList())
    }

    var essaySubmissions by remember {
        mutableStateOf(emptyList<EssaySubmissionDto>())
    }

    var loadingEssaySubmissions by remember {
        mutableStateOf(false)
    }

    var selectedEssaySubmission by remember {
        mutableStateOf<EssaySubmissionDto?>(null)
    }

    var essaySubmissionsError by remember {
        mutableStateOf("")
    }

    var essayAnswers by remember {
        mutableStateOf(emptyList<EssayAnswerDetailDto>())
    }

    var loadingEssayAnswers by remember {
        mutableStateOf(false)
    }


    var savingEssayGrade by remember {
        mutableStateOf(false)
    }

    var quizResultStatus by remember {
        mutableStateOf("Failed")
    }

    var adminCourses by remember {
        mutableStateOf<List<AdminCourseManagementDto>>(emptyList())
    }

    var adminCourseUpdatingId by remember {
        mutableStateOf<Int?>(null)
    }

    var selectedAdminCourseDetails by remember {
        mutableStateOf<AdminCourseDetailsResponse?>(null)
    }

    var adminCourseDetailsLoading by remember {
        mutableStateOf(false)
    }

    var adminCoursesLoading by remember {
        mutableStateOf(false)
    }

    var adminCoursesMessage by remember {
        mutableStateOf("")
    }
    // Admin states
    var adminDashboardStats by remember {
        mutableStateOf<AdminDashboardStatsDto?>(null)
    }

    var adminDashboardLoading by remember {
        mutableStateOf(false)
    }

    var adminDashboardMessage by remember {
        mutableStateOf("")
    }

    var adminRecentActivities by remember {
        mutableStateOf<List<AdminActivityDto>>(emptyList())
    }


    fun logout() {
        scope.launch {
            try {
                tokenManager.clearToken()

                loggedInUserName = "User"
                loggedInUserEmail = ""
                loggedInUserRole = ""

                adminInstructors = emptyList()
                adminStudents = emptyList()
                adminCourses = emptyList()
                adminRecentActivities = emptyList()
                adminDashboardStats = null

                adminMessage = ""
                adminStudentsMessage = ""
                adminCoursesMessage = ""
                adminDashboardMessage = ""

                previousScreen = AppScreen.Welcome
                currentScreen = AppScreen.Welcome

                Toast.makeText(
                    context,
                    "Logged out successfully",
                    Toast.LENGTH_SHORT
                ).show()

            } catch (e: Exception) {
                Toast.makeText(
                    context,
                    "Logout failed: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    // =====================================
    // Admin functions
    // =====================================

    fun loadAdminInstructors() {
        scope.launch {
            adminLoading = true
            adminMessage = ""

            try {
                val response = api.getAdminInstructors()

                if (response.isSuccessful) {
                    adminInstructors =
                        response.body()?.instructors ?: emptyList()
                } else {
                    adminMessage = response.errorBody()?.string()
                        ?: "Failed to load instructors"
                }
            } catch (e: Exception) {
                adminMessage = "Connection error: ${e.message}"
            } finally {
                adminLoading = false
            }
        }
    }


    fun loadAdminDashboard() {
        scope.launch {
            adminDashboardLoading = true
            adminDashboardMessage = ""

            try {
                val response = api.getAdminDashboard()

                if (response.isSuccessful) {
                    val dashboard = response.body()

                    adminDashboardStats = dashboard?.stats
                    adminRecentActivities =
                        dashboard?.recentActivities ?: emptyList()

                    if (dashboard == null) {
                        adminDashboardMessage = "Empty dashboard response"
                    }
                } else {
                    adminDashboardMessage =
                        response.errorBody()?.string()
                            ?: "Failed to load dashboard"
                }
            } catch (e: Exception) {
                adminDashboardMessage =
                    "Connection error: ${e.message}"
            } finally {
                adminDashboardLoading = false
            }
        }
    }


    fun createInstructor(
        fullName: String,
        email: String,
        password: String,
        college: String,
        department: String,
        specialization: String,
        academicDegree: String,
        phoneNumber: String
    ) {
        scope.launch {
            creatingInstructor = true
            adminMessage = ""

            try {
                val response = api.createInstructor(
                    CreateInstructorRequest(
                        fullName = fullName,
                        email = email,
                        password = password,
                        college = college.ifBlank { null },
                        department = department.ifBlank { null },
                        specialization = specialization.ifBlank { null },
                        academicDegree = academicDegree.ifBlank { null },
                        phoneNumber = phoneNumber.ifBlank { null }
                    )
                )

                if (response.isSuccessful) {
                    Toast.makeText(
                        context,
                        response.body()?.message
                            ?: "Instructor created successfully",
                        Toast.LENGTH_LONG
                    ).show()

                    adminMessage = ""
                    currentScreen = AppScreen.AdminHome
                    loadAdminInstructors()
                } else {
                    adminMessage = response.errorBody()?.string()
                        ?: "Failed to create instructor"

                    Toast.makeText(
                        context,
                        adminMessage,
                        Toast.LENGTH_LONG
                    ).show()
                }
            } catch (e: Exception) {
                adminMessage = "Connection error: ${e.message}"

                Toast.makeText(
                    context,
                    adminMessage,
                    Toast.LENGTH_LONG
                ).show()
            } finally {
                creatingInstructor = false
            }
        }
    }

    fun toggleInstructorStatus(
        instructorId: Int,
        isActive: Boolean
    ) {
        scope.launch {
            adminMessage = ""

            try {
                val response = api.updateInstructorStatus(
                    instructorId = instructorId,
                    request = UpdateInstructorStatusRequest(
                        isActive = isActive
                    )
                )

                if (response.isSuccessful) {
                    Toast.makeText(
                        context,
                        if (isActive) {
                            "Instructor activated successfully"
                        } else {
                            "Instructor disabled successfully"
                        },
                        Toast.LENGTH_SHORT
                    ).show()

                    loadAdminInstructors()
                } else {
                    adminMessage = response.errorBody()?.string()
                        ?: "Failed to update instructor status"
                }
            } catch (e: Exception) {
                adminMessage = "Connection error: ${e.message}"
            }
        }
    }

    fun loadAdminStudents(search: String = adminStudentSearch) {
        scope.launch {
            adminStudentsLoading = true
            adminStudentsMessage = ""

            try {
                val response = api.getAdminStudents(
                    search = search.takeIf { it.isNotBlank() }
                )

                if (response.isSuccessful) {
                    adminStudents = response.body()?.students ?: emptyList()
                } else {
                    adminStudentsMessage =
                        response.errorBody()?.string()
                            ?: "Failed to load students"
                }
            } catch (e: Exception) {
                adminStudentsMessage = "Connection error: ${e.message}"
            } finally {
                adminStudentsLoading = false
            }
        }
    }

    fun loadAdminCourses() {
        scope.launch {
            adminCoursesLoading = true
            adminCoursesMessage = ""

            try {
                val response = api.getAdminCourseManagement()

                if (response.isSuccessful) {
                    adminCourses =
                        response.body()?.courses ?: emptyList()
                } else {
                    adminCoursesMessage =
                        response.errorBody()?.string()
                            ?: "Failed to load courses"
                }
            } catch (e: Exception) {
                adminCoursesMessage =
                    "Connection error: ${e.message}"
            } finally {
                adminCoursesLoading = false
            }
        }
    }

    fun toggleAdminCourseStatus(
        courseId: Int,
        isActive: Boolean
    ) {
        scope.launch {
            adminCourseUpdatingId = courseId
            adminCoursesMessage = ""

            try {
                val response = if (isActive) {
                    api.activateCourse(courseId)
                } else {
                    api.deactivateCourse(courseId)
                }

                if (response.isSuccessful) {
                    Toast.makeText(
                        context,
                        if (isActive) {
                            "Course activated successfully"
                        } else {
                            "Course deactivated successfully"
                        },
                        Toast.LENGTH_SHORT
                    ).show()

                    loadAdminCourses()
                } else {
                    adminCoursesMessage =
                        response.errorBody()?.string()
                            ?: "Failed to update course status"
                }
            } catch (e: Exception) {
                adminCoursesMessage =
                    "Connection error: ${e.message}"
            } finally {
                adminCourseUpdatingId = null
            }
        }
    }

    fun loadAdminCourseDetails(courseId: Int) {
        scope.launch {
            adminCourseDetailsLoading = true
            selectedAdminCourseDetails = null

            try {
                val response = api.getAdminCourseDetails(courseId)

                if (response.isSuccessful) {
                    selectedAdminCourseDetails = response.body()

                    if (selectedAdminCourseDetails == null) {
                        Toast.makeText(
                            context,
                            "Empty course details",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                } else {
                    Toast.makeText(
                        context,
                        response.errorBody()?.string()
                            ?: "Failed to load course details",
                        Toast.LENGTH_LONG
                    ).show()
                }
            } catch (e: Exception) {
                Toast.makeText(
                    context,
                    "Connection error: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            } finally {
                adminCourseDetailsLoading = false
            }
        }
    }

    fun toggleStudentStatus(
        studentId: Int,
        isActive: Boolean
    ) {
        scope.launch {
            adminStudentsMessage = ""

            try {
                val response = api.updateStudentStatus(
                    studentId = studentId,
                    request = UpdateStudentStatusRequest(
                        isActive = isActive
                    )
                )

                if (response.isSuccessful) {
                    Toast.makeText(
                        context,
                        if (isActive) {
                            "Student activated successfully"
                        } else {
                            "Student disabled successfully"
                        },
                        Toast.LENGTH_SHORT
                    ).show()

                    loadAdminStudents()
                } else {
                    adminStudentsMessage =
                        response.errorBody()?.string()
                            ?: "Failed to update student status"
                }
            } catch (e: Exception) {
                adminStudentsMessage = "Connection error: ${e.message}"
            }
        }
    }

    // =====================================
    // Student functions
    // =====================================

    fun loadCourses() {
        scope.launch {
            loading = true

            try {
                val response = api.getMyCourses()

                if (response.isSuccessful) {
                    courses = response.body()?.courses?.map {
                        StudentCourse(
                            id = it.CourseId,
                            name = it.CourseName,
                            instructorName = it.InstructorName ?: "—"
                        )
                    } ?: emptyList()
                } else {
                    Toast.makeText(
                        context,
                        "Failed to load courses",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            } catch (e: Exception) {
                Toast.makeText(
                    context,
                    "Connection error: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            } finally {
                loading = false
            }
        }
    }

    fun loadAvailableCourses() {
        scope.launch {
            try {
                val response = api.getAllCourses()

                if (response.isSuccessful) {
                    availableCourses = response.body()?.courses?.map {
                        AvailableCourse(
                            id = it.CourseId,
                            name = it.CourseName,
                            instructorName = it.InstructorName ?: "—"
                        )
                    } ?: emptyList()
                } else {
                    Toast.makeText(
                        context,
                        "Failed to load available courses",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            } catch (e: Exception) {
                Toast.makeText(
                    context,
                    "Connection error: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    fun loadQuizzesTaken() {
        scope.launch {
            try {
                val response = api.getQuizzesTaken()

                if (response.isSuccessful) {
                    quizzesTakenCount =
                        response.body()?.quizzesTaken ?: 0
                }
            } catch (e: Exception) {
                quizzesTakenCount = 0
            }
        }
    }

    fun loadStudentQuizzes() {
        scope.launch {
            loading = true

            try {
                val response = api.getAllQuizzes()

                if (response.isSuccessful) {
                    studentQuizzes =
                        response.body()?.quizzes ?: emptyList()
                } else {
                    Toast.makeText(
                        context,
                        "Failed to load quizzes",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            } catch (e: Exception) {
                Toast.makeText(
                    context,
                    "Connection error: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            } finally {
                loading = false
            }
        }
    }

    fun loadStudentResults() {
        scope.launch {
            loading = true

            try {
                val response = api.getMyResults()

                if (response.isSuccessful) {
                    studentResults = response.body()?.results ?: emptyList()
                } else {
                    Toast.makeText(
                        context,
                        "Failed to load results",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            } catch (e: Exception) {
                Toast.makeText(
                    context,
                    e.message ?: "Something went wrong",
                    Toast.LENGTH_SHORT
                ).show()
            } finally {
                loading = false
            }
        }
    }

    // =====================================
    // Instructor functions
    // =====================================

    fun loadInstructorHomeStats() {
        scope.launch {
            try {
                // Load instructor's own courses
                val coursesResponse = api.getInstructorCourses()

                if (coursesResponse.isSuccessful) {
                    val loadedCourses =
                        coursesResponse.body()?.courses ?: emptyList()

                    instructorCourses = loadedCourses
                    instructorCoursesCount = loadedCourses.size
                }

                // Load instructor's quizzes
                val quizzesResponse = api.getAllQuizzes()

                if (quizzesResponse.isSuccessful) {
                    val loadedQuizzes =
                        quizzesResponse.body()?.quizzes ?: emptyList()

                    instructorQuizzes = loadedQuizzes

                    // Count published quizzes only
                    instructorPublishedQuizzesCount =
                        loadedQuizzes.count { it.IsPublished }
                }

            } catch (e: Exception) {
                Toast.makeText(
                    context,
                    "Failed to load dashboard statistics: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    fun loadInstructorCourses() {
        scope.launch {
            loading = true

            try {
                val response = api.getInstructorCourses()

                if (response.isSuccessful) {
                    instructorCourses =
                        response.body()?.courses ?: emptyList()
                } else {
                    Toast.makeText(
                        context,
                        "Failed to load instructor courses",
                        Toast.LENGTH_LONG
                    ).show()
                }
            } catch (e: Exception) {
                Toast.makeText(
                    context,
                    "Connection error: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            } finally {
                loading = false
            }
        }
    }

    fun loadInstructorResults() {
        scope.launch {
            loading = true

            try {
                val response = api.getInstructorResults()

                if (response.isSuccessful) {
                    instructorResults =
                        response.body()?.results ?: emptyList()
                } else {
                    Toast.makeText(
                        context,
                        "Failed to load instructor results",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            } catch (e: Exception) {
                Toast.makeText(
                    context,
                    e.message ?: "Something went wrong",
                    Toast.LENGTH_SHORT
                ).show()
            } finally {
                loading = false
            }
        }
    }

    fun loadCourseProgress(courseId: Int) {
        scope.launch {
            loading = true
            progressError = ""
            courseProgress = null

            try {
                val response = api.getCourseProgress(courseId)

                if (response.isSuccessful) {
                    courseProgress = response.body()

                    if (courseProgress == null) {
                        progressError = "Empty progress response"
                    }
                } else {
                    progressError = response.errorBody()?.string()
                        ?: "Failed to load student progress"
                }
            } catch (e: Exception) {
                progressError = "Connection error: ${e.message}"
            } finally {
                loading = false
            }
        }
    }

    fun loadInstructorQuizzes(courseId: Int) {
        scope.launch {
            loading = true

            try {
                val response = api.getCourseQuizzes(courseId)

                if (response.isSuccessful) {
                    instructorQuizzes =
                        response.body()?.quizzes ?: emptyList()
                } else {
                    Toast.makeText(
                        context,
                        "Failed to load course quizzes",
                        Toast.LENGTH_LONG
                    ).show()
                }
            } catch (e: Exception) {
                Toast.makeText(
                    context,
                    "Connection error: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            } finally {
                loading = false
            }
        }
    }

    fun loadEssaySubmissions(quizId: Int) {
        scope.launch {
            loadingEssaySubmissions = true
            essaySubmissionsError = ""

            try {
                val response = api.getEssaySubmissions(quizId)

                if (response.isSuccessful) {
                    essaySubmissions =
                        response.body()?.submissions ?: emptyList()
                } else {
                    essaySubmissionsError =
                        response.errorBody()?.string()
                            ?: "Failed to load submissions"
                }
            } catch (e: Exception) {
                essaySubmissionsError =
                    "Connection error: ${e.message}"
            } finally {
                loadingEssaySubmissions = false
            }
        }
    }

    fun loadEssayAnswers(attemptId: Int) {
        scope.launch {
            loadingEssayAnswers = true

            try {
                val response = api.getEssayAnswers(attemptId)

                if (response.isSuccessful) {
                    essayAnswers =
                        response.body()?.answers ?: emptyList()
                } else {
                    essayAnswers = emptyList()
                }
            } catch (e: Exception) {
                essayAnswers = emptyList()
            } finally {
                loadingEssayAnswers = false
            }
        }
    }


    fun saveEssayGrade(
        answer: EssayAnswerDetailDto,
        points: Double
    ) {
        scope.launch {
            savingEssayGrade = true

            try {
                val response = api.gradeEssayAnswer(
                    attemptId = answer.AttemptId,
                    questionId = answer.QuestionId,
                    request = GradeEssayRequest(
                        pointsEarned = points
                    )
                )

                if (response.isSuccessful) {
                    loadEssayAnswers(answer.AttemptId)

                    selectedQuiz?.let {
                        loadEssaySubmissions(it.id)
                    }
                }
            } catch (e: Exception) {
                // Connection error
            } finally {
                savingEssayGrade = false
            }
        }
    }


    fun publishQuiz(quizId: Int) {
        scope.launch {
            loading = true

            try {
                val response = api.publishQuiz(quizId)

                if (response.isSuccessful) {
                    Toast.makeText(
                        context,
                        "Quiz published successfully",
                        Toast.LENGTH_SHORT
                    ).show()

                    selectedCourse?.let {
                        loadInstructorQuizzes(it.CourseId)
                    }
                } else {
                    Toast.makeText(
                        context,
                        response.errorBody()?.string()
                            ?: "Failed to publish quiz",
                        Toast.LENGTH_LONG
                    ).show()
                }
            } catch (e: Exception) {
                Toast.makeText(
                    context,
                    "Connection error: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            } finally {
                loading = false
            }
        }
    }

    fun loadAllInstructorQuizzes() {
        scope.launch {
            loading = true

            try {
                val response = api.getAllQuizzes()

                if (response.isSuccessful) {
                    instructorQuizzes =
                        response.body()?.quizzes ?: emptyList()
                } else {
                    Toast.makeText(
                        context,
                        "Failed to load instructor quizzes",
                        Toast.LENGTH_LONG
                    ).show()
                }
            } catch (e: Exception) {
                Toast.makeText(
                    context,
                    "Connection error: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            } finally {
                loading = false
            }
        }
    }

    fun createQuiz(
        courseId: Int,
        title: String,
        description: String,
        durationMinutes: Int,
        allowMultipleAttempts: Boolean
    ) {
        scope.launch {
            loading = true
            quizMessage = ""

            try {
                val response = api.createQuiz(
                    CreateQuizRequest(
                        courseId = courseId,
                        title = title,
                        description = description,
                        durationMinutes = durationMinutes,
                        allowMultipleAttempts = allowMultipleAttempts
                    )
                )

                if (response.isSuccessful) {
                    currentScreen = AppScreen.InstructorQuizzes

                    val quizzesResponse = api.getAllQuizzes()

                    if (quizzesResponse.isSuccessful) {
                        instructorQuizzes =
                            quizzesResponse.body()?.quizzes ?: emptyList()
                    }

                    Toast.makeText(
                        context,
                        "Quiz created successfully",
                        Toast.LENGTH_SHORT
                    ).show()
                } else {
                    quizMessage =
                        "Failed to create quiz: ${response.code()}"
                }
            } catch (e: Exception) {
                quizMessage = "Connection error: ${e.message}"
            } finally {
                loading = false
            }
        }
    }

    fun loadCourseDetails(courseId: Int) {
        scope.launch {
            loading = true
            selectedCourse = null

            try {
                val response = api.getCourseDetails(courseId)

                if (response.isSuccessful) {
                    val result = response.body()

                    if (result != null) {
                        selectedCourse = result.course
                        currentScreen = AppScreen.CourseDetails
                    } else {
                        Toast.makeText(
                            context,
                            "Course details are empty",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                } else {
                    Toast.makeText(
                        context,
                        "Failed to load course details",
                        Toast.LENGTH_LONG
                    ).show()
                }
            } catch (e: Exception) {
                Toast.makeText(
                    context,
                    "Connection error: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            } finally {
                loading = false
            }
        }
    }

    fun loadCourseQuizzes(courseId: Int) {
        scope.launch {
            loading = true
            quizzes = emptyList()

            try {
                val response = api.getCourseQuizzes(courseId)

                if (response.isSuccessful) {
                    quizzes = response.body()?.quizzes?.map {
                        CourseQuiz(
                            id = it.QuizId,
                            title = it.Title,
                            description = it.Description,
                            durationMinutes = it.DurationMinutes
                        )
                    } ?: emptyList()

                    currentScreen = AppScreen.CourseQuizzes
                } else {
                    Toast.makeText(
                        context,
                        "Failed to load course quizzes",
                        Toast.LENGTH_LONG
                    ).show()
                }
            } catch (e: Exception) {
                Toast.makeText(
                    context,
                    "Connection error: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            } finally {
                loading = false
            }
        }
    }


    fun loadInstructorQuestions() {
        scope.launch {
            loadingInstructorQuestions = true

            try {
                val quiz = selectedQuiz

                if (quiz == null) {
                    questionMessage = "No quiz selected"
                    return@launch
                }

                val response = api.getInstructorQuestions(quiz.id)

                if (response.isSuccessful) {
                    instructorQuestions =
                        response.body()?.questions ?: emptyList()
                } else {
                    questionMessage = response.errorBody()?.string()
                        ?: "Failed to load questions"
                }
            } catch (e: Exception) {
                questionMessage = "Connection error: ${e.message}"
            } finally {
                loadingInstructorQuestions = false
            }
        }
    }



    fun loadQuiz(quiz: CourseQuiz) {
        scope.launch {
            loading = true
            selectedQuiz = quiz
            questions = emptyList()
            currentAttemptId = 0

            try {
                val questionsResponse = api.getQuizQuestions(quiz.id)

                if (!questionsResponse.isSuccessful) {
                    Toast.makeText(
                        context,
                        "Failed to load quiz questions",
                        Toast.LENGTH_LONG
                    ).show()
                    return@launch
                }

                val rows = questionsResponse.body()?.questions
                    ?: emptyList()

                val mappedQuestions = rows
                    .groupBy { it.QuestionId }
                    .values
                    .map { questionRows ->
                        val firstRow = questionRows.first()

                        val options = questionRows.mapNotNull { row ->
                            val optionId = row.OptionId
                            val optionText = row.OptionText

                            if (optionId != null && optionText != null) {
                                QuizOption(
                                    id = optionId,
                                    text = optionText
                                )
                            } else {
                                null
                            }
                        }.distinctBy { it.id }

                        QuizQuestion(
                            id = firstRow.QuestionId,
                            questionText = firstRow.QuestionText,
                            options = options,
                            questionType = firstRow.QuestionType
                        )
                    }
                    .sortedBy { question ->
                        rows.first {
                            it.QuestionId == question.id
                        }.QuestionOrder
                    }

                if (mappedQuestions.isEmpty()) {
                    Toast.makeText(
                        context,
                        "This quiz has no available questions",
                        Toast.LENGTH_LONG
                    ).show()
                    return@launch
                }

                val startResponse = api.startAttempt(
                    StartAttemptRequest(quiz.id)
                )

                if (startResponse.isSuccessful) {
                    val attempt = startResponse.body()

                    if (attempt != null) {
                        currentAttemptId = attempt.attemptId
                        questions = mappedQuestions
                        currentScreen = AppScreen.QuizTaking
                    } else {
                        Toast.makeText(
                            context,
                            "Could not start quiz attempt",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                } else {
                    val errorMessage = try {
                        val errorJson = org.json.JSONObject(
                            startResponse.errorBody()?.string() ?: "{}"
                        )
                        errorJson.optString(
                            "message",
                            "Failed to start quiz"
                        )
                    } catch (e: Exception) {
                        "Failed to start quiz"
                    }

                    Toast.makeText(
                        context,
                        errorMessage,
                        Toast.LENGTH_LONG
                    ).show()
                }
            } catch (e: Exception) {
                Toast.makeText(
                    context,
                    "Connection error: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            } finally {
                loading = false
            }
        }
    }


    fun saveQuestion(
        questionText: String,
        questionType: String,
        points: Double,
        options: List<Pair<String, Boolean>>
    ) {
        scope.launch {
            savingQuestion = true
            questionMessage = ""

            try {
                val quiz = selectedQuiz

                if (quiz == null) {
                    questionMessage = "No quiz selected"
                    return@launch
                }

                val request = CreateQuestionRequest(
                    quizId = quiz.id,
                    questionText = questionText,
                    questionType = questionType,
                    points = points,
                    options = if (questionType == "MCQ" || questionType == "TrueFalse") {
                        options.map {
                            CreateOptionRequest(
                                optionText = it.first,
                                isCorrect = it.second
                            )
                        }
                    } else {
                        emptyList()
                    }
                )

                val response = api.createQuestion(request)

                if (response.isSuccessful) {
                    questionMessage = "Question saved successfully"
                    loadInstructorQuestions()
                } else {
                    questionMessage = response.errorBody()?.string()
                        ?: "Failed to save question"
                }

            } catch (e: Exception) {
                questionMessage = "Connection error: ${e.message}"
            } finally {
                savingQuestion = false
            }
        }
    }

    fun updateQuestion(
        questionId: Int,
        questionText: String,
        questionType: String,
        points: Double,
        options: List<Pair<String, Boolean>>
    ) {
        scope.launch {
            savingQuestion = true
            questionMessage = ""

            try {
                val request = UpdateQuestionRequest(
                    questionText = questionText,
                    questionType = questionType,
                    points = points,
                    options = if (questionType == "MCQ" || questionType == "TrueFalse") {
                        options.map {
                            CreateOptionRequest(
                                optionText = it.first,
                                isCorrect = it.second
                            )
                        }
                    } else {
                        emptyList()
                    }
                )

                val response = api.updateQuestion(
                    questionId = questionId,
                    request = request
                )

                if (response.isSuccessful) {
                    questionMessage = "Question updated successfully"
                    loadInstructorQuestions()
                } else {
                    questionMessage = response.errorBody()?.string()
                        ?: "Failed to update question"
                }

            } catch (e: Exception) {
                questionMessage = "Connection error: ${e.message}"
            } finally {
                savingQuestion = false
            }
        }
    }

    fun reorderQuestions(questionIds: List<Int>) {
        scope.launch {
            savingQuestion = true
            questionMessage = ""

            try {
                val quiz = selectedQuiz

                if (quiz == null) {
                    questionMessage = "No quiz selected"
                    return@launch
                }

                val response = api.reorderQuestions(
                    quizId = quiz.id,
                    request = ReorderQuestionsRequest(
                        questionIds = questionIds
                    )
                )

                if (response.isSuccessful) {
                    questionMessage = "Question order saved"
                    loadInstructorQuestions()
                } else {
                    questionMessage = response.errorBody()?.string()
                        ?: "Failed to reorder questions"

                    loadInstructorQuestions()
                }

            } catch (e: Exception) {
                questionMessage = "Connection error: ${e.message}"
                loadInstructorQuestions()
            } finally {
                savingQuestion = false
            }
        }
    }




    fun submitQuiz(
        answers: Map<Int, Int>,
        textAnswers: Map<Int, String>
    ) {
        if (currentAttemptId <= 0) {
            Toast.makeText(
                context,
                "Invalid quiz attempt",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        scope.launch {
            loading = true

            try {
                val mcqAnswers = answers.map { (questionId, optionId) ->
                    SubmitAnswerDto(
                        questionId = questionId,
                        selectedOptionId = optionId,
                        textAnswer = null
                    )
                }

                val essayAnswers = textAnswers
                    .filterValues { it.isNotBlank() }
                    .map { (questionId, textAnswer) ->
                        SubmitAnswerDto(
                            questionId = questionId,
                            selectedOptionId = null,
                            textAnswer = textAnswer
                        )
                    }

                val answerList = mcqAnswers + essayAnswers

                val response = api.submitAttempt(
                    attemptId = currentAttemptId,
                    request = SubmitAttemptRequest(
                        answers = answerList
                    )
                )

                if (response.isSuccessful) {
                    val result = response.body()

                    if (result != null) {
                        quizResultStatus = result.status.trim()

                        if (quizResultStatus.equals("Pending", ignoreCase = true)) {
                            quizResultScore = 0.0
                            quizResultTotalPoints = 0.0
                            quizResultPassed = false
                        } else {
                            quizResultScore = result.score ?: 0.0
                            quizResultTotalPoints = result.totalPoints ?: 0.0
                            quizResultPassed = result.passed ?: false
                        }

                        // attemptsRemaining can be null for unlimited attempts
                        quizAttemptsRemaining =
                            result.attemptsRemaining ?: 0

                        completedQuizTitle =
                            selectedQuiz?.title ?: "Quiz"

                        currentAttemptId = 0
                        currentScreen = AppScreen.QuizResult
                    } else {
                        Toast.makeText(
                            context,
                            "Empty submission response",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                } else {
                    Toast.makeText(
                        context,
                        response.errorBody()?.string()
                            ?: "Failed to submit quiz",
                        Toast.LENGTH_LONG
                    ).show()
                }
            } catch (e: Exception) {
                Toast.makeText(
                    context,
                    "Connection error: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            } finally {
                loading = false
            }
        }
    }

    // =====================================
    // Restore saved session
    // =====================================

    LaunchedEffect(Unit) {
        try {
            val token = tokenManager.getToken()
            val role = tokenManager.getUserRole()
            val name = tokenManager.getUserName()
            val email = tokenManager.getUserEmail()

            if (!token.isNullOrBlank() && !role.isNullOrBlank()) {
                loggedInUserName = name ?: "User"
                loggedInUserEmail = email ?: ""
                loggedInUserRole = role.trim().lowercase()

                when (role.trim().lowercase()) {
                    "admin" -> {
                        currentScreen = AppScreen.AdminHome
                    }

                    "instructor" -> {
                        currentScreen = AppScreen.InstructorHome
                    }

                    "student" -> {
                        currentScreen = AppScreen.StudentHome
                        loadCourses()
                        loadQuizzesTaken()
                    }

                    else -> {
                        tokenManager.clearToken()
                        loggedInUserName = "User"
                        loggedInUserEmail = ""
                        loggedInUserRole = ""
                        currentScreen = AppScreen.Welcome
                    }
                }
            } else {
                currentScreen = AppScreen.Welcome
            }
        } catch (e: Exception) {
            currentScreen = AppScreen.Welcome
        } finally {
            checkingSession = false
        }
    }
    LaunchedEffect(currentScreen) {
        when (currentScreen) {
            AppScreen.InstructorHome -> {
                loadInstructorHomeStats()
            }

            AppScreen.AdminActivities -> {
                loadAdminDashboard()
            }

            else -> Unit
        }
    }

    if (checkingSession) {
        Text("Loading...")
    } else {
        when (currentScreen) {

            AppScreen.Welcome -> WelcomeScreen(
                onGetStartedClick = {
                    currentScreen = AppScreen.Login
                }
            )

            AppScreen.Login -> LoginScreen(
                onLoginClick = { email, password ->
                    scope.launch {
                        loading = true
                        loginError = ""

                        try {
                            val response = api.login(
                                LoginRequest(email, password)
                            )

                            if (response.isSuccessful) {
                                val result = response.body()

                                if (result != null) {
                                    tokenManager.saveToken(result.token)

                                    tokenManager.saveUserData(
                                        role = result.user.role.trim().lowercase(),
                                        name = result.user.fullName,
                                        email = result.user.email
                                    )

                                    loggedInUserName = result.user.fullName
                                    loggedInUserEmail = tokenManager.getUserEmail() ?: ""
                                    loggedInUserRole = result.user.role.trim().lowercase()

                                    when (result.user.role.trim().lowercase()) {
                                        "admin" -> {
                                            adminMessage = ""
                                            currentScreen = AppScreen.AdminHome
                                        }

                                        "instructor" -> {
                                            currentScreen = AppScreen.InstructorHome
                                        }

                                        "student" -> {
                                            currentScreen = AppScreen.StudentHome
                                            loadCourses()
                                            loadQuizzesTaken()
                                        }

                                        else -> {
                                            loginError =
                                                "Unknown account role: ${result.user.role}"

                                            Toast.makeText(
                                                context,
                                                loginError,
                                                Toast.LENGTH_LONG
                                            ).show()
                                        }
                                    }
                                }
                            } else {
                                loginError = "Invalid email or password"

                                Toast.makeText(
                                    context,
                                    loginError,
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                        } catch (e: Exception) {
                            loginError = "Connection error: ${e.message}"

                            Toast.makeText(
                                context,
                                loginError,
                                Toast.LENGTH_LONG
                            ).show()
                        } finally {
                            loading = false
                        }
                    }
                },
                onRegisterClick = {
                    currentScreen = AppScreen.Register
                },
                onBackClick = {
                    currentScreen = AppScreen.Welcome
                }
            )


            AppScreen.Register -> RegisterScreen(
                onRegisterClick = {
                        fullName,
                        email,
                        password,
                        age,
                        academicYear,
                        college,
                        department,
                        specialization,
                        phoneNumber ->

                    scope.launch {
                        loading = true

                        try {
                            val ageValue = age.toIntOrNull()

                            if (ageValue == null || ageValue <= 0) {
                                Toast.makeText(
                                    context,
                                    "Please enter a valid age",
                                    Toast.LENGTH_LONG
                                ).show()
                                return@launch
                            }

                            val response = api.register(
                                RegisterRequest(
                                    fullName = fullName,
                                    email = email,
                                    password = password,
                                    age = ageValue,
                                    academicYear = academicYear,
                                    college = college,
                                    department = department,
                                    specialization = specialization,
                                    phoneNumber = phoneNumber
                                )
                            )

                            if (response.isSuccessful) {
                                val result = response.body()

                                Toast.makeText(
                                    context,
                                    result?.message ?: "Account created successfully",
                                    Toast.LENGTH_LONG
                                ).show()

                                currentScreen = AppScreen.Login

                            } else {
                                Toast.makeText(
                                    context,
                                    "Registration failed: ${response.code()}",
                                    Toast.LENGTH_LONG
                                ).show()
                            }

                        } catch (e: Exception) {
                            Toast.makeText(
                                context,
                                "Connection error: ${e.message}",
                                Toast.LENGTH_LONG
                            ).show()
                        } finally {
                            loading = false
                        }
                    }
                },
                onLoginClick = {
                    currentScreen = AppScreen.Login
                },
                onBackClick = {
                    currentScreen = AppScreen.Login
                }
            )

            AppScreen.Account -> AccountScreen(
                fullName = loggedInUserName,
                email = loggedInUserEmail,
                role = loggedInUserRole,

                onBackClick = {
                    currentScreen = previousScreen
                },

                onLogoutClick = {
                    logout()
                },

                onHomeClick = {
                    currentScreen = when (loggedInUserRole.trim().lowercase()) {
                        "admin" -> AppScreen.AdminHome
                        "instructor" -> AppScreen.InstructorHome
                        else -> AppScreen.StudentHome
                    }
                },

                onCoursesClick = {
                    when (loggedInUserRole.trim().lowercase()) {
                        "admin" -> {
                            currentScreen = AppScreen.AdminCourses
                            loadAdminCourses()
                        }

                        "instructor" -> {
                            currentScreen = AppScreen.InstructorCourses
                            loadInstructorCourses()
                        }

                        else -> {
                            currentScreen = AppScreen.StudentCourses
                            loadCourses()
                            loadAvailableCourses()
                        }
                    }
                },

                onResultsClick = {
                    if (loggedInUserRole.trim().lowercase() == "student") {
                        currentScreen = AppScreen.StudentResults
                        loadStudentResults()
                    }
                },

                onQuizzesClick = {
                    if (loggedInUserRole.trim().lowercase() == "instructor") {
                        currentScreen = AppScreen.InstructorQuizzes
                        loadAllInstructorQuizzes()
                    }
                },

                onNotificationsClick = {
                    if (loggedInUserRole.trim().lowercase() == "admin") {
                        currentScreen = AppScreen.AdminActivities
                    }
                },

                onSettingsClick = {
                    previousScreen = AppScreen.Account
                    currentScreen = AppScreen.Settings
                }
            )

            // =====================================
            // Admin screens
            // =====================================

            AppScreen.AdminHome -> AdminHomeScreen(
                adminName = loggedInUserName,
                instructors = adminInstructors,
                isLoading = adminLoading,
                message = adminMessage,
                onLoadInstructors = {
                    loadAdminInstructors()
                },
                onAddInstructorClick = {
                    adminMessage = ""
                    currentScreen = AppScreen.CreateInstructor
                },
                onToggleInstructorStatus = { instructorId, newStatus ->
                    toggleInstructorStatus(
                        instructorId,
                        newStatus
                    )
                },
                onReportsClick = {
                    currentScreen = AppScreen.Reports

                    loadAdminInstructors()
                    loadAdminStudents("")
                    loadAdminCourses()
                    loadAdminDashboard()
                },
                onManageStudentsClick = {
                    adminStudentSearch = ""
                    loadAdminStudents("")
                    currentScreen = AppScreen.AdminStudents
                },
                onManageCoursesClick = {
                    loadAdminCourses()
                    currentScreen = AppScreen.AdminCourses
                },
                onSettingsClick = {
                    previousScreen = AppScreen.AdminHome
                    currentScreen = AppScreen.Settings
                },
                onViewAllActivities = {
                    currentScreen = AppScreen.AdminActivities
                },
                dashboardStats = adminDashboardStats,
                recentActivities = adminRecentActivities,
                onLoadDashboard = {
                    loadAdminDashboard()
                },
                onNotificationsClick = {
                    currentScreen = AppScreen.AdminActivities
                },
                onAccountClick = {
                    previousScreen = AppScreen.AdminHome
                    currentScreen = AppScreen.Account
                }
            )

            AppScreen.Reports -> ReportsScreen(
                students = adminStudents,
                instructors = adminInstructors,
                courses = adminCourses,
                dashboardStats = adminDashboardStats,
                isLoading = adminStudentsLoading ||
                        adminLoading ||
                        adminCoursesLoading ||
                        adminDashboardLoading,
                onBackClick = {
                    currentScreen = AppScreen.AdminHome
                }
            )

            AppScreen.AdminStudents -> AdminStudentsScreen(
                students = adminStudents,
                isLoading = adminStudentsLoading,
                message = adminStudentsMessage,
                searchQuery = adminStudentSearch,
                onSearchChange = { newValue ->
                    adminStudentSearch = newValue
                    loadAdminStudents(newValue)
                },
                onRefresh = {
                    loadAdminStudents()
                },
                onToggleStudentStatus = { studentId, newStatus ->
                    toggleStudentStatus(studentId, newStatus)
                },
                onBackClick = {
                    currentScreen = AppScreen.AdminHome
                }
            )

            AppScreen.AdminActivities -> AdminActivitiesScreen(
                activities = adminRecentActivities,

                onBackClick = {
                    currentScreen = AppScreen.AdminHome
                },

                onHomeClick = {
                    currentScreen = AppScreen.AdminHome
                },

                onSettingsClick = {
                    previousScreen = AppScreen.AdminActivities
                    currentScreen = AppScreen.Settings
                },

                onAccountClick = {
                    previousScreen = AppScreen.AdminActivities
                    currentScreen = AppScreen.Account
                }
            )

            AppScreen.AdminCourses -> AdminCoursesScreen(
                courses = adminCourses,
                isLoading = adminCoursesLoading,
                message = adminCoursesMessage,
                updatingCourseId = adminCourseUpdatingId,
                onRefresh = {
                    loadAdminCourses()
                },
                onBackClick = {
                    currentScreen = AppScreen.AdminHome
                },
                onActivateCourse = { courseId ->
                    toggleAdminCourseStatus(courseId, true)
                },
                onDeactivateCourse = { courseId ->
                    toggleAdminCourseStatus(courseId, false)
                },
                onViewStudents = { courseId ->
                    currentScreen = AppScreen.AdminCourseDetails
                    loadAdminCourseDetails(courseId)
                }
            )

            AppScreen.AdminCourseDetails -> AdminCourseDetailsScreen(
                details = selectedAdminCourseDetails,
                isLoading = adminCourseDetailsLoading,
                onRefresh = {
                    selectedAdminCourseDetails?.course?.CourseId?.let {
                        loadAdminCourseDetails(it)
                    }
                },
                onBackClick = {
                    currentScreen = AppScreen.AdminCourses
                }
            )

            AppScreen.CreateInstructor -> CreateInstructorScreen(
                isLoading = creatingInstructor,
                message = adminMessage,
                onCreateInstructor = {
                        fullName,
                        email,
                        password,
                        college,
                        department,
                        specialization,
                        academicDegree,
                        phoneNumber ->

                    createInstructor(
                        fullName,
                        email,
                        password,
                        college,
                        department,
                        specialization,
                        academicDegree,
                        phoneNumber
                    )
                },
                onBackClick = {
                    adminMessage = ""
                    currentScreen = AppScreen.AdminHome
                }
            )

            // =====================================
            // Student screens
            // =====================================

            AppScreen.StudentHome -> StudentHomeScreen(
                studentName = loggedInUserName,
                onCoursesClick = {
                    currentScreen = AppScreen.StudentCourses
                    loadCourses()
                    loadAvailableCourses()
                },
                coursesCount = courses.size,
                quizzesTakenCount = quizzesTakenCount,
                onQuizzesClick = {
                    currentScreen = AppScreen.StudentQuizzes
                    loadStudentQuizzes()
                },
                onResultsClick = {
                    currentScreen = AppScreen.StudentResults
                    loadStudentResults()
                },
                onProgressClick = {
                    currentScreen = AppScreen.StudentProgress
                    loadStudentResults()
                },
                onSettingsClick = {
                    previousScreen = AppScreen.StudentHome
                    currentScreen = AppScreen.Settings
                },
                onAccountClick = {
                    previousScreen = AppScreen.StudentHome
                    currentScreen = AppScreen.Account
                }
            )


            AppScreen.StudentResults -> StudentResultsScreen(
                results = studentResults,
                loading = loading,

                onBackClick = {
                    currentScreen = AppScreen.StudentHome
                },

                onRefresh = {
                    loadStudentResults()
                },

                onHomeClick = {
                    currentScreen = AppScreen.StudentHome
                },

                onCoursesClick = {
                    currentScreen = AppScreen.StudentCourses
                    loadCourses()
                    loadAvailableCourses()
                },

                onResultsClick = {
                    currentScreen = AppScreen.StudentResults
                    loadStudentResults()
                },

                onSettingsClick = {
                    previousScreen = AppScreen.StudentResults
                    currentScreen = AppScreen.Settings
                },

                onAccountClick = {
                    previousScreen = AppScreen.StudentResults
                    currentScreen = AppScreen.Account
                }
            )



            AppScreen.StudentCourses -> StudentCoursesScreen(
                courses = courses,
                availableCourses = availableCourses,
                isLoading = loading,
                message = courseMessage,

                onJoinCourse = { code ->
                    scope.launch {
                        loading = true

                        try {
                            val response = api.joinCourse(
                                JoinCourseRequest(code)
                            )

                            if (response.isSuccessful) {
                                courseMessage = "Joined course successfully"
                                loadCourses()
                            } else {
                                courseMessage =
                                    response.errorBody()?.string()
                                        ?: "Could not join course"
                            }

                            Toast.makeText(
                                context,
                                courseMessage,
                                Toast.LENGTH_LONG
                            ).show()
                        } catch (e: Exception) {
                            Toast.makeText(
                                context,
                                "Connection error: ${e.message}",
                                Toast.LENGTH_LONG
                            ).show()
                        } finally {
                            loading = false
                        }
                    }
                },

                onCourseClick = { courseId ->
                    loadCourseDetails(courseId)
                },

                onBackClick = {
                    currentScreen = AppScreen.StudentHome
                },

                onHomeClick = {
                    currentScreen = AppScreen.StudentHome
                },

                onResultsClick = {
                    currentScreen = AppScreen.StudentResults
                    loadStudentResults()
                },
                onSettingsClick = {
                    previousScreen = AppScreen.StudentCourses
                    currentScreen = AppScreen.Settings
                },

                onAccountClick = {
                    previousScreen = AppScreen.StudentCourses
                    currentScreen = AppScreen.Account
                }
            )

            AppScreen.StudentQuizzes -> StudentQuizzesScreen(
                quizzes = studentQuizzes,
                isLoading = loading,
                onQuizClick = { quiz ->
                    isStudentQuiz = true

                    loadQuiz(
                        CourseQuiz(
                            id = quiz.QuizId,
                            title = quiz.Title,
                            description = quiz.Description,
                            durationMinutes = quiz.DurationMinutes
                        )
                    )
                },
                onBackClick = {
                    currentScreen = AppScreen.StudentHome
                }
            )

            AppScreen.CourseDetails -> {
                val course = selectedCourse

                if (course != null) {
                    CourseDetailsScreen(
                        courseName = course.CourseName,
                        instructorName = course.InstructorName,
                        createdAt = course.CreatedAt,
                        onBackClick = {
                            currentScreen = AppScreen.StudentCourses
                        },
                        onQuizzesClick = {
                            loadCourseQuizzes(course.CourseId)
                        }
                    )
                }
            }

            AppScreen.StudentProgress -> StudentProgressScreen(
                results = studentResults,
                loading = loading,
                onBackClick = {
                    currentScreen = AppScreen.StudentHome
                },
                onRefresh = {
                    loadStudentResults()
                }
            )

            AppScreen.CourseQuizzes -> {
                val course = selectedCourse

                if (course != null) {
                    CourseQuizzesScreen(
                        courseName = course.CourseName,
                        quizzes = quizzes,
                        isLoading = loading,
                        onQuizClick = { quizId ->
                            val quiz = quizzes.find {
                                it.id == quizId
                            }

                            if (quiz != null) {
                                isStudentQuiz = false
                                loadQuiz(quiz)
                            }
                        },
                        onBackClick = {
                            currentScreen = AppScreen.CourseDetails
                        }
                    )
                }
            }

            // =====================================
            // Instructor screens
            // =====================================

            AppScreen.InstructorHome -> InstructorHomeScreen(
                instructorName = loggedInUserName,
                coursesCount = instructorCoursesCount,
                publishedQuizzesCount = instructorPublishedQuizzesCount,
                onCoursesClick = {
                    currentScreen = AppScreen.InstructorCourses
                    loadInstructorCourses()
                },
                onQuizzesClick = {
                    currentScreen = AppScreen.InstructorQuizzes
                    loadAllInstructorQuizzes()
                },
                onResultsClick = {
                    currentScreen = AppScreen.InstructorResults
                    loadInstructorResults()
                },
                onCreateQuizClick = {
                    currentScreen = AppScreen.InstructorCourses
                    loadInstructorCourses()
                },
                onSettingsClick = {
                    previousScreen = AppScreen.InstructorHome
                    currentScreen = AppScreen.Settings
                },
                onAccountClick = {
                    previousScreen = AppScreen.InstructorHome
                    currentScreen = AppScreen.Account
                }
            )

            AppScreen.InstructorCourses -> InstructorCoursesScreen(
                courses = instructorCourses,
                isLoading = loading,
                onCreateCourse = {
                    courseMessage = ""
                    currentScreen = AppScreen.CreateCourse
                },
                onCourseClick = { course ->
                    selectedInstructorCourse = course

                    if (isSelectingCourseForQuiz) {
                        isSelectingCourseForQuiz = false
                        quizMessage = ""
                        currentScreen = AppScreen.CreateQuiz
                    } else {
                        currentScreen = AppScreen.InstructorCourseDetails
                    }
                },
                onCourseProgressClick = { course ->
                    selectedInstructorCourse = course
                    currentScreen = AppScreen.InstructorProgress
                    loadCourseProgress(course.CourseId)
                },
                onBackClick = {
                    currentScreen = AppScreen.InstructorHome
                },
                onHomeClick = {
                    currentScreen = AppScreen.InstructorHome
                },

                onCoursesClick = {
                    currentScreen = AppScreen.InstructorCourses
                    loadInstructorCourses()
                },

                onQuizzesClick = {
                    currentScreen = AppScreen.InstructorQuizzes
                    loadInstructorCourses()
                },

                onSettingsClick = {
                    previousScreen = AppScreen.InstructorCourses
                    currentScreen = AppScreen.Settings
                },

                onAccountClick = {
                    previousScreen = AppScreen.InstructorCourses
                    currentScreen = AppScreen.Account
                }

            )

            AppScreen.InstructorProgress -> {
                InstructorProgressScreen(
                    progress = courseProgress,
                    isLoading = loading,
                    errorMessage = progressError,
                    onRefresh = {
                        selectedInstructorCourse?.let { course ->
                            loadCourseProgress(course.CourseId)
                        }
                    },
                    onBackClick = {
                        currentScreen = AppScreen.InstructorCourses
                    }
                )
            }

            AppScreen.InstructorResults -> InstructorResultsScreen(
                results = instructorResults,
                loading = loading,
                onBackClick = {
                    currentScreen = AppScreen.InstructorHome
                },
                onRefresh = {
                    loadInstructorResults()
                }
            )

            AppScreen.InstructorCourseDetails -> {
                selectedInstructorCourse?.let { course ->
                    InstructorCourseDetailsScreen(
                        course = course,
                        onManageQuizzes = {
                            currentScreen = AppScreen.InstructorCourseQuizzes
                            loadInstructorQuizzes(course.CourseId)
                        },
                        onBackClick = {
                            currentScreen = AppScreen.InstructorCourses
                        }
                    )
                } ?: Text("No course selected")
            }

            AppScreen.InstructorCourseQuizzes -> {
                selectedInstructorCourse?.let { course ->
                    InstructorCourseQuizzesScreen(
                        courseName = course.CourseName,
                        quizzes = instructorQuizzes,
                        isLoading = loading,
                        onCreateQuiz = {
                            quizMessage = ""
                            currentScreen = AppScreen.CreateQuiz
                        },
                        onQuizClick = { quiz ->
                            Toast.makeText(
                                context,
                                "Quiz: ${quiz.Title}",
                                Toast.LENGTH_SHORT
                            ).show()
                        },
                        onBackClick = {
                            currentScreen = AppScreen.InstructorCourseDetails
                        }
                    )
                } ?: Text("No course selected")
            }


            AppScreen.InstructorQuizzes -> {
                InstructorQuizzesScreen(
                    quizzes = instructorQuizzes,
                    isLoading = loading,

                    onBackClick = {
                        currentScreen = AppScreen.InstructorHome
                    },

                    onAddQuizClick = {
                        isSelectingCourseForQuiz = true
                        currentScreen = AppScreen.InstructorCourses
                        loadInstructorCourses()
                    },

                    onPublishQuiz = { quizId ->
                        publishQuiz(quizId)
                    },

                    onQuizClick = { quiz ->
                        selectedQuiz = CourseQuiz(
                            id = quiz.QuizId,
                            title = quiz.Title,
                            description = quiz.Description ?: "",
                            durationMinutes = quiz.DurationMinutes
                        )

                        essaySubmissions = emptyList()
                        currentScreen = AppScreen.InstructorEssaySubmissions
                        loadEssaySubmissions(quiz.QuizId)
                    },

                    onManageQuestionsClick = { quiz ->
                        selectedQuiz = CourseQuiz(
                            id = quiz.QuizId,
                            title = quiz.Title,
                            description = quiz.Description ?: "",
                            durationMinutes = quiz.DurationMinutes
                        )

                        questionMessage = ""
                        instructorQuestions = emptyList()
                        currentScreen = AppScreen.InstructorQuizQuestions
                        loadInstructorQuestions()
                    },

                    // Bottom Navigation
                    onHomeClick = {
                        currentScreen = AppScreen.InstructorHome
                    },

                    onCoursesClick = {
                        currentScreen = AppScreen.InstructorCourses
                        loadInstructorCourses()
                    },

                    onResultsClick = {
                        currentScreen = AppScreen.InstructorResults
                        loadInstructorResults()
                    },

                    onSettingsClick = {
                        previousScreen = AppScreen.InstructorQuizzes
                        currentScreen = AppScreen.Settings
                    },

                    onAccountClick = {
                        previousScreen = AppScreen.InstructorQuizzes
                        currentScreen = AppScreen.Account
                    }
                )
            }


            AppScreen.InstructorQuizQuestions -> {
                InstructorQuizQuestionsScreen(
                    quizTitle = selectedQuiz?.title ?: "",
                    questions = instructorQuestions,
                    isLoadingQuestions = loadingInstructorQuestions,
                    isLoading = savingQuestion,
                    message = questionMessage,
                    onBackClick = {
                        currentScreen = AppScreen.InstructorQuizzes
                    },
                    onRefreshQuestions = {
                        loadInstructorQuestions()
                    },
                    onDeleteQuestion = { questionId ->
                        scope.launch {
                            try {
                                questionMessage = "Deleting question..."

                                val response = api.deleteQuestion(questionId)

                                if (response.isSuccessful) {
                                    questionMessage =
                                        "Question deleted successfully"
                                    loadInstructorQuestions()
                                } else {
                                    questionMessage =
                                        response.errorBody()?.string()
                                            ?: "Failed to delete question"
                                }
                            } catch (e: Exception) {
                                questionMessage =
                                    "Connection error: ${e.message}"
                            }
                        }
                    },
                    onUpdateQuestion = {
                            questionId,
                            questionText,
                            questionType,
                            points,
                            options ->

                        updateQuestion(
                            questionId,
                            questionText,
                            questionType,
                            points,
                            options
                        )
                    },

                    onReorderQuestions = { questionIds ->
                        reorderQuestions(questionIds)
                    },
                    onSaveQuestion = {
                            questionText,
                            questionType,
                            points,
                            options ->

                        saveQuestion(
                            questionText,
                            questionType,
                            points,
                            options
                        )
                    }
                )
            }

            AppScreen.InstructorEssaySubmissions -> {
                InstructorEssaySubmissionsScreen(
                    submissions = essaySubmissions,
                    isLoading = loadingEssaySubmissions,
                    errorMessage = essaySubmissionsError,
                    onSubmissionClick = { submission ->
                        selectedEssaySubmission = submission
                        essayAnswers = emptyList()
                        currentScreen = AppScreen.InstructorEssayAnswers
                        loadEssayAnswers(submission.AttemptId)
                    },
                    onRefresh = {
                        selectedQuiz?.let {
                            loadEssaySubmissions(it.id)
                        }
                    },
                    onBackClick = {
                        currentScreen = AppScreen.InstructorQuizzes
                    }
                )
            }

            AppScreen.InstructorEssayAnswers -> {
                InstructorEssayGradingScreen(
                    answers = essayAnswers,
                    isLoading = loadingEssayAnswers,
                    isSaving = savingEssayGrade,
                    onGrade = { answer, points ->
                        saveEssayGrade(answer, points)
                    },
                    onRefresh = {
                        selectedEssaySubmission?.let {
                            loadEssayAnswers(it.AttemptId)
                        }
                    },
                    onBackClick = {
                        currentScreen = AppScreen.InstructorEssaySubmissions
                    }
                )
            }

            // =====================================
            // Create course and quiz
            // =====================================

            AppScreen.CreateCourse -> CreateCourseScreen(
                isLoading = loading,
                message = courseMessage,
                onCreateCourse = { courseName, joinCode ->
                    scope.launch {
                        loading = true
                        courseMessage = ""

                        try {
                            val response = api.createCourse(
                                CreateCourseRequest(
                                    courseName = courseName,
                                    joinCode = joinCode
                                )
                            )

                            if (response.isSuccessful) {
                                Toast.makeText(
                                    context,
                                    response.body()?.message
                                        ?: "Course created successfully",
                                    Toast.LENGTH_LONG
                                ).show()

                                courseMessage = ""
                                currentScreen = AppScreen.InstructorHome
                            } else {
                                courseMessage =
                                    "Failed to create course. Please check the course name and join code."

                                Toast.makeText(
                                    context,
                                    courseMessage,
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                        } catch (e: Exception) {
                            courseMessage =
                                "Connection error: ${e.message}"

                            Toast.makeText(
                                context,
                                courseMessage,
                                Toast.LENGTH_LONG
                            ).show()
                        } finally {
                            loading = false
                        }
                    }
                },
                onBackClick = {
                    courseMessage = ""
                    currentScreen = AppScreen.InstructorHome
                }
            )

            AppScreen.CreateQuiz -> {
                selectedInstructorCourse?.let { course ->
                    CreateQuizScreen(
                        courseName = course.CourseName,
                        isLoading = loading,
                        message = quizMessage.takeIf {
                            it.isNotBlank()
                        },
                        onCreateQuiz = { title, description, duration, allowMultipleAttempts ->
                            createQuiz(
                                courseId = course.CourseId,
                                title = title,
                                description = description,
                                durationMinutes = duration,
                                allowMultipleAttempts = allowMultipleAttempts
                            )
                        },
                        onBackClick = {
                            currentScreen = AppScreen.InstructorQuizzes
                            loadAllInstructorQuizzes()
                        }
                    )
                } ?: Text("No course selected")
            }

            // =====================================
            // Quiz taking and result
            // =====================================

            AppScreen.QuizTaking -> {
                val quiz = selectedQuiz

                if (quiz != null) {
                    QuizTakingScreen(
                        quizTitle = quiz.title,
                        questions = questions,
                        durationMinutes = quiz.durationMinutes,
                        isLoading = loading,
                        onSubmit = { answers, textAnswers ->
                            submitQuiz(answers, textAnswers)
                        },
                        onBackClick = {
                            currentScreen = if (isStudentQuiz) {
                                AppScreen.StudentQuizzes
                            } else {
                                AppScreen.CourseQuizzes
                            }
                        }
                    )
                }
            }

            AppScreen.QuizResult -> {
                QuizResultScreen(
                    quizTitle = completedQuizTitle,
                    score = quizResultScore,
                    totalPoints = quizResultTotalPoints,
                    passed = quizResultPassed,
                    status = quizResultStatus,
                    attemptsRemaining = quizAttemptsRemaining,
                    onBackClick = {
                        currentScreen = if (isStudentQuiz) {
                            AppScreen.StudentQuizzes
                        } else {
                            AppScreen.CourseQuizzes
                        }
                    }
                )
            }

            // =====================================
            // Settings
            // =====================================



            AppScreen.Settings ->

            SettingsScreen(

                selectedTheme = selectedTheme,
                selectedLanguage = selectedLanguage,
                userRole = loggedInUserRole,


                onThemeChange = onThemeChange,
                onLanguageChange = onLanguageChange,

                onLogoutClick = {
                    logout()
                },

                onBackClick = {
                    currentScreen = previousScreen
                },

                onHomeClick = {
                    currentScreen = when (loggedInUserRole) {
                        "admin" -> AppScreen.AdminHome
                        "instructor" -> AppScreen.InstructorHome
                        else -> AppScreen.StudentHome
                    }
                },

                onCoursesClick = {
                    when (loggedInUserRole) {
                        "admin" -> {
                            currentScreen = AppScreen.AdminCourses
                            loadAdminCourses()
                        }

                        "instructor" -> {
                            currentScreen = AppScreen.InstructorCourses
                            loadInstructorCourses()
                        }

                        else -> {
                            currentScreen = AppScreen.StudentCourses
                            loadCourses()
                            loadAvailableCourses()
                        }
                    }
                },

                onQuizzesClick = {
                    if (loggedInUserRole.trim().lowercase() == "instructor") {
                        currentScreen = AppScreen.InstructorQuizzes
                        loadAllInstructorQuizzes()
                    }
                },

                onStudentsClick = {
                    if (loggedInUserRole.trim().lowercase() == "admin") {
                        adminStudentSearch = ""
                        loadAdminStudents("")
                        currentScreen = AppScreen.AdminStudents
                    }
                },

                onResultsClick = {
                    if (loggedInUserRole == "student") {
                        currentScreen = AppScreen.StudentResults
                        loadStudentResults()
                    }
                },
                onNotificationsClick = {
                    currentScreen = AppScreen.AdminActivities
                },

                onAccountClick = {
                    previousScreen = AppScreen.Settings
                    currentScreen = AppScreen.Account
                }
            )


        }
    }
}
