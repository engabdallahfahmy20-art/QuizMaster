
package com.example.quizmaster.ui.navigation
import android.annotation.SuppressLint
import com.example.quizmaster.R
import androidx.compose.ui.res.stringResource
import com.example.quizmaster.model.StudentCourse
import com.example.quizmaster.model.CourseQuiz
import com.example.quizmaster.model.AvailableCourse
import androidx.compose.runtime.DisposableEffect
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.ProcessLifecycleOwner
import android.widget.Toast
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.quizmaster.viewmodel.LoginViewModel
import com.example.quizmaster.viewmodel.RegisterViewModel
import com.example.quizmaster.viewmodel.StudentCoursesViewModel
import com.example.quizmaster.viewmodel.StudentLearningViewModel
import com.example.quizmaster.viewmodel.SessionViewModel
import androidx.activity.compose.BackHandler
import com.example.quizmaster.viewmodel.QuizAttemptViewModel
import com.example.quizmaster.viewmodel.AdminViewModel
import com.example.quizmaster.viewmodel.InstructorViewModel
import androidx.compose.ui.platform.LocalContext
import com.example.quizmaster.data.remote.LoginRequest
import com.example.quizmaster.data.remote.JoinCourseRequest
import com.example.quizmaster.data.remote.CourseDetailsDto
import com.example.quizmaster.data.remote.StartAttemptRequest
import com.example.quizmaster.data.remote.InstructorCourseDto
import com.example.quizmaster.model.Quiz
import com.example.quizmaster.model.Question
import com.example.quizmaster.data.remote.CourseProgressResponse
import com.example.quizmaster.data.remote.StudentResultDto
import com.example.quizmaster.data.remote.InstructorResultDto
import com.example.quizmaster.data.remote.EssaySubmissionDto
import com.example.quizmaster.data.remote.EssayAnswerDetailDto
import com.example.quizmaster.data.remote.GradeEssayRequest
import com.example.quizmaster.model.Instructor
import com.example.quizmaster.data.remote.UpdateInstructorStatusRequest
import com.example.quizmaster.ui.screens.*
import com.example.quizmaster.data.remote.ReorderQuestionsRequest
import com.example.quizmaster.data.remote.RegisterRequest
import com.example.quizmaster.model.Student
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

@SuppressLint("LocalContextGetResourceValueCall")
@Composable
fun AppNavigation(
    selectedTheme: String,
    onThemeChange: (String) -> Unit,
    selectedLanguage: String,
    onLanguageChange: (String) -> Unit,
    sessionViewModel: SessionViewModel
) {
    val context = LocalContext.current
    val loginViewModel: LoginViewModel = viewModel()
    val loginUiState by loginViewModel.uiState.collectAsState()
    val registerViewModel: RegisterViewModel = viewModel()
    val registerUiState by registerViewModel.uiState.collectAsState()
    val studentCoursesViewModel: StudentCoursesViewModel = viewModel()
    val studentCoursesUiState by studentCoursesViewModel.uiState.collectAsState()
    val studentLearningViewModel: StudentLearningViewModel = viewModel()
    val studentLearningUiState by studentLearningViewModel.uiState.collectAsState()
    val sessionUiState by sessionViewModel.uiState.collectAsState()
    val quizAttemptViewModel: QuizAttemptViewModel = viewModel()
    val adminViewModel: AdminViewModel = viewModel()
    val instructorViewModel: InstructorViewModel = viewModel()
    val instructorUiState by instructorViewModel.uiState.collectAsState()
    val adminUiState by adminViewModel.uiState.collectAsState()
    val quizAttemptUiState by quizAttemptViewModel.uiState.collectAsState()
    val selectedInstructorCourse = instructorUiState.selectedCourse
    val selectedQuiz = instructorUiState.selectedQuiz
    val selectedEssaySubmission = instructorUiState.selectedEssaySubmission
    val isSelectingCourseForQuiz = instructorUiState.isSelectingCourseForQuiz
    val isStudentQuiz = quizAttemptUiState.isStudentQuiz



    LaunchedEffect(studentCoursesUiState.message) {
        if (studentCoursesUiState.message.isNotBlank()) {
            Toast.makeText(context, studentCoursesUiState.message, Toast.LENGTH_LONG).show()
            studentCoursesViewModel.clearMessage()
        }
    }

    LaunchedEffect(studentLearningUiState.errorMessage) {
        studentLearningUiState.errorMessage?.let { message ->
            Toast.makeText(context, message, Toast.LENGTH_LONG).show()
            studentLearningViewModel.clearError()
        }
    }

    var currentScreen by remember {
        mutableStateOf(AppScreen.Welcome)
    }
    DisposableEffect(
        currentScreen,
        quizAttemptUiState.attemptId,
        quizAttemptUiState.isSubmitting,
        isStudentQuiz
    ) {
        val observer = LifecycleEventObserver { _, event ->

            if (
                event == Lifecycle.Event.ON_STOP &&
                currentScreen == AppScreen.QuizTaking &&
                isStudentQuiz &&
                quizAttemptUiState.attemptId != null &&
                !quizAttemptUiState.isSubmitting
            ) {
                quizAttemptViewModel.reportQuizViolation("APP_BACKGROUND")
            }
        }

        val lifecycle = ProcessLifecycleOwner.get().lifecycle
        lifecycle.addObserver(observer)

        onDispose {
            lifecycle.removeObserver(observer)
        }
    }

    var previousScreen by remember {
        mutableStateOf(AppScreen.Welcome)
    }

    BackHandler(enabled = true) {
        currentScreen = when (currentScreen) {

            AppScreen.Welcome -> AppScreen.Welcome

            AppScreen.Login -> AppScreen.Welcome
            AppScreen.Register -> AppScreen.Login

            AppScreen.StudentHome -> AppScreen.StudentHome
            AppScreen.StudentCourses -> AppScreen.StudentHome
            AppScreen.StudentQuizzes -> AppScreen.StudentHome
            AppScreen.StudentResults -> AppScreen.StudentHome
            AppScreen.StudentProgress -> AppScreen.StudentHome

            AppScreen.CourseDetails -> AppScreen.StudentCourses
            AppScreen.CourseQuizzes -> AppScreen.CourseDetails

            AppScreen.InstructorHome -> AppScreen.InstructorHome
            AppScreen.InstructorCourses -> {
                if (isSelectingCourseForQuiz) {
                    instructorViewModel.setSelectingCourseForQuiz(false)
                }
                AppScreen.InstructorHome
            }
            AppScreen.InstructorCourseDetails -> AppScreen.InstructorCourses
            AppScreen.InstructorCourseQuizzes -> AppScreen.InstructorCourseDetails
            AppScreen.InstructorQuizzes -> AppScreen.InstructorHome
            AppScreen.InstructorQuizQuestions -> AppScreen.InstructorQuizzes
            AppScreen.InstructorProgress -> AppScreen.InstructorCourses
            AppScreen.InstructorResults -> AppScreen.InstructorHome
            AppScreen.InstructorEssaySubmissions -> AppScreen.InstructorQuizzes
            AppScreen.InstructorEssayAnswers -> AppScreen.InstructorEssaySubmissions

            AppScreen.AdminHome -> AppScreen.AdminHome
            AppScreen.AdminActivities -> AppScreen.AdminHome
            AppScreen.AdminStudents -> AppScreen.AdminHome
            AppScreen.AdminCourses -> AppScreen.AdminHome
            AppScreen.AdminCourseDetails -> AppScreen.AdminCourses
            AppScreen.Reports -> AppScreen.AdminHome
            AppScreen.CreateInstructor -> AppScreen.AdminHome

            AppScreen.CreateCourse -> AppScreen.InstructorHome
            AppScreen.CreateQuiz -> AppScreen.InstructorQuizzes

            AppScreen.QuizTaking -> {
                if (isStudentQuiz) AppScreen.StudentQuizzes
                else AppScreen.CourseQuizzes
            }

            AppScreen.QuizResult -> {
                if (isStudentQuiz) AppScreen.StudentQuizzes
                else AppScreen.CourseQuizzes
            }

            AppScreen.Settings,
            AppScreen.Account -> previousScreen
        }
    }

    LaunchedEffect(studentCoursesUiState.courseDetailsLoaded) {
        if (studentCoursesUiState.courseDetailsLoaded) currentScreen = AppScreen.CourseDetails
    }

    LaunchedEffect(studentCoursesUiState.courseQuizzesLoaded) {
        if (studentCoursesUiState.courseQuizzesLoaded) currentScreen = AppScreen.CourseQuizzes
    }


    // The authenticated identity is owned by SessionViewModel; navigation only observes it.
    val checkingSession = sessionUiState.isCheckingSession
    val loggedInUserName = sessionUiState.session?.name ?: "User"
    val loggedInUserEmail = sessionUiState.session?.email.orEmpty()
    val loggedInUserRole = sessionUiState.session?.role.orEmpty()

    // Admin screen state is owned by AdminViewModel; navigation only exposes read-only values.
    val adminInstructors = adminUiState.instructors
    val adminLoading = adminUiState.isLoading
    val adminMessage = adminUiState.message.orEmpty()
    val creatingInstructor = adminUiState.isCreatingInstructor
    val adminStudents = adminUiState.students
    val adminStudentsLoading = adminUiState.isLoading
    val adminStudentsMessage = adminUiState.message.orEmpty()
    val adminStudentSearch = adminUiState.search

    // Instructor feature data is observed directly from InstructorViewModel.
    val instructorCourses = instructorUiState.courses
    val instructorCoursesCount = instructorCourses.size
    val instructorPublishedQuizzesCount = instructorUiState.publishedQuizzesCount
    val instructorQuizzes = instructorUiState.quizzes
    val instructorQuestions = instructorUiState.questions
    val loadingInstructorQuestions = instructorUiState.isLoading && instructorQuestions.isEmpty()
    val courseProgress = instructorUiState.courseProgress
    val progressError = instructorUiState.message.orEmpty()
    val instructorResults = instructorUiState.results
    val essaySubmissions = instructorUiState.essaySubmissions
    val loadingEssaySubmissions = instructorUiState.isLoading && essaySubmissions.isEmpty()
    val essayAnswers = instructorUiState.essayAnswers
    val loadingEssayAnswers = instructorUiState.isLoading && essayAnswers.isEmpty()
    val loading = instructorUiState.isLoading

    val adminCourses = adminUiState.courses
    val adminCourseUpdatingId = adminUiState.updatingCourseId
    val selectedAdminCourseDetails = adminUiState.selectedCourseDetails
    val adminCourseDetailsLoading = adminUiState.isLoading
    val adminCoursesLoading = adminUiState.isLoading
    val adminCoursesMessage = adminUiState.message.orEmpty()
    val adminDashboardStats = adminUiState.dashboardStats
    val adminDashboardLoading = adminUiState.isLoading
    val adminDashboardMessage = adminUiState.message.orEmpty()
    val adminRecentActivities = adminUiState.recentActivities

    LaunchedEffect(adminUiState.message) {
        adminUiState.message?.let { message ->
            Toast.makeText(context, message, Toast.LENGTH_LONG).show()
            adminViewModel.clearMessage()
        }
    }


    LaunchedEffect(instructorUiState.message) {
        instructorUiState.message?.let { message ->
            Toast.makeText(context, message, Toast.LENGTH_LONG).show()
            instructorViewModel.clearMessage()
        }
    }

    LaunchedEffect(instructorUiState.quizCreated) {
        if (instructorUiState.quizCreated) {
            currentScreen = AppScreen.InstructorQuizzes
            Toast.makeText(context, context.getString(R.string.quiz_created_successfully), Toast.LENGTH_SHORT).show()
            instructorViewModel.consumeQuizCreated()
        }
    }

    LaunchedEffect(instructorUiState.courseCreated) {
        if (instructorUiState.courseCreated) {
            currentScreen = AppScreen.InstructorHome
            Toast.makeText(context, context.getString(R.string.course_created_successfully), Toast.LENGTH_SHORT).show()
            instructorViewModel.consumeCourseCreated()
        }
    }

    fun logout() {
        sessionViewModel.logout()
    }

    LaunchedEffect(sessionUiState.logoutCompleted) {
        if (sessionUiState.logoutCompleted) {
            adminViewModel.resetForLogout()
            instructorViewModel.resetForLogout()
            quizAttemptViewModel.resetForLogout()
            previousScreen = AppScreen.Welcome
            currentScreen = AppScreen.Welcome
            Toast.makeText(context, context.getString(R.string.logged_out_successfully), Toast.LENGTH_SHORT).show()
            sessionViewModel.onLogoutResultHandled()
        }
    }

    LaunchedEffect(sessionUiState.errorMessage) {
        sessionUiState.errorMessage?.let { message ->
            Toast.makeText(context, context.getString(R.string.session_error, message), Toast.LENGTH_LONG).show()
            sessionViewModel.onLogoutResultHandled()
        }
    }

    // =====================================
    // Admin functions
    // =====================================

    fun loadAdminInstructors() {
        adminViewModel.loadInstructors()
    }


    fun loadAdminDashboard() {
        adminViewModel.loadDashboard()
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
        adminViewModel.createInstructor(
            fullName = fullName,
            email = email,
            password = password,
            college = college,
            department = department,
            specialization = specialization,
            academicDegree = academicDegree,
            phoneNumber = phoneNumber
        ) {
            Toast.makeText(context, it, Toast.LENGTH_LONG).show()
            currentScreen = AppScreen.AdminHome
            adminViewModel.loadInstructors()
        }
    }

    fun toggleInstructorStatus(
        instructorId: Int,
        isActive: Boolean
    ) {
        adminViewModel.setInstructorActive(instructorId, isActive)
    }

    fun loadAdminStudents(search: String = adminStudentSearch) {
        adminViewModel.loadStudents(search)
    }

    fun loadAdminCourses() {
        adminViewModel.loadCourses()
    }

    fun toggleAdminCourseStatus(
        courseId: Int,
        isActive: Boolean
    ) {
        adminViewModel.setCourseActive(courseId, isActive)
    }

    fun loadAdminCourseDetails(courseId: Int) {
        adminViewModel.loadCourseDetails(courseId)
    }

    fun toggleStudentStatus(
        studentId: Int,
        isActive: Boolean
    ) {
        adminViewModel.setStudentActive(studentId, isActive)
    }

    // =====================================
    // Student functions
    // =====================================

    fun loadQuizzesTaken() {
        studentLearningViewModel.loadQuizzesTaken()
    }

    fun loadStudentQuizzes() {
        studentLearningViewModel.loadQuizzes()
    }

    fun loadStudentResults() {
        studentLearningViewModel.loadResults()
    }

    // =====================================
    // Instructor functions
    // =====================================

    fun loadInstructorHomeStats() { instructorViewModel.loadDashboard() }

    fun loadInstructorCourses() { instructorViewModel.loadCourses() }

    fun loadInstructorResults() { instructorViewModel.loadResults() }

    fun loadCourseProgress(courseId: Int) { instructorViewModel.loadCourseProgress(courseId) }

    fun loadInstructorQuizzes(courseId: Int) { instructorViewModel.loadCourseQuizzes(courseId) }

    fun loadEssaySubmissions(quizId: Int) { instructorViewModel.loadEssaySubmissions(quizId) }

    fun loadEssayAnswers(attemptId: Int) { instructorViewModel.loadEssayAnswers(attemptId) }


    fun saveEssayGrade(answer: EssayAnswerDetailDto, points: Double) {
        instructorViewModel.gradeEssay(answer, points)
    }


    fun publishQuiz(quizId: Int) { instructorViewModel.publishQuiz(quizId) }

    fun loadAllInstructorQuizzes() { instructorViewModel.loadQuizzes() }

    fun createQuiz(
        courseId: Int,
        title: String,
        description: String,
        durationMinutes: Int,
        allowMultipleAttempts: Boolean
    ) {
        instructorViewModel.clearMessage()
        instructorViewModel.createQuiz(
            courseId = courseId,
            title = title,
            description = description,
            durationMinutes = durationMinutes,
            allowMultipleAttempts = allowMultipleAttempts
        )
    }

    fun loadInstructorQuestions() {
        instructorViewModel.loadSelectedQuizQuestions()
    }



    fun loadQuiz(quiz: CourseQuiz, fromStudent: Boolean) {
        quizAttemptViewModel.startQuiz(quiz, fromStudent = fromStudent)
    }


    fun saveQuestion(
        questionText: String,
        questionType: String,
        points: Double,
        options: List<Pair<String, Boolean>>
    ) {
        instructorViewModel.saveQuestionForSelectedQuiz(questionText, questionType, points, options)
    }

    fun updateQuestion(
        questionId: Int,
        questionText: String,
        questionType: String,
        points: Double,
        options: List<Pair<String, Boolean>>
    ) {
        instructorViewModel.updateQuestionForSelectedQuiz(questionId, questionText, questionType, points, options)
    }

    fun reorderQuestions(questionIds: List<Int>) {
        instructorViewModel.reorderSelectedQuizQuestions(questionIds)
    }




    LaunchedEffect(quizAttemptUiState.attemptId, quizAttemptUiState.questions) {
        val attemptId = quizAttemptUiState.attemptId
        if (attemptId != null && quizAttemptUiState.questions.isNotEmpty()) {
            currentScreen = AppScreen.QuizTaking
        }
    }

    LaunchedEffect(quizAttemptUiState.result) {
        val result = quizAttemptUiState.result ?: return@LaunchedEffect
        currentScreen = AppScreen.QuizResult
    }

    LaunchedEffect(quizAttemptUiState.errorMessage) {
        quizAttemptUiState.errorMessage?.let { message ->
            Toast.makeText(context, message, Toast.LENGTH_LONG).show()
            quizAttemptViewModel.clearError()
        }
    }

    LaunchedEffect(registerUiState.successMessage, registerUiState.errorMessage) {
        registerUiState.successMessage?.let { message ->
            Toast.makeText(context, message, Toast.LENGTH_LONG).show()
            currentScreen = AppScreen.Login
            registerViewModel.onResultHandled()
        }
        registerUiState.errorMessage?.let { message ->
            Toast.makeText(context, message, Toast.LENGTH_LONG).show()
            registerViewModel.onResultHandled()
        }
    }

    LaunchedEffect(loginUiState.loggedInUser, loginUiState.loginError) {
        val user = loginUiState.loggedInUser
        if (user != null) {
            val role = user.role.trim().lowercase()
            sessionViewModel.setAuthenticatedUser(user.fullName, user.email, role)

            when (role) {
                "admin" -> {
                            currentScreen = AppScreen.AdminHome
                }
                "instructor" -> currentScreen = AppScreen.InstructorHome
                "student" -> {
                    currentScreen = AppScreen.StudentHome
                    studentCoursesViewModel.loadCourses()
                    loadQuizzesTaken()
                }
                else -> Toast.makeText(
                    context,
                    "Unknown account role: ${user.role}",
                    Toast.LENGTH_LONG
                ).show()
            }
            loginViewModel.onLoginResultHandled()
        } else if (loginUiState.loginError.isNotBlank()) {
            Toast.makeText(
                context,
                loginUiState.loginError,
                Toast.LENGTH_LONG
            ).show()
            loginViewModel.onLoginResultHandled()
        }
    }

    // =====================================
    // Restore saved session
    // =====================================

    LaunchedEffect(sessionUiState.session, sessionUiState.isCheckingSession) {
        if (!sessionUiState.isCheckingSession) {
            val session = sessionUiState.session

            if (session == null) {
                currentScreen = AppScreen.Welcome
            } else {
                when (session.role) {
                    "admin" -> currentScreen = AppScreen.AdminHome

                    "instructor" -> currentScreen = AppScreen.InstructorHome

                    "student" -> {
                        currentScreen = AppScreen.StudentHome
                        studentCoursesViewModel.loadCourses()
                        loadQuizzesTaken()
                    }

                    else -> {
                        sessionViewModel.logout()
                        currentScreen = AppScreen.Welcome
                    }
                }
            }

            sessionViewModel.markInitialNavigationReady()
        }
    }

    LaunchedEffect(currentScreen) {
        when (currentScreen) {
            AppScreen.InstructorHome -> {
                loadInstructorHomeStats()
            }

            AppScreen.AdminHome -> {
                loadAdminDashboard()
                loadAdminInstructors()
            }

            AppScreen.AdminActivities -> {
                loadAdminDashboard()
            }

            else -> Unit
        }
    }


    if (checkingSession) {
        Text(stringResource(R.string.loading))
    } else if (
        sessionUiState.session != null &&
        currentScreen == AppScreen.Welcome
    ) {
        Text(stringResource(R.string.loading))
    } else {
        when (currentScreen) {

            AppScreen.Welcome -> WelcomeScreen(
                onGetStartedClick = {
                    currentScreen = AppScreen.Login
                }
            )

            AppScreen.Login -> LoginScreen(
                email = loginUiState.email,
                password = loginUiState.password,
                onEmailChange = loginViewModel::updateEmail,
                onPasswordChange = loginViewModel::updatePassword,
                onLoginClick = {
                    loginViewModel.login()
                },
                onRegisterClick = {
                    currentScreen = AppScreen.Register
                },
                onBackClick = {
                    currentScreen = AppScreen.Welcome
                }
            )


            AppScreen.Register -> RegisterScreen(
                fullName = registerUiState.fullName,
                email = registerUiState.email,
                password = registerUiState.password,
                age = registerUiState.age,
                academicYear = registerUiState.academicYear,
                college = registerUiState.college,
                department = registerUiState.department,
                specialization = registerUiState.specialization,
                phoneNumber = registerUiState.phoneNumber,
                onFullNameChange = registerViewModel::updateFullName,
                onEmailChange = registerViewModel::updateEmail,
                onPasswordChange = registerViewModel::updatePassword,
                onAgeChange = registerViewModel::updateAge,
                onAcademicYearChange = registerViewModel::updateAcademicYear,
                onCollegeChange = registerViewModel::updateCollege,
                onDepartmentChange = registerViewModel::updateDepartment,
                onSpecializationChange = registerViewModel::updateSpecialization,
                onPhoneNumberChange = registerViewModel::updatePhoneNumber,
                onRegisterClick = {
                    registerViewModel.register()
                },
                onLoginClick = { currentScreen = AppScreen.Login },
                onBackClick = { currentScreen = AppScreen.Login }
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
                            studentCoursesViewModel.loadCourses()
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
                dashboardLoading = adminDashboardLoading,
                dashboardMessage = adminDashboardMessage,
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
                selectedReportType = adminUiState.selectedReportType,
                isExporting = adminUiState.isExportingReport,
                onBeginExport = adminViewModel::beginReportExport,
                onFinishExport = adminViewModel::finishReportExport,
                onReportTypeChange = adminViewModel::updateSelectedReportType,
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
                    adminViewModel.loadStudents(newValue)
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
                searchQuery = adminUiState.activitySearchQuery,
                selectedRole = adminUiState.activityRoleFilter,
                roles = adminUiState.activityRoles,
                filteredActivities = adminUiState.filteredActivities,
                onSearchChange = adminViewModel::updateActivitySearch,
                onRoleChange = adminViewModel::updateActivityRole,
                onClearFilters = adminViewModel::clearActivityFilters,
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
                fullName = adminUiState.instructorDraftFullName,
                email = adminUiState.instructorDraftEmail,
                password = adminUiState.instructorDraftPassword,
                college = adminUiState.instructorDraftCollege,
                department = adminUiState.instructorDraftDepartment,
                specialization = adminUiState.instructorDraftSpecialization,
                academicDegree = adminUiState.instructorDraftAcademicDegree,
                phoneNumber = adminUiState.instructorDraftPhoneNumber,
                onFieldChange = adminViewModel::updateInstructorDraft,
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
                    studentCoursesViewModel.loadCourses()
                },
                coursesCount = studentCoursesUiState.courses.size,
                quizzesTakenCount = studentLearningUiState.quizzesTakenCount,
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
                results = studentLearningUiState.results,
                loading = studentLearningUiState.isLoadingResults,
                selectedFilter = studentLearningUiState.selectedResultsFilter,
                onFilterChange = studentLearningViewModel::updateResultsFilter,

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
                    studentCoursesViewModel.loadCourses()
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
                courses = studentCoursesUiState.courses,
                availableCourses = studentCoursesUiState.availableCourses,
                isLoading = studentCoursesUiState.isLoading,
                message = studentCoursesUiState.message,
                joinCode = studentCoursesUiState.joinCodeDraft,
                onJoinCodeChange = studentCoursesViewModel::updateJoinCodeDraft,
                onJoinCourse = { code -> studentCoursesViewModel.joinCourse(code) },
                onCourseClick = { courseId ->
                    studentCoursesViewModel.loadCourseDetails(courseId)
                },
                onBackClick = { currentScreen = AppScreen.StudentHome },
                onHomeClick = { currentScreen = AppScreen.StudentHome },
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
                quizzes = studentLearningUiState.quizzes,
                isLoading = studentLearningUiState.isLoadingQuizzes,
                onQuizClick = { quiz ->
                    loadQuiz(
                        CourseQuiz(
                            id = quiz.QuizId,
                            title = quiz.Title,
                            description = quiz.Description,
                            durationMinutes = quiz.DurationMinutes
                        ),
                        fromStudent = true
                    )
                },
                onBackClick = {
                    currentScreen = AppScreen.StudentHome
                }
            )

            AppScreen.CourseDetails -> {
                val course = studentCoursesUiState.selectedCourse

                if (course != null) {
                    CourseDetailsScreen(
                        courseName = course.CourseName,
                        instructorName = course.InstructorName,
                        createdAt = course.CreatedAt,
                        onBackClick = {
                            currentScreen = AppScreen.StudentCourses
                        },
                        onQuizzesClick = {
                            studentCoursesViewModel.loadCourseQuizzes(course.CourseId)
                        }
                    )
                }
            }

            AppScreen.StudentProgress -> StudentProgressScreen(
                results = studentLearningUiState.results,
                loading = studentLearningUiState.isLoadingResults,
                onBackClick = {
                    currentScreen = AppScreen.StudentHome
                },
                onRefresh = {
                    loadStudentResults()
                }
            )

            AppScreen.CourseQuizzes -> {
                val course = studentCoursesUiState.selectedCourse

                if (course != null) {
                    CourseQuizzesScreen(
                        courseName = course.CourseName,
                        quizzes = studentCoursesUiState.courseQuizzes.map {
                            CourseQuiz(it.QuizId, it.Title, it.Description, it.DurationMinutes)
                        },
                        isLoading = studentCoursesUiState.isLoadingCourseQuizzes,
                        onQuizClick = { quizId ->
                            val quiz = studentCoursesUiState.courseQuizzes.firstOrNull {
                                it.QuizId == quizId
                            }?.let { CourseQuiz(it.QuizId, it.Title, it.Description, it.DurationMinutes) }

                            if (quiz != null) {
                                loadQuiz(quiz, fromStudent = false)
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
                    currentScreen = AppScreen.CreateCourse
                },
                onCourseClick = { course ->
                    instructorViewModel.selectCourse(course)

                    if (isSelectingCourseForQuiz) {
                        instructorViewModel.setSelectingCourseForQuiz(false)
                        currentScreen = AppScreen.CreateQuiz
                    } else {
                        currentScreen = AppScreen.InstructorCourseDetails
                    }
                },
                onCourseProgressClick = { course ->
                    instructorViewModel.selectCourse(course)
                    currentScreen = AppScreen.InstructorProgress
                    loadCourseProgress(course.CourseId)
                },
                onBackClick = {
                    if (isSelectingCourseForQuiz) {
                        instructorViewModel.setSelectingCourseForQuiz(false)
                    }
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
                    searchQuery = instructorUiState.progressSearchQuery,
                    selectedFilter = instructorUiState.progressStudentFilter,
                    filteredStudents = instructorUiState.filteredProgressStudents,
                    onSearchQueryChange = instructorViewModel::updateProgressSearchQuery,
                    onFilterChange = instructorViewModel::updateProgressStudentFilter,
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
                } ?: Text(stringResource(R.string.no_course_selected))
            }

            AppScreen.InstructorCourseQuizzes -> {
                selectedInstructorCourse?.let { course ->
                    InstructorCourseQuizzesScreen(
                        courseName = course.CourseName,
                        quizzes = instructorQuizzes,
                        isLoading = loading,
                        onCreateQuiz = {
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
                } ?: Text(stringResource(R.string.no_course_selected))
            }


            AppScreen.InstructorQuizzes -> {
                InstructorQuizzesScreen(
                    quizzes = instructorQuizzes,
                    locallyPublishedQuizIds = instructorUiState.locallyPublishedQuizIds,
                    isLoading = loading,

                    onBackClick = {
                        currentScreen = AppScreen.InstructorHome
                    },

                    onAddQuizClick = {
                        instructorViewModel.setSelectingCourseForQuiz(true)
                        currentScreen = AppScreen.InstructorCourses
                        loadInstructorCourses()
                    },

                    onPublishQuiz = { quizId ->
                        publishQuiz(quizId)
                    },

                    onQuizClick = { quiz ->
                        instructorViewModel.selectQuiz(CourseQuiz(
                            id = quiz.QuizId,
                            title = quiz.Title,
                            description = quiz.Description ?: "",
                            durationMinutes = quiz.DurationMinutes
                        ))

                        instructorViewModel.clearEssaySubmissions()
                        currentScreen = AppScreen.InstructorEssaySubmissions
                        loadEssaySubmissions(quiz.QuizId)
                    },
                    onDeleteQuiz = { quizId ->
                        instructorViewModel.deleteQuiz(quizId)
                    },
                    onManageQuestionsClick = { quiz ->
                        instructorViewModel.selectQuiz(CourseQuiz(
                            id = quiz.QuizId,
                            title = quiz.Title,
                            description = quiz.Description ?: "",
                            durationMinutes = quiz.DurationMinutes
                        ))

                        instructorViewModel.clearMessage()
                        instructorViewModel.clearQuestions()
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
                    isLoading = instructorUiState.isLoading,
                    message = instructorUiState.message.orEmpty(),
                    onBackClick = {
                        currentScreen = AppScreen.InstructorQuizzes
                    },
                    onRefreshQuestions = {
                        loadInstructorQuestions()
                    },
                    onDeleteQuestion = { questionId ->
                        val quizId = selectedQuiz?.id
                        if (quizId == null) {
                            instructorViewModel.showMessage("No quiz selected")
                        } else {
                            instructorViewModel.clearMessage()
                            instructorViewModel.deleteQuestion(questionId, quizId)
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
                    editingQuestionId = instructorUiState.editingQuestionId,
                    questionText = instructorUiState.questionDraftText,
                    points = instructorUiState.questionDraftPoints,
                    questionType = instructorUiState.questionDraftType,
                    options = instructorUiState.questionDraftOptions,
                    orderedQuestionIds = instructorUiState.orderedQuestionIds,
                    onBeginNewQuestion = { instructorViewModel.beginNewQuestion() },
                    onBeginEditQuestion = { rows -> instructorViewModel.beginEditQuestion(rows) },
                    onQuestionTextChange = { instructorViewModel.updateQuestionDraftText(it) },
                    onPointsChange = { instructorViewModel.updateQuestionDraftPoints(it) },
                    onQuestionTypeChange = { instructorViewModel.updateQuestionDraftType(it) },
                    onOptionsChange = { instructorViewModel.updateQuestionDraftOptions(it) },
                    onClearQuestionDraft = { instructorViewModel.clearQuestionDraft() },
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
                    errorMessage = instructorUiState.message.orEmpty(),
                    onSubmissionClick = { submission ->
                        instructorViewModel.selectEssaySubmission(submission)
                        instructorViewModel.clearEssayAnswers()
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
                    isSaving = instructorUiState.isSaving,
                    gradeDrafts = instructorUiState.essayGradeDrafts,
                    onGradeDraftChange = { questionId, value ->
                        instructorViewModel.updateEssayGradeDraft(questionId, value)
                    },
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
                isLoading = instructorUiState.isLoading,
                message = instructorUiState.message.orEmpty(),
                courseName = instructorUiState.courseDraftName,
                joinCode = instructorUiState.courseDraftJoinCode,
                onCourseNameChange = instructorViewModel::updateCourseDraftName,
                onJoinCodeChange = instructorViewModel::updateCourseDraftJoinCode,
                onCreateCourse = { courseName, joinCode ->
                    instructorViewModel.createCourse(courseName, joinCode)
                },
                onBackClick = {
                    instructorViewModel.clearMessage()
                    currentScreen = AppScreen.InstructorHome
                }
            )

            AppScreen.CreateQuiz -> {
                selectedInstructorCourse?.let { course ->
                    CreateQuizScreen(
                        courseName = course.CourseName,
                        isLoading = loading,
                        message = instructorUiState.message,
                        title = instructorUiState.quizDraftTitle,
                        description = instructorUiState.quizDraftDescription,
                        duration = instructorUiState.quizDraftDuration,
                        allowMultipleAttempts = instructorUiState.quizDraftAllowMultipleAttempts,
                        onTitleChange = instructorViewModel::updateQuizDraftTitle,
                        onDescriptionChange = instructorViewModel::updateQuizDraftDescription,
                        onDurationChange = instructorViewModel::updateQuizDraftDuration,
                        onAllowMultipleAttemptsChange = instructorViewModel::updateQuizDraftAllowMultipleAttempts,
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
                } ?: Text(stringResource(R.string.no_course_selected))
            }

            // =====================================
            // Quiz taking and result
            // =====================================

            AppScreen.QuizTaking -> {
                val quiz = quizAttemptUiState.selectedQuiz

                if (quiz != null) {
                    QuizTakingScreen(
                        quizTitle = quiz.title,
                        state = quizAttemptUiState,
                        onSelectOption = quizAttemptViewModel::selectOption,
                        onTextAnswerChange = quizAttemptViewModel::updateTextAnswer,
                        onQuestionChange = quizAttemptViewModel::moveToQuestion,
                        onSubmit = quizAttemptViewModel::submitCurrentQuiz,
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
                    quizTitle = quizAttemptUiState.selectedQuiz?.title ?: "Quiz",
                    score = if (quizAttemptUiState.result?.status.equals("Pending", ignoreCase = true)) 0.0 else quizAttemptUiState.result?.score ?: 0.0,
                    totalPoints = if (quizAttemptUiState.result?.status.equals("Pending", ignoreCase = true)) 0.0 else quizAttemptUiState.result?.totalPoints ?: 0.0,
                    passed = if (quizAttemptUiState.result?.status.equals("Pending", ignoreCase = true)) false else quizAttemptUiState.result?.passed ?: false,
                    status = quizAttemptUiState.result?.status?.trim() ?: "Failed",
                    attemptsRemaining = quizAttemptUiState.result?.attemptsRemaining ?: 0,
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
                            studentCoursesViewModel.loadCourses()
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
