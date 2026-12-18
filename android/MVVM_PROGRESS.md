# QuizMaster MVVM migration progress

This package contains the Android project source, Gradle wrapper/configuration, resources, and test source folders.

## Latest migration in this version
- Admin API operations are routed through `AdminRepository` and `AdminViewModel` from `AppNavigation`.
- Admin screen actions now delegate to the ViewModel for instructors, students, courses, dashboard, course details, status changes, and instructor creation.
- Admin UI state is collected from `AdminViewModel` and supplied to the existing screens while preserving their current UI contracts.

## Existing MVVM work retained
- Login, registration, session/logout, settings, student courses/learning, instructor feature state/repository/viewmodel, and quiz attempt layers from the previous progress package.

## Build verification
- ZIP integrity and Kotlin source parsing checks were run in this environment.
- A full Android Gradle compile was not confirmed because the required Gradle 9.6.0 distribution was not available locally and network download is unavailable.
- Configure the Android SDK in Android Studio and run `./gradlew :app:assembleDebug` to perform the full build on a machine with the required Gradle distribution and Android SDK.

## Latest migration in v9
- Added `InstructorViewModel` to `AppNavigation` and collected its `StateFlow`.
- Routed instructor dashboard, course list, result list, course progress, course quiz list, essay submissions/answers, essay grading, quiz publishing, quiz list, question loading, question creation/update, and question reordering through `InstructorViewModel` / `InstructorRepository`.
- Added quiz creation to `InstructorRepository` and `InstructorViewModel`; navigation reacts to the ViewModel's one-shot `quizCreated` state.
- Existing instructor screen composables and their callback contracts were preserved.

## Remaining migration work
- Student course discovery/join and course details/quizzes still contain direct API orchestration in `AppNavigation`.
- Instructor course creation and some remaining instructor flows still need repository/ViewModel integration.
- `AppNavigation` still contains legacy screen state and navigation coordination; it has not yet been fully reduced to a navigation-only host.
- Full Android Gradle compilation remains unverified in this environment.

## Latest migration in v10
- Extended `StudentCoursesRepository` with course-details and course-quizzes endpoints.
- Extended `StudentCoursesUiState` with selected course, course quiz DTOs, loading flags, and load-completion state.
- Moved student course details and course quiz fetching/mapping out of `AppNavigation` and into `StudentCoursesViewModel`.
- Removed the corresponding direct API orchestration and legacy local course/details/quizzes state from `AppNavigation`.
- Student navigation now reacts to ViewModel state; existing `CourseDetailsScreen` and `CourseQuizzesScreen` UI contracts remain unchanged.
- Student dashboard course count now comes from `StudentCoursesUiState`.

## Verification in v10
- All Kotlin source files were passed through the local Kotlin compiler front-end; no parser/syntax diagnostics were emitted. Full compilation is not established because Android/Compose/Retrofit dependencies are not configured in this environment.
- ZIP integrity is checked after packaging.

## Latest migration in v11
- Moved instructor course creation API access from `AppNavigation` into `InstructorRepository` and `InstructorViewModel`.
- Added a one-shot `courseCreated` state event and consumption method, matching the existing quiz-creation event pattern.
- Updated the existing `CreateCourseScreen` host to render loading/message state from `InstructorUiState`, forward the submitted course name/join code to the ViewModel, and navigate on the ViewModel success event.
- Removed the direct `api.createCourse` call and coroutine orchestration from the Create Course branch in `AppNavigation`; the existing screen UI and callback contract are preserved.

## Verification in v11
- Source-level inspection confirms the Create Course navigation branch no longer performs API/repository work directly.
- ZIP integrity is checked after packaging. Full Android Gradle compilation remains unverified in this environment.

## Latest migration in v12
- Removed the remaining direct `api.deleteQuestion` request and coroutine orchestration from the Instructor Quiz Questions screen host.
- Routed question deletion through the existing `InstructorViewModel.deleteQuestion(questionId, quizId)` and `InstructorRepository.deleteQuestion` path; successful deletion refreshes the selected quiz's questions through the ViewModel.
- The question editor loading indicator now reads from `InstructorUiState.isLoading` rather than a separate navigation-owned loading flag.
- Existing `InstructorQuizQuestionsScreen` callback contract and visible screen layout remain unchanged.

## Verification in v12
- Confirmed by source search that `AppNavigation.kt` no longer contains direct `api.*` calls.
- ZIP integrity checked after packaging. Full Android Gradle compilation remains unverified because the Gradle 9.6.0 distribution is unavailable in this environment.
- Follow-up cleanup: removed the now-unused Retrofit service instance, coroutine scope/import, and obsolete navigation-owned question-saving flag after the final direct API call was migrated.

## Latest migration in v13
- Fixed essay grading orchestration in `InstructorViewModel`: after a successful grade request, the ViewModel now refreshes both the selected attempt's essay answers and the related quiz's submission list.
- The refresh requests run only after the grade request succeeds, avoiding the previous race where `AppNavigation` launched a submissions refresh immediately alongside the grading request.
- Connected `InstructorEssayGradingScreen.isSaving` to `InstructorUiState.isSaving`, so the existing saving indicator reflects the actual grading operation; removed the unused navigation-local `savingEssayGrade` flag.
- Preserved the existing Repository API, DTOs, screen layout, and callback contract. The ViewModel uses the quiz ID already present on `EssayAnswerDetailDto`, so no extra navigation state or API contract was introduced.

## Verification in v13
- Source search confirms there are no direct Retrofit service/API calls in the UI/navigation layer.
- Confirmed the obsolete `savingEssayGrade` state is no longer referenced.
- ZIP integrity is checked after packaging. Full Android Gradle compilation remains unverified because Gradle 9.6.0 and the Android build environment are not available locally.


## Latest settings and localization work (v14)
- Hardened settings value handling in `SettingsViewModel`: legacy theme labels are normalized to `System Default`, `Light`, or `Dark`, and language labels/codes are normalized to `English` or `العربية` before persistence and rendering.
- Kept theme and language persistence in `SettingsRepository` / `TokenManager`; the selected theme continues to drive `QuizMasterTheme`, and the selected language continues to drive Android application locales.
- Added Android app locale configuration for English (`en`) and Arabic (`ar`) and retained `android:supportsRtl=true`, allowing Android 13+ app-language settings to recognize both supported locales and Arabic layout direction.
- Updated `QuizMasterTheme` to synchronize status-bar and navigation-bar colors/icon contrast with the selected light/dark color scheme.
- Localized the settings screen's headings, descriptions, account/logout confirmation, and navigation labels through string resources. Added matching English and Arabic entries.

## Verification in v14
- Both `values/strings.xml` and `values-ar/strings.xml` parse as valid XML and contain the same 234 string keys; no locale keys are missing on either side.
- Verified the manifest points to the two-locale configuration and RTL support remains enabled.
- Static source inspection confirms theme values are normalized consistently and the locale selection maps Arabic to `ar` and English to `en`.
- Android runtime switching and full Gradle compilation cannot be executed in this environment; validate on an emulator/device by switching all three theme options and both languages, then relaunching the app.

## Latest localization and settings hardening (v15)
- Serialized theme/language persistence writes in `SettingsViewModel` with a coroutine `Mutex`, preventing overlapping DataStore edits from racing when the user changes settings quickly.
- Localized the remaining visible hardcoded English labels in the question-management screen, student-results filters/navigation, admin-student search, account/logout UI, and repeated student/instructor/admin navigation labels by routing them through the existing English/Arabic string resources.
- Localized static navigation/session messages in `AppNavigation` (loading, missing selected course, successful quiz/course creation, logout, and session error prefix).
- Added matching English and Arabic resources for the newly localized labels and messages.
- Corrected Arabic format specifiers for duration and essay grading: duration uses an integer formatter matching the `Int` DTO, while maximum/earned essay points use floating-point formatters matching their `Double` DTO fields. This avoids locale-specific `IllegalFormatConversionException` failures.

## Verification in v15
- All Android resource XML files parse successfully.
- English and Arabic resources contain 263 matching string keys with no duplicates; all referenced `R.string` keys resolve.
- Checked format placeholders across both locales; no remaining placeholder/type mismatches.
- Source search confirms no direct Retrofit API calls remain in `AppNavigation` and no remaining user-facing alphabetic `Text("...")` literals remain in screen/navigation composables (glyphs, numeric placeholders, and report branding are intentionally literal).
- A full Android Gradle build and on-device/emulator interaction test are still not available in this environment. Theme and locale runtime behavior therefore remains unverified on a real Android runtime; the code paths and resource configuration were statically inspected.

## Latest theme/localization hardening (v16)
- Fixed a theme inheritance defect in `LoginScreen`, `RegisterScreen`, and `WelcomeScreen`: these entry/auth screens previously wrapped themselves in a hard-coded light Material color scheme, so selecting Dark Mode did not affect them.
- The three screens now derive their color schemes from the app's active `MaterialTheme.colorScheme`, retaining the existing blue brand accent while inheriting the selected light/dark background, surface, foreground, outline, and surface-variant colors.
- Updated the login/registration text-field containers, outlines, back-button surfaces, welcome decorations, and registration disabled-field colors to use theme semantic colors instead of fixed light surfaces.
- Kept white text only where it is intentionally displayed on the branded blue logo/buttons; preserved the dark navy-to-blue brand gradient for logo contrast in both themes.
- Reused the app's existing `Typography` value in these nested theme wrappers rather than trying to invoke it as a function.
- Localized the remaining registration headings/actions (including the student-account heading, profile subtitle, and account-information section) using matching English and Arabic string resources.

## Verification in v16
- Parsed all 13 Android XML files successfully.
- English and Arabic resources each contain 266 unique string keys; their key sets match exactly.
- Checked all `R.string` references in Kotlin sources: 221 referenced keys, no missing resources.
- Static checks confirm the three entry/auth screens inherit the app color scheme and no longer force `lightColorScheme`.
- Ran the Kotlin compiler front-end against the three modified screen files; no syntax or non-unresolved diagnostics were emitted. Full compilation cannot be established because the Android/Compose dependencies are not present in this isolated check.
- Attempted `./gradlew :app:compileDebugKotlin --offline`; Gradle attempted to obtain Gradle 9.6.0 and failed because the distribution is not cached and network DNS is unavailable. No successful Android build or emulator test is claimed.
- A broader literal scan still finds approximately 100 direct English UI string literals across other screens (excluding brand/export labels). Full application-wide Arabic localization is therefore still in progress and is not claimed complete.

## Latest localization work (v17)
- Completed localization of the Admin Create Instructor screen: header, introductory card, account and academic section headings, all field labels, and back accessibility description now resolve through Android string resources.
- Added matching English and Arabic translations for all 16 Create Instructor labels/messages.
- Preserved the existing form state, validation (required name/email/password), callback parameter order, and screen layout; no business logic or API behavior was changed.

## Verification in v17
- Parsed all Android XML resource files successfully.
- English and Arabic string resources contain 283 unique keys each, with identical key sets.
- Scanned Kotlin sources for `R.string` references: 238 referenced keys, no missing resource keys.
- Confirmed the Create Instructor screen no longer contains the migrated user-facing hardcoded labels.
- Re-inspected the settings path: `SettingsViewModel` persists normalized theme/language values; `MainActivity` maps Light/Dark/System Default into `QuizMasterTheme` and Arabic/English into `AppCompatDelegate` application locales. This is static source verification only; runtime switching remains untested without an Android emulator/device.
- Full Gradle build and emulator tests remain unverified because the required Gradle distribution/Android build environment is unavailable here.

## Latest page work (v18)
- Continued the English/Arabic UI pass on `AdminHomeScreen`: localized the administrator dashboard headings, platform statistics, reports area, recent-activity empty state, instructor-management labels, instructor statuses/actions, accessibility descriptions, and count/ID formats. Stable English section identifiers and API/domain values remain unchanged; only their displayed labels are localized.
- Continued the English/Arabic UI pass on `InstructorQuizQuestionsScreen`: localized question-management headings, empty states, form labels/help text, question-type display labels, action/accessibility labels, and question-number formatting. API values such as `MCQ`, `TrueFalse`, `Essay`, `True`, and `False` remain unchanged where they are used as domain identifiers or answer values.
- Added matching Arabic and English resources while reusing existing shared resource keys where available.

## Verification in v18
- Both locale XML files parse successfully and contain 350 unique, matching string keys; no duplicate keys remain.
- All 311 `R.string` references found across the Kotlin source resolve to a declared resource.
- Format placeholders in English and Arabic resources match.
- Full Android Gradle compilation and runtime UI checks are still not verified in this environment; light/dark theme and language switching were statically reviewed in the previous progress package but still require emulator/device testing.

## Additional admin pages localized (v19)
- Extended Arabic/English resource-backed UI text to `AdminStudentsScreen`, `AdminCoursesScreen`, and `AdminCourseDetailsScreen`.
- Covered page titles/descriptions, summary cards, search controls, loading/empty states, student and course information labels, account/course status labels and actions, and formatted IDs/counts/dates.
- Preserved IDs, backend DTO fields, status booleans, and other data/domain values; only presentation strings were localized.

## Verification in v19
- Both locale XML files parse successfully and now contain 414 unique, matching keys with no duplicate names.
- All 375 `R.string` references in the Android Kotlin source resolve.
- Full Android Gradle compilation and emulator/device interaction testing remain unverified in this environment.

## Continued application-wide Arabic/English localization (v20)
- Localized the remaining visible text in `StudentQuizzesScreen`, `CreateQuizScreen`, `InstructorQuizzesScreen`, `InstructorCoursesScreen`, `InstructorCourseDetailsScreen`, `InstructorHomeScreen`, `RegisterScreen`, and `StudentHomeScreen` using the existing Android string-resource mechanism.
- Localized the Reports Center presentation, report-type names/descriptions, record counts, empty states, export labels, and export error messages. Report types now store resource IDs so the selected report title is rendered in the active locale and the exported file receives the localized title.
- Localized the student results and progress presentation, including empty states, metrics, attempt labels, result statuses, progress feedback messages, and account navigation labels. Backend status values such as `Pending` remain unchanged for comparisons.
- Localized the administrator activity-log headings, summary labels, search/filter hints, empty state, and actions. Stable filter values and backend role/activity values remain unchanged for filtering.
- Preserved navigation callbacks, DTOs, repository/API behavior, quiz creation inputs, result calculations, and filter logic.

## Verification in v20
- All Android resource XML files parse successfully.
- English and Arabic resources contain 525 unique keys each with identical key sets and no duplicate names.
- All 488 `R.string` references in Kotlin source resolve to declared resources.
- Compared formatted placeholders across English/Arabic strings; no mismatches were found.
- Kotlin parser check on the 12 modified screen files reported no syntax/parse errors. This is not a substitute for Android/Compose compilation.
- Attempted `./gradlew :app:compileDebugKotlin --offline`; it could not run because Gradle 9.6.0 is not cached and the environment cannot resolve `services.gradle.org`. No successful build or emulator test is claimed.

## Continued Arabic/English localization (v21)
- Localized the remaining visible account-profile labels and role names in `AccountScreen`, including the page title, account type, field labels, navigation accessibility descriptions, and role display names. Role identifiers (`admin`, `instructor`, `student`) remain unchanged for navigation and authorization behavior.
- Localized the student course-discovery/enrollment page (`StudentCoursesScreen`): learning-space subtitle, join guidance, empty states, enrolled/available labels, instructor label, course action accessibility text, and new-course count. Course IDs and join-code behavior remain unchanged.
- Localized the instructor course-progress page (`InstructorProgressScreen`): progress status labels, filter-chip display labels, completion summary, search placeholder, empty state, and accessibility text. Filter values used by the existing filtering logic remain stable English identifiers and are not persisted or sent to the backend.
- Localized the instructor results page (`InstructorResultsScreen`): explanatory subtitle, submission totals, quiz-attempt description, loading state, and empty state. Date parsing patterns and UTC handling were not modified.
- Added 34 matching English/Arabic resource entries; no UI callbacks, API contracts, DTOs, calculations, or navigation behavior were changed.

## Verification in v21
- All Android XML resources parse successfully.
- `values/strings.xml` and `values-ar/strings.xml` each contain 578 unique keys with identical key sets and no duplicate names.
- All 542 `R.string` references resolve to declared resources.
- English/Arabic formatted placeholders match for every shared string resource.
- Kotlin compiler front-end was run against the four modified screen files. It reported unresolved Android/Compose symbols because this isolated invocation has no Android dependency classpath, but no Kotlin syntax/parser diagnostics were emitted.
- Full Android Gradle build and emulator/device runtime tests remain unverified; no successful build is claimed.

## Continued page localization and display-value cleanup (v22)
- Localized the quiz identifier shown in `InstructorQuizzesScreen` using a numbered resource, keeping the numeric quiz ID unchanged.
- Localized the elapsed-time label in `InstructorResultsScreen`; the existing duration calculation and date parsing remain untouched.
- Localized the question point labels in `InstructorQuizQuestionsScreen` and translated the displayed question-type names (`MCQ`, `TrueFalse`, `Essay`) while preserving the original API/domain identifiers and all comparisons.
- Added four matching English/Arabic string resources. No repository, ViewModel, API, DTO, validation, navigation, or business-rule behavior was changed in this batch.

## Verification in v22
- All Android resource XML files parse successfully.
- English and Arabic resources each contain 582 unique keys with identical key sets and no duplicate names.
- All 546 `R.string` references in Kotlin source resolve to declared resources.
- Full placeholder signatures match between English and Arabic resources.
- Full Android Gradle build and emulator/device runtime tests remain unverified; no successful build is claimed.

## Continued report and instructor-progress localization (v23)
- Completed localization of report row details for student, instructor, and course exports. The row field labels and Yes/No values now resolve from the active Android locale rather than remaining English in the preview and generated PDF/Excel content.
- Localized the overall/quiz report metric names and the unavailable-data label in both locales. Existing report selection, source DTO values, calculations, export formats, filenames, and share intents remain unchanged; only presentation text is localized.
- Localized the instructor progress header count (`Students Enrolled`) with a numbered resource, preserving the enrolled-student count.

## Verification in v23
- All Android XML resource files parse successfully.
- English and Arabic string resources each contain 597 unique keys with identical key sets and no duplicates.
- All 561 Kotlin `R.string` references resolve to declared resources.
- Checked formatted string placeholders between English and Arabic resources; signatures match.
- Isolated Kotlin compiler parsing of the two changed screens produced no parser/syntax diagnostics. Android/Compose symbols remain unresolved in this isolated invocation because the Android dependency classpath is unavailable.
- Attempted the Android Gradle compile task offline; Gradle 9.6.0 is not cached and the environment cannot resolve `services.gradle.org`, so no full build or emulator test is claimed.


## Continued Arabic/English localization (v24)
- Localized the enrolled-course count on `StudentCoursesScreen` using the existing `courses_count` resource, preserving the numeric count and enrollment data.
- Localized known administrator activity-log role labels (`admin`/`administrator`, `instructor`, `teacher`, `student`) in filter chips, the selected-role summary, and activity cards. Raw role identifiers remain unchanged for filtering and matching; unknown roles continue to display their original value.
- No repository, ViewModel, API, DTO, navigation, or business-rule behavior was changed.

- Also removed the hardcoded fallback display names (`Ahmed` and `Instructor`) from the student/instructor home screens. When no name is supplied, the existing localized Student/Instructor role resources are used for the greeting and avatar; real account names continue to display unchanged.

## Verification in v24
- All 12 Android resource XML files parse successfully.
- English and Arabic resources each contain 597 unique keys with identical key sets and no duplicates.
- All 561 Kotlin `R.string` references resolve; formatted placeholders match between locales.
- Modified-screen delimiter sanity checks passed and the ZIP archive passed `unzip -t`.
- Full Android Gradle compilation and emulator/device testing remain unverified; no successful build is claimed.


## PDF export localization and RTL rendering (v25)
- Replaced the remaining hardcoded English PDF report subtitle with the matching Android string resource in English and Arabic.
- Passed the localized subtitle into the PDF generation function and rendered it with Android `StaticLayout` using first-strong text direction, so Arabic subtitle shaping and RTL direction are handled by Android text layout instead of raw `Canvas.drawText`.
- Kept report titles, row data, export format, file naming, share intents, and report calculations unchanged.

## Verification in v25
- All Android resource XML files parse successfully.
- English and Arabic string resources each contain 598 unique keys with identical key sets and no duplicates.
- All 785 Kotlin `R.string` references resolve to declared resources.
- English/Arabic formatted placeholder signatures match.
- ZIP integrity check passed.
- Retried `./gradlew :app:compileDebugKotlin --offline`; the wrapper still attempted to fetch Gradle 9.6.0 and failed because `services.gradle.org` could not be resolved (`UnknownHostException`). Therefore a full Android/Compose compile and emulator run remain unverified.

## Full-screen architecture, localization, and theme audit (v26)
- Audited all 33 Compose screen source files for direct Retrofit/API access and repository/service calls. No `ApiHelper`, `getApiService`, `RetrofitClient`, `apiService.*`, or repository invocation was found in `ui/screens` or `ui/navigation`; data operations are routed through the feature repositories/ViewModels rather than being called directly from composables/navigation.
- Audited the complete screen set for remaining direct English UI text literals. The remaining matches are app branding (`QuizMaster`), the brand monogram (`Q`), a PDF brand heading, the brand footer/copyright, stable API/domain status values such as `Pending`, and dynamic values/identifiers. These are not user-facing untranslated labels; localized labels are resolved through Android string resources.
- Reviewed RTL-sensitive layout usage. The remaining directional alignment/arrangement calls use Compose logical `Start`/`End` APIs rather than absolute left/right positioning, so they follow the active layout direction.
- Reviewed theme usage across screens. No screen constructs a separate `lightColorScheme`/`darkColorScheme`; screens consume the app-provided `MaterialTheme.colorScheme`. Remaining explicit white colors are used as foregrounds on fixed branded/colored surfaces and contrast buttons, not as full-screen backgrounds.
- Rechecked the settings path: persisted theme/language values are observed by the activity, theme selection maps to Light/Dark/System Default, and locale selection maps to Arabic/English through Android application locales. Runtime switching still requires device/emulator verification.

## Verification in v26
- Parsed all 12 Android resource XML files successfully.
- English and Arabic resources each contain 598 unique keys with identical key sets and no duplicates.
- All 785 `R.string` references (562 distinct keys) resolve; no missing references.
- English/Arabic formatted placeholder signatures match for all shared string resources.
- Static source audit covered all 33 screen files; no direct API/repository calls were found in screens/navigation.
- This audit does not replace a full Gradle build or runtime test. Android compilation and Light/Dark/Arabic/English runtime checks remain unverified because the Gradle 9.6.0 distribution is unavailable in this environment.


## Architecture folder alignment (v27)
- Applied the requested package layout: `data` for repositories and data sources; `model` for app/domain data models; `ui/screens` for Compose screens; `ui/theme` for the project palette, typography, and Light/Dark theme; and `viewmodel` for both ViewModels and their corresponding UI state classes.
- Moved all nine `*UiState.kt` files from `model` into `viewmodel` and changed their package declarations. Updated source references/imports so ViewModels own and expose their UI state from the same architecture layer.
- Split `StudentCourse` and `AvailableCourse` data classes out of the former `StudentCoursesUiState.kt` into `model/StudentCourse.kt`, keeping them as data models while moving only the screen state to `viewmodel`.
- Centralized 41 screen-level accent color constants in `ui/theme/Color.kt`; screens now import the shared palette rather than defining their own top-level color constants. Existing hex values and screen appearance are preserved. The app's translated strings remain in Android's standard `res/values/strings.xml` and `res/values-ar/strings.xml` resource locations, not in the Kotlin theme package.
- API transport DTOs remain in `data/remote/ApiService.kt` because they describe backend payloads; they were not renamed or moved, preserving Retrofit serialization and backend contracts.

## Verification in v27
- Confirmed all nine UI state classes now declare package `com.example.quizmaster.viewmodel`; no `*UiState` class remains in `model`.
- Confirmed `StudentCourse` and `AvailableCourse` remain in `model`, and screen/ViewModel references point to the new file.
- Confirmed all 41 former top-level screen accent colors are centralized in `ui/theme/Color.kt`; no matching screen-level declarations remain.
- Full Android Gradle build and runtime testing remain unverified in this environment; no successful build is claimed.


## Session ownership and navigation-state cleanup (v28)
- Removed the duplicated authenticated-user name/email/role state from `AppNavigation`. The navigation host now derives these values directly from `SessionUiState`, so the session ViewModel is the single source of truth for the active account identity.
- Added `SessionViewModel.setAuthenticatedUser(...)` to publish the successfully authenticated user into the in-memory session immediately after login. This keeps login and restored-session flows consistent without changing token persistence or backend contracts.
- Removed the separate `checkingSession` mutable state from `AppNavigation`; the loading gate now observes `SessionUiState.isCheckingSession` directly.
- Logout continues to clear the persisted session through `SessionRepository`; the UI identity now clears automatically when `SessionUiState.session` becomes null.

## Verification in v28
- Confirmed `AppNavigation` no longer assigns or stores duplicate authenticated-user identity fields or a separate session-checking flag.
- Ran Kotlin compiler front-end parsing on the changed Kotlin files; no parser/syntax diagnostics were emitted. Unresolved Android/Compose/project symbols are expected in this isolated check because the Android dependency classpath is not available.
- Full Android Gradle compilation and emulator/device tests remain unverified; no successful build is claimed.

## Admin feature state ownership cleanup (v29)
- Removed the duplicated Admin screen state variables from `AppNavigation` (instructor/student/course lists, dashboard data, loading flags, selected course details, search text, and messages).
- `AppNavigation` now reads these values directly from `AdminUiState`; it no longer mirrors the ViewModel state through a broad `LaunchedEffect` that copied every field into local Compose state.
- Admin student search updates are sent to `AdminViewModel.loadStudents(search)`, keeping the search value in `AdminUiState` rather than maintaining a second navigation-owned copy.
- Added `AdminViewModel.resetForLogout()` and invoke it when logout completes, so admin feature state is cleared by its owner rather than by assigning to navigation-local copies.
- Existing screen callbacks, repository methods, request/response DTOs, backend endpoints, and navigation destinations are preserved.

## Verification in v29
- Static check confirms Admin screen values in `AppNavigation` are read-only projections of `AdminUiState`; no duplicate admin list/search/message/loading state assignments remain.
- Confirmed the admin state-mirroring `LaunchedEffect(adminUiState)` has been removed.
- ZIP integrity and Android resource consistency checks are run for this package.
- Full Android Gradle compilation remains unverified: Gradle wrapper could not download Gradle 9.6.0 because `services.gradle.org` DNS/network access is unavailable in this environment. No successful build or emulator run is claimed.


## Instructor feature state ownership cleanup (v30)
- Removed the duplicated instructor data/loading state mirrors from `AppNavigation`. Courses, course/quiz counts, quizzes, results, course progress, essay submissions/answers, questions, and their loading indicators are now derived directly from `InstructorUiState`.
- Replaced the broad `LaunchedEffect(instructorUiState)` state-copying block with a message-only effect; one-off toast delivery and `clearMessage()` behavior remain intact.
- Added `InstructorViewModel.clearQuestions()`, `clearEssaySubmissions()`, and `clearEssayAnswers()` so navigation requests collection resets through the state owner rather than assigning to local mirrored lists.
- Added `InstructorViewModel.resetForLogout()` and call it when the session logout completes, clearing instructor feature state alongside admin state.
- Kept navigation-only selections (selected course, selected quiz/submission, and the course-for-quiz flow flag) in `AppNavigation`; these represent transient routing context rather than repository-backed feature data. Existing screens, callbacks, endpoints, DTOs, and domain operations are preserved.

## Verification in v30
- Static checks confirm instructor data/list/loading values are read-only projections of `InstructorUiState`; the broad instructor state-mirroring effect and its assignments are removed.
- Confirmed collection clearing and logout reset are delegated to `InstructorViewModel`.
- Android resource XML parsing, English/Arabic string-key parity, `R.string` reference checks, and ZIP integrity are checked for this package.
- Full Android Gradle compilation and emulator/device runtime checks remain unverified if the Gradle distribution cannot be downloaded in this environment; no successful build is claimed.


## v31 – Quiz attempt state moved into QuizAttemptViewModel

- Extended `QuizAttemptUiState` to own the current question index, selected multiple-choice answers, essay text answers, remaining seconds, and submission state.
- Moved question navigation, answer updates, countdown timing, timeout submission, and manual submission orchestration into `QuizAttemptViewModel`.
- `startQuiz` now receives the quiz duration and starts the countdown after a valid attempt and its questions are loaded.
- Refactored `QuizTakingScreen` into a state-driven renderer. It receives `QuizAttemptUiState` and forwards answer/navigation/submit events to the ViewModel.
- `AppNavigation` now passes the attempt state and ViewModel callbacks directly; removed the duplicate questions/current-attempt local state and the redundant submit wrapper.
- Preserved the existing repository/API request and response models, question mapping, answer payload format, timeout behavior (including submitting the answers collected when time expires), and the screen's disabled Android Back behavior.
- Validation: ZIP integrity and resource/string checks are performed for this release. A successful Gradle build is not claimed unless the offline compile can complete.


## v32 – Quiz submission race-condition hardening
- Hardened `QuizAttemptViewModel.submitQuiz`: submission state is now claimed synchronously with `MutableStateFlow.compareAndSet` before launching the network coroutine. This prevents duplicate API submissions when manual submit and timeout submit happen almost simultaneously.
- `startQuiz` now checks for an active loading/submitting operation before cancelling the existing timer, avoiding cancellation of an in-progress attempt timer when a repeated start event arrives.
- Existing repository/API request models, answer mapping, timeout behavior, result handling, and UI callbacks remain unchanged.
- Validation: source-level checks and ZIP integrity performed; Gradle compilation remains unverified if the Gradle distribution cannot be downloaded in this environment.

## v33 – Student results filter state ownership
- Moved the selected results filter (`ALL`, `PASSED`, `FAILED`, `PENDING`) from `StudentResultsScreen`'s local Compose state into `StudentLearningUiState`.
- Added `StudentLearningViewModel.updateResultsFilter(...)` with an allowlist of the four existing filter identifiers; invalid values are ignored.
- `StudentResultsScreen` now receives the selected filter as state and forwards chip selections through `onFilterChange`. `AppNavigation` connects this callback to the existing student-learning ViewModel.
- Preserved the existing pass/pending classification, 50% pass threshold, counts, filtering behavior, labels, layout, and repository/API contracts.

## Verification in v33
- ZIP integrity and Android resource XML parsing are checked for this package.
- English/Arabic string-key parity and Kotlin `R.string` references are checked.
- Full Android Gradle compilation and emulator/device runtime checks remain unverified in this environment; no successful build is claimed.


## v34 – Instructor quiz publishing state ownership
- Removed the screen-local `locallyPublishedQuizIds` state from `InstructorQuizzesScreen`; the screen now renders publish status from `InstructorUiState`.
- Added `locallyPublishedQuizIds` to `InstructorUiState` and wired it from `AppNavigation`.
- Moved optimistic publish feedback into `InstructorViewModel.publishQuiz()`. Duplicate publish requests are ignored, and optimistic state is rolled back when the API returns an error or the request throws.
- Preserved the existing publish endpoint, quiz DTOs, immediate success feedback, quiz list refresh, and screen layout.

## Verification in v34
- Static checks confirm `InstructorQuizzesScreen` no longer owns publish state and `AppNavigation` passes the ViewModel-owned state.
- ZIP integrity, resource XML parsing, translation-key parity, and `R.string` reference checks are run for this package.
- Full Android Gradle compilation and emulator/device runtime checks remain unverified; no successful build is claimed.

## v35 – Instructor question editor state ownership
- Moved the question editor's feature state from `InstructorQuizQuestionsScreen` into `InstructorUiState`: edited question ID, draft text, points, question type, answer options, and ordered question IDs.
- Added `InstructorViewModel` actions to initialize a new draft, populate a draft from an existing question (including the existing True/False and Essay option rules), update each draft field, clear the draft, and update question ordering.
- `InstructorQuizQuestionsScreen` now renders the draft and forwards edits to the ViewModel. It retains only transient presentation state for showing the form and the delete-confirmation dialog.
- Question order is initialized from the loaded response and updated through the ViewModel when the user moves a question. The existing reorder API call and refresh behavior remain unchanged.
- Preserved the existing validation rules (nonblank question, finite positive points, MCQ option requirements, True/False correct-answer requirement, Essay option handling), payload construction, endpoints, DTOs, and UI layout.

## Verification in v35
- Static checks confirm the screen no longer owns the question draft or ordered-ID state, and `AppNavigation` binds those values/actions to `InstructorUiState` and `InstructorViewModel`.
- Resource XML parsing, English/Arabic string-key parity, `R.string` reference checks, and ZIP integrity are checked for this release.
- Gradle compilation was attempted, but the wrapper could not download Gradle 9.6.0 because `services.gradle.org` is unreachable (DNS/network failure). No successful build or emulator run is claimed.


## v36 — Instructor progress screen state ownership
- Moved the instructor progress student search query and selected status filter from `InstructorProgressScreen` into `InstructorUiState`.
- Added ViewModel handlers for search and the four supported filters (`All`, `Submitted`, `In Progress`, `Not Started`).
- Moved student filtering into the state-derived `filteredProgressStudents` result; preserved case-insensitive name matching and the existing `HasStarted` / `HasSubmitted` rules.
- Wired `AppNavigation` directly to the ViewModel callbacks. The screen now renders the supplied filtered list and forwards user input.
- Kept progress DTOs, repository calls, summary calculations, animation-only state, and API behavior unchanged.

## v37 — Essay grading drafts and admin activity filters moved to ViewModels
- Moved essay grading text drafts from per-row Compose `remember` state into `InstructorUiState`, keyed by question ID.
- Added `InstructorViewModel.updateEssayGradeDraft`; preserved comma-to-decimal normalization, numeric-character validation, maximum two decimal places, and the existing final grade validation in the screen.
- Essay answer loading initializes draft values from graded scores or retains unsubmitted drafts; successful grading clears the submitted draft, while failed grading leaves it available for correction. Clearing the essay-answer feature state also clears its drafts.
- Moved Admin activity-log search text and role selection into `AdminUiState`; the filtered activity list is now derived from state and updated through `AdminViewModel` actions.
- `InstructorEssayGradingScreen` and `AdminActivitiesScreen` now render supplied state and forward input events. Existing repository calls, DTOs, API contracts, role choices, filtering semantics, and layouts are preserved.

## Verification in v37
- Parsed all 13 Android XML resource files successfully.
- English and Arabic string resources each contain 598 keys with identical key sets.
- Checked 562 distinct `R.string` references; no missing keys were found.
- Static assertions confirm essay grade drafts and admin activity search/filter are no longer screen-owned Compose state.
- ZIP integrity check passed. Full Gradle compilation and emulator/device runtime checks are not claimed unless separately completed.

## v38 — Login and registration form state moved to ViewModels
- Extended `LoginUiState` with email and password values and added `LoginViewModel` update actions; login now reads the form values from state when submitted.
- Extended `RegisterUiState` with all registration fields and added dedicated `RegisterViewModel` update actions. Age and phone number continue to accept digits only, and the existing age validation, trimming rules, request DTO, repository call, and result handling are preserved.
- Refactored `LoginScreen` and `RegisterScreen` to render ViewModel-provided form values and forward edits. Password-visibility toggles remain local because they are transient presentation-only state.
- Wired both screens through `AppNavigation` to their respective ViewModels. Existing navigation, success/error messages, field requirements, and API contracts remain unchanged.

## v39 – Remaining feature-form and report-selection state ownership
- Moved instructor course-creation fields (course name and uppercase join code) into `InstructorUiState`, with dedicated `InstructorViewModel` update/clear actions. Successful creation clears the draft; failed requests retain the entered values.
- Moved instructor quiz-creation fields (title, description, numeric duration text, and multiple-attempt toggle) into `InstructorUiState`. Duration still accepts digits only and the existing positive-duration validation and `CreateQuizRequest` payload remain unchanged. Successful creation resets the draft.
- Moved Admin instructor-creation fields into `AdminUiState` and added a field-update action in `AdminViewModel`. A successful creation clears the form; failed requests retain the draft. Existing required fields, trimming, optional nullable fields, and request DTO mapping are preserved.
- Moved the Student course join-code draft into `StudentCoursesUiState`; uppercase normalization remains in the ViewModel, successful join clears the draft, and failed join retains it.
- Moved the selected report type from `ReportsScreen` local state into `AdminUiState` and added an allowlisted `AdminViewModel` update action. Report generation, row mapping, PDF/XLSX formats, and share intents are unchanged. The transient export-in-progress flag remains local to the screen.
- `AppNavigation` now binds all of these form/report fields to their feature ViewModels. No direct API or repository calls were added to Compose screens.

## v39 verification
- Static source checks confirm the four feature forms no longer own their business input fields via Compose `remember` and report selection is state-driven.
- The remaining screen-local `remember` state is presentation-only (password visibility, animation trigger, tab/dialog visibility, question editor modal/delete confirmation, and report export progress).
- All Android resource XML files, English/Arabic key parity, and `R.string` references are checked during packaging.
- A standalone `kotlinc` invocation cannot establish Android compilation because Android/Compose/AndroidX dependencies are not on its classpath; full Gradle build and emulator/device checks remain unverified.

## v40 — Navigation workflow context and request construction moved to feature ViewModels
- Moved instructor workflow context (selected course, selected quiz, selected essay submission, and whether the instructor is choosing a course for quiz creation) from `AppNavigation` local Compose state into `InstructorUiState` with explicit `InstructorViewModel` actions.
- Moved student quiz-attempt context (selected quiz metadata and whether the quiz originated from the student quiz list or enrolled-course quiz list) into `QuizAttemptUiState`. Added a ViewModel entry point that selects quiz context and starts the attempt together; result rendering now reads the retained `SubmitAttemptResponse` directly instead of copying its fields into navigation-local state.
- Added a dedicated quiz-attempt reset for logout, including timer cancellation and clearing answers/result/selected quiz context.
- Moved the `CourseQuiz` domain model from the UI screen source file into `model/CourseQuiz.kt`; `CourseQuizzesScreen` now imports the model.
- Moved CreateQuizRequest, CreateQuestionRequest, and UpdateQuestionRequest construction from `AppNavigation` into `InstructorViewModel`, preserving the existing MCQ/TrueFalse option mapping and request payload fields.
- Moved optional-field normalization and `CreateInstructorRequest` construction from `AppNavigation` into `AdminViewModel`, preserving blank-to-null behavior.
- Removed duplicated navigation-local question/result/quiz-message state where the feature ViewModels now own the corresponding state. `currentScreen` and `previousScreen` remain in `AppNavigation` as navigation presentation state.
- Preserved repository boundaries, API endpoints, DTO definitions, validation rules, and screen callbacks.

## v40 verification
- Confirmed no Compose-local selected quiz/course/essay submission/quiz-origin state remains in `AppNavigation`.
- Confirmed request DTO construction for instructor quiz/question actions and admin instructor creation now occurs in the respective ViewModels.
- Kotlin source parsing produced no syntax/`expecting` diagnostics; standalone compilation is not possible without Android, Compose, lifecycle, Retrofit, and coroutine dependencies on the classpath.
- Gradle `:app:compileDebugKotlin` was attempted but could not download Gradle 9.6.0 because `services.gradle.org` could not be resolved in this environment. No successful Android build or emulator run is claimed.


## v41 — Instructor question workflow orchestration moved out of AppNavigation
- Moved selected-quiz validation and question workflow orchestration (load, create, update, reorder) from `AppNavigation` into `InstructorViewModel`.
- Added ViewModel entry points that resolve the currently selected quiz from `InstructorUiState`, preserve the existing "No quiz selected" feedback, clear stale messages before writes, update optimistic question ordering, and call the existing repository-backed operations.
- Kept `AppNavigation` as a thin callback adapter; it no longer reads the selected quiz to construct or validate question operations.
- Removed an unused `TokenManager` instance/import from `AppNavigation`; session persistence remains exclusively owned by `SessionViewModel` / `SessionRepository`.
- No API endpoints, request/response DTOs, validation rules, screen behavior, or repository boundaries were changed.

## v41 verification
- Static checks confirm the question workflow wrappers in `AppNavigation` delegate to `InstructorViewModel` and no longer perform selected-quiz validation or request orchestration.
- Confirmed `AppNavigation` no longer creates a second `TokenManager`; session persistence stays in the session layer.
- Resource XML parsing, translation-key parity, `R.string` reference checks, and ZIP integrity are checked for this release.
- Full Android Gradle compilation and emulator/device runtime checks remain unverified in this environment.

## v42 – Admin concurrent request/loading hardening

- Hardened `AdminViewModel.execute` against overlapping admin requests. The shared `isLoading` state now remains true until all active requests complete, rather than being cleared by the first request to finish.
- Hardened course-status updates so `updatingCourseId` is cleared in a `finally` block even when the repository call throws; the ID is only cleared when it still belongs to that update.
- Kept repository/API contracts, DTOs, UI layout, navigation, translations, and existing business rules unchanged.

### Files modified in v42
- `app/src/main/java/com/example/quizmaster/viewmodel/AdminViewModel.kt`
- `MVVM_PROGRESS.md`

### v42 verification
- Static source checks and resource checks are run for this package.
- Android Gradle build / emulator execution must be reported separately; a successful ZIP check is not a substitute for an Android build.


## v43 — Student learning request ordering and cancellation safety
- Added independent request-generation guards for student quiz lists, results, and quiz-taken counts. If the screen triggers the same load more than once, only the latest request may update the corresponding state.
- Prevented older requests from clearing the loading flag or replacing newer data after a newer request has started.
- Explicitly rethrow coroutine cancellation rather than converting cancellation into a user-visible connection error or resetting a newer request's state.
- Kept repository methods, API endpoints, DTOs, result filtering, and UI behavior unchanged.

### Files modified in v43
- `app/src/main/java/com/example/quizmaster/viewmodel/StudentLearningViewModel.kt`
- `MVVM_PROGRESS.md`

### v43 verification
- Static checks confirm independent generation guards and cancellation propagation for all three student-learning loads.
- Resource XML parsing, English/Arabic string-key parity, `R.string` reference checks, and ZIP integrity are validated during packaging.
- Full Android Gradle build and emulator/device runtime remain unverified in this environment.


## v44 — Student course request ordering and cancellation-safe loading
- Added independent request-generation guards for student course details and course quiz lists. A late response from a previously selected course can no longer overwrite the currently selected course's data or clear its loading indicator.
- Made StudentCoursesViewModel shared loading state count overlapping list/join requests, so the first completed operation cannot hide loading while another operation remains active.
- Explicitly propagate coroutine cancellation in StudentCoursesViewModel and AdminViewModel instead of reporting cancellation as a connection failure.
- Preserved repository methods, API endpoints, DTOs, join-code normalization, and existing UI behavior.

### Files modified in v44
- `app/src/main/java/com/example/quizmaster/viewmodel/StudentCoursesViewModel.kt`
- `app/src/main/java/com/example/quizmaster/viewmodel/AdminViewModel.kt`
- `MVVM_PROGRESS.md`

### v44 verification
- Static checks confirm independent generation guards for course details and course quiz requests, guarded loading cleanup, active-request loading accounting, and cancellation propagation.
- Resource XML parsing, English/Arabic string-key parity, `R.string` reference checks, and ZIP integrity are validated for this release.
- Full Android Gradle compilation and emulator/device runtime remain unverified; do not treat static checks as a successful Android build.

## v45 — Cancellation propagation audit across authentication, instructor, quiz attempt, session, and settings
- Audited coroutine exception handling across the remaining ViewModels and authentication repositories.
- Instructor operations now rethrow `CancellationException` instead of converting cancelled requests into connection-error messages. The existing `finally` cleanup still runs for loading/saving indicators.
- Quiz attempt loading and submission now propagate cancellation rather than presenting cancellation as a network failure.
- Session restoration and logout now propagate cancellation without incorrectly changing the session into an error state.
- Login and registration repositories now rethrow coroutine cancellation instead of wrapping it in `Result.failure`, preserving structured concurrency for their callers.
- Admin instructor creation no longer uses `runCatching` around a suspend repository call; it handles cancellation explicitly and always clears its creating indicator in `finally`.
- Settings load/save no longer swallow coroutine cancellation through `runCatching`; ordinary persistence failures retain the existing fallback / in-memory preference behavior.
- No API endpoints, DTOs, validation rules, screen layouts, translations, or domain behavior were intentionally changed.

### Files modified in v45
- `app/src/main/java/com/example/quizmaster/viewmodel/InstructorViewModel.kt`
- `app/src/main/java/com/example/quizmaster/viewmodel/QuizAttemptViewModel.kt`
- `app/src/main/java/com/example/quizmaster/viewmodel/SessionViewModel.kt`
- `app/src/main/java/com/example/quizmaster/viewmodel/AdminViewModel.kt`
- `app/src/main/java/com/example/quizmaster/viewmodel/SettingsViewModel.kt`
- `app/src/main/java/com/example/quizmaster/data/LoginRepository.kt`
- `app/src/main/java/com/example/quizmaster/data/RegisterRepository.kt`
- `MVVM_PROGRESS.md`

### v45 verification
- Static checks verify that broad catches in the audited coroutine paths are preceded by explicit `CancellationException` propagation.
- XML parsing, English/Arabic translation-key parity, `R.string` reference validation, and ZIP integrity are checked for this release.
- Full Android Gradle compilation and emulator/device runtime remain unverified in this environment.

## v46 — Final architecture audit: admin report export state
- Completed a focused final-pass audit of the remaining Compose `remember` state. Kept genuinely presentation-only state in Compose (password visibility, confirmation dialogs, drawer/animation state, and the question-delete confirmation); identified report export progress/duplicate-operation prevention as feature-operation state.
- Moved report export progress ownership from `ReportsScreen` into `AdminUiState` and `AdminViewModel`.
- Added an atomic `beginReportExport()` guard using `MutableStateFlow.compareAndSet`, so rapid taps on either export format cannot start overlapping exports.
- Added `finishReportExport()` and wired both Excel/PDF export paths to release the ViewModel-owned state in `finally`, including error paths.
- `ReportsScreen` now renders the ViewModel state and forwards begin/finish events. The existing report formats, generated content, sharing intents, MIME types, and localized error messages remain unchanged.
- No API endpoints, DTOs, report calculations, validation rules, or screen layout were intentionally changed.

### Files modified in v46
- `app/src/main/java/com/example/quizmaster/viewmodel/AdminUiState.kt`
- `app/src/main/java/com/example/quizmaster/viewmodel/AdminViewModel.kt`
- `app/src/main/java/com/example/quizmaster/ui/screens/ReportsScreen.kt`
- `app/src/main/java/com/example/quizmaster/ui/navigation/AppNavigation.kt`
- `MVVM_PROGRESS.md`

### v46 verification
- All 13 XML resource files parse successfully.
- English and Arabic resources both contain 598 matching keys.
- All 562 referenced `R.string` keys resolve.
- Static checks confirm report-export progress is no longer locally remembered in `ReportsScreen`, both export buttons use the atomic ViewModel guard, both paths clear the state in `finally`, and UI/navigation files contain no direct Retrofit `api.*` calls.
- ZIP integrity is checked after packaging.
- Full Android Gradle compilation and emulator/device runtime remain unverified; the required Gradle 9.6.0 distribution/Android SDK is not available in this environment.

## v47 — Consolidated final architecture review

This release consolidates the final static review of the v46 Android project snapshot. No domain/API behavior was changed in this pass; the purpose is to record the verified architecture boundaries and the remaining environment-dependent validation explicitly.

### Architecture review results
- Reviewed the Compose screen package: UI screens contain no direct `ApiService`, `RetrofitClient`, Retrofit enqueue/execute, or suspend network operations.
- Reviewed the ViewModel package: feature state and user-operation orchestration are held in ViewModels/UiState; repositories own the API calls and persistence operations.
- Reviewed the repository package: API-backed repositories delegate through `ApiService`; session/settings repositories delegate persistence through `TokenManager`.
- Reviewed the remaining Compose `remember` state (10 declarations): navigation route history/current route, logout confirmation dialogs, password visibility, AdminHome's internal section selection, progress animation trigger, and question form/delete-confirmation visibility. These are presentation/navigation/animation concerns; feature data and operation state have already been moved to ViewModels.
- Confirmed the `model` package contains domain-facing models (`StudentCourse`, `AvailableCourse`, `CourseQuiz`, `QuizQuestion`) and API DTO/request/response definitions remain in `data/remote/ApiService.kt` to preserve serialization and backend contracts.
- Confirmed the application entry point observes `SettingsViewModel` for theme/language and applies the existing Compose theme and Android locale configuration.
- Confirmed `AppNavigation` observes ViewModel UiState and forwards user events; no direct Retrofit/API calls were found in UI/navigation sources.

### Static verification results
- 12 resource XML files parsed successfully.
- English and Arabic resource files each contain 598 keys; key sets match exactly.
- 562 distinct `R.string` references were found; none are missing from the English string resources.
- No direct Retrofit/ApiService references or suspend network operations were found in UI sources.
- ZIP integrity verified after packaging.

### Final build/runtime status
- Attempted `./gradlew :app:compileDebugKotlin --offline` from the project root.
- The Gradle wrapper still attempted to download Gradle 9.6.0 and failed with `UnknownHostException: services.gradle.org`.
- Therefore Kotlin/Android compilation, APK assembly, emulator execution, backend integration, and device runtime behavior remain unverified. Static checks are not a substitute for those tests.
- This archive contains the Android app/Gradle project snapshot present in v46; it should not be represented as including a separate backend project that is not present in the archive.

### Files changed in v47
- `MVVM_PROGRESS.md` (this consolidated review record)
- `FINAL_REVIEW.md` (new review summary)

## v48 — Corrected domain model layer to match the agreed package architecture
- Re-reviewed the actual v47 source tree against the requested structure. Confirmed this is a package-based architecture inside `app`, not separate Gradle modules named student/instructor/admin.
- Kept `data/local` and `data/remote`; repositories remain in the `data` package and use the data sources.
- Added the missing core domain model types: `Admin`, `Student`, `Instructor`, `Quiz`, and `Question` under `model/`.
- Added API-boundary mappings in `data/remote/ApiMappers.kt`; API DTOs and Retrofit request/response contracts remain unchanged in `ApiService.kt`.
- Updated Admin, Instructor, and Student feature UiStates and screen contracts to use domain `Student`, `Instructor`, `Quiz`, and `Question` models instead of the corresponding transport DTOs.
- Kept ViewModels and their UiState files together under `viewmodel/`. Documented that ViewState is only for specifically required view-only cases, not a duplicate state layer for every screen.
- Added `ARCHITECTURE.md` documenting the agreed structure and responsibilities.
- No separate Gradle modules were introduced, and no existing API endpoints, DTO definitions, validation rules, or feature flows were intentionally changed.

## v49 — Excel report export compile fix
- Fixed `createExcelReport` parameter mismatch in `ReportsScreen.kt` by adding the missing `subtitle: String` parameter expected by its call site.
- Included the subtitle in the generated XLSX worksheet and shifted the column header/data rows accordingly.
- Kept the existing export/share flow, report rows, and PDF export behavior unchanged.
- Static verification: checked the sole `createExcelReport` call against its signature and verified resource XML and ZIP integrity. Android Gradle compilation was not run in this environment.
