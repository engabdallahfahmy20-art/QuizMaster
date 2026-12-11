
package com.example.quizmaster.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.quizmaster.data.remote.InstructorQuestionRowDto

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InstructorQuizQuestionsScreen(
    quizTitle: String,
    questions: List<InstructorQuestionRowDto>,
    isLoading: Boolean,
    isLoadingQuestions: Boolean,
    message: String,
    onBackClick: () -> Unit,
    onRefreshQuestions: () -> Unit,
    onDeleteQuestion: (Int) -> Unit,
    onSaveQuestion: (
        questionText: String,
        questionType: String,
        points: Double,
        options: List<Pair<String, Boolean>>
    ) -> Unit,
    onUpdateQuestion: (
        questionId: Int,
        questionText: String,
        questionType: String,
        points: Double,
        options: List<Pair<String, Boolean>>
    ) -> Unit,
    onReorderQuestions: (List<Int>) -> Unit
) {
    var showForm by remember { mutableStateOf(false) }
    var editingQuestionId by remember { mutableStateOf<Int?>(null) }
    var questionToDelete by remember { mutableStateOf<Int?>(null) }

    var questionText by remember { mutableStateOf("") }
    var points by remember { mutableStateOf("1") }
    var questionType by remember { mutableStateOf("MCQ") }

    var options by remember {
        mutableStateOf(
            listOf(
                Pair("", false),
                Pair("", false)
            )
        )
    }

    val groupedQuestions = remember(questions) {
        questions.groupBy { it.QuestionId }.values.toList()
    }

    var orderedIds by remember {
        mutableStateOf(emptyList<Int>())
    }

    LaunchedEffect(groupedQuestions) {
        orderedIds = groupedQuestions.map { it.first().QuestionId }
    }

    val questionMap = remember(groupedQuestions) {
        groupedQuestions.associateBy { it.first().QuestionId }
    }

    val displayedQuestions = orderedIds.mapNotNull { questionMap[it] }

    fun resetForm() {
        editingQuestionId = null
        questionText = ""
        points = "1"
        questionType = "MCQ"
        options = listOf(Pair("", false), Pair("", false))
    }

    val colorScheme = MaterialTheme.colorScheme

    Scaffold(
        containerColor = colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (showForm) {
                            if (editingQuestionId == null) {
                                "Add Question"
                            } else {
                                "Edit Question"
                            }
                        } else {
                            "Manage Questions"
                        },
                        fontWeight = FontWeight.SemiBold,
                        color = colorScheme.onSurface
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = colorScheme.surface,
                    navigationIconContentColor = colorScheme.onSurface,
                    titleContentColor = colorScheme.onSurface
                ),
                navigationIcon = {
                    IconButton(
                        onClick = {
                            if (showForm) {
                                showForm = false
                                resetForm()
                            } else {
                                onBackClick()
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            if (!showForm) {
                ExtendedFloatingActionButton(
                    onClick = {
                        resetForm()
                        showForm = true
                    },
                    containerColor = colorScheme.primary,
                    contentColor = colorScheme.onPrimary,
                    icon = {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = null
                        )
                    },
                    text = {
                        Text("Add Question")
                    }
                )
            }
        }
    ) { paddingValues ->

        if (showForm) {

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {

                // Form Header
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = colorScheme.primaryContainer
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Quiz,
                            contentDescription = null,
                            modifier = Modifier.size(38.dp),
                            tint = colorScheme.onPrimaryContainer
                        )

                        Spacer(modifier = Modifier.width(14.dp))

                        Column {
                            Text(
                                text = quizTitle,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = colorScheme.onPrimaryContainer
                            )

                            Text(
                                text = if (editingQuestionId == null) {
                                    "Create a new question"
                                } else {
                                    "Update your question details"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }

                QuestionFormSection(
                    questionText = questionText,
                    onQuestionTextChange = { questionText = it },
                    points = points,
                    onPointsChange = { points = it },
                    questionType = questionType,
                    onQuestionTypeChange = { newType ->
                        questionType = newType

                        if (newType == "TrueFalse") {
                            options = listOf(
                                Pair("True", true),
                                Pair("False", false)
                            )
                        } else if (newType == "MCQ" && options.size < 2) {
                            options = listOf(
                                Pair("", false),
                                Pair("", false)
                            )
                        }
                    },
                    options = options,
                    onOptionsChange = { options = it },
                    isLoading = isLoading,
                    message = message,
                    isEditing = editingQuestionId != null,
                    onSave = {
                        val parsedPoints = points.toDoubleOrNull()

                        val validQuestion =
                            questionText.isNotBlank() &&
                                    parsedPoints != null &&
                                    parsedPoints > 0 &&
                                    parsedPoints.isFinite()

                        val validOptions = when (questionType) {
                            "Essay" -> true

                            "TrueFalse" ->
                                options.size == 2 &&
                                        options.any { it.second }

                            else ->
                                options.size >= 2 &&
                                        options.all { it.first.isNotBlank() } &&
                                        options.any { it.second }
                        }

                        if (validQuestion && validOptions) {
                            val cleanOptions = when (questionType) {
                                "Essay" -> emptyList()

                                "TrueFalse" -> listOf(
                                    Pair("True", options[0].second),
                                    Pair("False", options[1].second)
                                )

                                else -> options
                            }

                            val currentId = editingQuestionId

                            if (currentId == null) {
                                onSaveQuestion(
                                    questionText.trim(),
                                    questionType,
                                    parsedPoints!!,
                                    cleanOptions
                                )
                            } else {
                                onUpdateQuestion(
                                    currentId,
                                    questionText.trim(),
                                    questionType,
                                    parsedPoints!!,
                                    cleanOptions
                                )
                            }

                            showForm = false
                            resetForm()
                        }
                    }
                )

                OutlinedButton(
                    onClick = {
                        showForm = false
                        resetForm()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Cancel")
                }

                Spacer(modifier = Modifier.height(20.dp))
            }

        } else {

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentPadding = PaddingValues(
                    horizontal = 18.dp,
                    vertical = 16.dp
                ),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {

                // Quiz Header
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = colorScheme.primaryContainer
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = colorScheme.surface,
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Quiz,
                                            contentDescription = null,
                                            tint = colorScheme.primary,
                                            modifier = Modifier.size(27.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.width(14.dp))

                                Column(
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        text = "Quiz Questions",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = colorScheme.onPrimaryContainer
                                    )

                                    Text(
                                        text = quizTitle,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = colorScheme.onPrimaryContainer
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(18.dp))

                            Text(
                                text = displayedQuestions.size.toString(),
                                style = MaterialTheme.typography.headlineLarge,
                                fontWeight = FontWeight.Bold,
                                color = colorScheme.onPrimaryContainer
                            )

                            Text(
                                text = "Total questions",
                                style = MaterialTheme.typography.bodySmall,
                                color = colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }

                // Section Header
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Questions",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = colorScheme.onBackground
                            )

                            Text(
                                text = "Manage and organize your questions",
                                style = MaterialTheme.typography.bodySmall,
                                color = colorScheme.onSurfaceVariant
                            )
                        }

                        IconButton(
                            onClick = onRefreshQuestions,
                            enabled = !isLoadingQuestions
                        ) {
                            if (isLoadingQuestions) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(22.dp),
                                    strokeWidth = 2.dp,
                                    color = colorScheme.primary
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = "Refresh",
                                    tint = colorScheme.onSurface
                                )
                            }
                        }
                    }
                }

                // Loading
                if (isLoadingQuestions) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(180.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(
                                color = colorScheme.primary
                            )
                        }
                    }
                }

                // Empty State
                else if (displayedQuestions.isEmpty()) {
                    item {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = colorScheme.surfaceVariant
                            )
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(28.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Quiz,
                                    contentDescription = null,
                                    modifier = Modifier.size(54.dp),
                                    tint = colorScheme.primary
                                )

                                Spacer(modifier = Modifier.height(16.dp))

                                Text(
                                    text = "No questions yet",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = colorScheme.onSurface
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                Text(
                                    text = "Start building your quiz by adding your first question.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colorScheme.onSurfaceVariant
                                )

                                Spacer(modifier = Modifier.height(18.dp))

                                Button(
                                    onClick = {
                                        resetForm()
                                        showForm = true
                                    },
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Add,
                                        contentDescription = null
                                    )

                                    Spacer(modifier = Modifier.width(8.dp))

                                    Text("Add First Question")
                                }
                            }
                        }
                    }
                }

                // Questions List
                else {
                    items(
                        items = displayedQuestions,
                        key = { it.first().QuestionId }
                    ) { questionRows ->

                        val index = displayedQuestions.indexOf(questionRows)
                        val question = questionRows.first()

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = colorScheme.surface
                            ),
                            elevation = CardDefaults.cardElevation(
                                defaultElevation = 2.dp
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp)
                            ) {

                                // Question Header
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = colorScheme.primaryContainer,
                                        modifier = Modifier.size(42.dp)
                                    ) {
                                        Box(
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = "${index + 1}",
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = colorScheme.onPrimaryContainer
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.width(12.dp))

                                    Column(
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(
                                            text = "Question ${index + 1}",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = colorScheme.onSurface
                                        )

                                        Text(
                                            text = "${question.Points} points",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = colorScheme.onSurfaceVariant
                                        )
                                    }

                                    IconButton(
                                        onClick = {
                                            editingQuestionId = question.QuestionId
                                            questionText = question.QuestionText
                                            points = question.Points.toString()
                                            questionType = question.QuestionType

                                            val savedOptions = questionRows
                                                .filter { it.OptionId != null }
                                                .map {
                                                    Pair(
                                                        it.OptionText ?: "",
                                                        it.IsCorrect == true
                                                    )
                                                }

                                            options = when (questionType) {
                                                "TrueFalse" -> {
                                                    val trueOption = savedOptions
                                                        .firstOrNull { it.first == "True" }

                                                    val falseOption = savedOptions
                                                        .firstOrNull { it.first == "False" }

                                                    listOf(
                                                        Pair("True", trueOption?.second == true),
                                                        Pair("False", falseOption?.second == true)
                                                    )
                                                }

                                                "Essay" -> emptyList()

                                                else -> savedOptions.ifEmpty {
                                                    listOf(
                                                        Pair("", false),
                                                        Pair("", false)
                                                    )
                                                }
                                            }

                                            showForm = true
                                        }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Edit,
                                            contentDescription = "Edit question",
                                            tint = colorScheme.primary
                                        )
                                    }

                                    IconButton(
                                        onClick = {
                                            questionToDelete = question.QuestionId
                                        }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Delete,
                                            contentDescription = "Delete question",
                                            tint = colorScheme.error
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(14.dp))

                                Text(
                                    text = question.QuestionText,
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.Medium,
                                    color = colorScheme.onSurface
                                )

                                Spacer(modifier = Modifier.height(12.dp))

                                // Question Type
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = colorScheme.secondaryContainer
                                    ) {
                                        Text(
                                            text = question.QuestionType,
                                            modifier = Modifier.padding(
                                                horizontal = 10.dp,
                                                vertical = 6.dp
                                            ),
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = colorScheme.onSecondaryContainer
                                        )
                                    }

                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = colorScheme.surfaceVariant
                                    ) {
                                        Text(
                                            text = "${question.Points} pts",
                                            modifier = Modifier.padding(
                                                horizontal = 10.dp,
                                                vertical = 6.dp
                                            ),
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

                                // Options
                                if (question.QuestionType != "Essay") {
                                    Spacer(modifier = Modifier.height(16.dp))

                                    Text(
                                        text = "Answer Options",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = colorScheme.onSurface
                                    )

                                    Spacer(modifier = Modifier.height(8.dp))

                                    questionRows
                                        .filter { it.OptionId != null }
                                        .forEach { option ->

                                            val isCorrect = option.IsCorrect == true

                                            Surface(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(vertical = 3.dp),
                                                shape = RoundedCornerShape(10.dp),
                                                color = if (isCorrect) {
                                                    colorScheme.primaryContainer
                                                } else {
                                                    colorScheme.surfaceVariant
                                                }
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(11.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text(
                                                        text = if (isCorrect) "✓" else "○",
                                                        fontWeight = FontWeight.Bold,
                                                        color = if (isCorrect) {
                                                            colorScheme.onPrimaryContainer
                                                        } else {
                                                            colorScheme.onSurfaceVariant
                                                        }
                                                    )

                                                    Spacer(modifier = Modifier.width(10.dp))

                                                    Text(
                                                        text = option.OptionText ?: "",
                                                        modifier = Modifier.weight(1f),
                                                        style = MaterialTheme.typography.bodyMedium,
                                                        color = if (isCorrect) {
                                                            colorScheme.onPrimaryContainer
                                                        } else {
                                                            colorScheme.onSurface
                                                        }
                                                    )

                                                    if (isCorrect) {
                                                        Text(
                                                            text = "Correct",
                                                            style = MaterialTheme.typography.labelSmall,
                                                            fontWeight = FontWeight.Bold,
                                                            color = colorScheme.onPrimaryContainer
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                }

                                Spacer(modifier = Modifier.height(14.dp))

                                HorizontalDivider(
                                    color = colorScheme.outlineVariant
                                )

                                // Reorder Controls
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    TextButton(
                                        enabled = index > 0 && !isLoading,
                                        onClick = {
                                            val newIds = orderedIds.toMutableList()
                                            val current = newIds[index]

                                            newIds[index] = newIds[index - 1]
                                            newIds[index - 1] = current

                                            orderedIds = newIds
                                            onReorderQuestions(newIds)
                                        }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.KeyboardArrowUp,
                                            contentDescription = null
                                        )
                                        Text("Move Up")
                                    }

                                    TextButton(
                                        enabled = index < displayedQuestions.lastIndex && !isLoading,
                                        onClick = {
                                            val newIds = orderedIds.toMutableList()
                                            val current = newIds[index]

                                            newIds[index] = newIds[index + 1]
                                            newIds[index + 1] = current

                                            orderedIds = newIds
                                            onReorderQuestions(newIds)
                                        }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.KeyboardArrowDown,
                                            contentDescription = null
                                        )
                                        Text("Move Down")
                                    }
                                }
                            }
                        }
                    }
                }

                // Message
                if (
                    message.isNotBlank() &&
                    !message.contains("successfully", ignoreCase = true) &&
                    !message.contains("Question order saved", ignoreCase = true)
                ) {
                    item {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            color = colorScheme.errorContainer
                        ) {
                            Text(
                                text = message,
                                modifier = Modifier.padding(14.dp),
                                color = colorScheme.onErrorContainer,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(75.dp))
                }
            }
        }
    }

    // Delete Confirmation
    if (questionToDelete != null) {
        AlertDialog(
            onDismissRequest = {
                questionToDelete = null
            },
            icon = {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = null,
                    tint = colorScheme.error
                )
            },
            title = {
                Text("Delete Question?")
            },
            text = {
                Text("Are you sure you want to delete this question? This action cannot be undone.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        questionToDelete?.let(onDeleteQuestion)
                        questionToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colorScheme.error
                    )
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        questionToDelete = null
                    }
                ) {
                    Text("Cancel")
                }
            },
            containerColor = colorScheme.surface,
            titleContentColor = colorScheme.onSurface,
            textContentColor = colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun QuestionFormSection(
    questionText: String,
    onQuestionTextChange: (String) -> Unit,
    points: String,
    onPointsChange: (String) -> Unit,
    questionType: String,
    onQuestionTypeChange: (String) -> Unit,
    options: List<Pair<String, Boolean>>,
    onOptionsChange: (List<Pair<String, Boolean>>) -> Unit,
    isLoading: Boolean,
    message: String,
    isEditing: Boolean,
    onSave: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme

    Column(
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        // Question Text
        Column {
            Text(
                text = "Question Details",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = colorScheme.onBackground
            )

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = questionText,
                onValueChange = onQuestionTextChange,
                label = { Text("Question text") },
                placeholder = { Text("Write your question here...") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = colorScheme.primary,
                    unfocusedBorderColor = colorScheme.outline,
                    focusedLabelColor = colorScheme.primary,
                    cursorColor = colorScheme.primary
                )
            )
        }

        // Question Type
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = colorScheme.surface
            )
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    text = "Question Type",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(8.dp))

                listOf(
                    "MCQ" to "Multiple Choice",
                    "TrueFalse" to "True / False",
                    "Essay" to "Essay"
                ).forEach { (type, label) ->

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = questionType == type,
                            onClick = {
                                onQuestionTypeChange(type)
                            },
                            colors = RadioButtonDefaults.colors(
                                selectedColor = colorScheme.primary,
                                unselectedColor = colorScheme.onSurfaceVariant
                            )
                        )

                        Text(
                            text = label,
                            style = MaterialTheme.typography.bodyLarge,
                            color = colorScheme.onSurface
                        )
                    }
                }
            }
        }

        // Points
        Column {
            Text(
                text = "Question Points",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = colorScheme.onBackground
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = points,
                onValueChange = onPointsChange,
                label = { Text("Points") },
                placeholder = { Text("Example: 5") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = colorScheme.primary,
                    unfocusedBorderColor = colorScheme.outline,
                    focusedLabelColor = colorScheme.primary,
                    cursorColor = colorScheme.primary
                )
            )
        }

        // MCQ Options
        if (questionType == "MCQ") {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = colorScheme.surface
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "Answer Options",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = colorScheme.onSurface
                    )

                    Text(
                        text = "Select the correct answer.",
                        style = MaterialTheme.typography.bodySmall,
                        color = colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    options.forEachIndexed { index, option ->

                        OutlinedTextField(
                            value = option.first,
                            onValueChange = { newValue ->
                                onOptionsChange(
                                    options.toMutableList().also {
                                        it[index] = option.copy(first = newValue)
                                    }
                                )
                            },
                            label = {
                                Text("Option ${index + 1}")
                            },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = colorScheme.primary,
                                unfocusedBorderColor = colorScheme.outline,
                                focusedLabelColor = colorScheme.primary,
                                cursorColor = colorScheme.primary
                            )
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = option.second,
                                onClick = {
                                    onOptionsChange(
                                        options.mapIndexed { i, item ->
                                            item.copy(second = i == index)
                                        }
                                    )
                                },
                                colors = RadioButtonDefaults.colors(
                                    selectedColor = colorScheme.primary,
                                    unselectedColor = colorScheme.onSurfaceVariant
                                )
                            )

                            Text(
                                text = "Correct answer",
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (option.second) {
                                    colorScheme.primary
                                } else {
                                    colorScheme.onSurfaceVariant
                                }
                            )

                            Spacer(modifier = Modifier.weight(1f))

                            if (options.size > 2) {
                                IconButton(
                                    onClick = {
                                        val updated = options
                                            .filterIndexed { i, _ -> i != index }
                                            .toMutableList()

                                        if (option.second && updated.isNotEmpty()) {
                                            updated[0] = updated[0].copy(second = true)
                                        }

                                        onOptionsChange(updated)
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Remove option",
                                        tint = colorScheme.error
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                    }

                    OutlinedButton(
                        onClick = {
                            onOptionsChange(options + Pair("", false))
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = null
                        )

                        Spacer(modifier = Modifier.width(8.dp))

                        Text("Add Option")
                    }
                }
            }
        }

        // True / False Options
        if (questionType == "TrueFalse") {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = colorScheme.surface
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "Correct Answer",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = colorScheme.onSurface
                    )

                    Text(
                        text = "Choose whether the statement is true or false.",
                        style = MaterialTheme.typography.bodySmall,
                        color = colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    options.forEachIndexed { index, option ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = option.second,
                                onClick = {
                                    onOptionsChange(
                                        options.mapIndexed { i, item ->
                                            item.copy(second = i == index)
                                        }
                                    )
                                },
                                colors = RadioButtonDefaults.colors(
                                    selectedColor = colorScheme.primary,
                                    unselectedColor = colorScheme.onSurfaceVariant
                                )
                            )

                            Text(
                                text = option.first,
                                style = MaterialTheme.typography.bodyLarge,
                                color = colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }

        // Essay Info
        if (questionType == "Essay") {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(
                    containerColor = colorScheme.secondaryContainer
                )
            ) {
                Text(
                    text = "Essay questions require manual grading after students submit their answers.",
                    modifier = Modifier.padding(16.dp),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colorScheme.onSecondaryContainer
                )
            }
        }

        // Validation / Error Message
        if (
            message.isNotBlank() &&
            !message.contains("successfully", ignoreCase = true) &&
            !message.contains("Question order saved", ignoreCase = true)
        ) {
            Text(
                text = message,
                color = colorScheme.error,
                style = MaterialTheme.typography.bodyMedium
            )
        }

        // Save
        Button(
            onClick = onSave,
            enabled = !isLoading,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            shape = RoundedCornerShape(14.dp)
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(22.dp),
                    strokeWidth = 2.dp,
                    color = colorScheme.onPrimary
                )
            } else {
                Text(
                    text = if (isEditing) {
                        "Update Question"
                    } else {
                        "Save Question"
                    },
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
