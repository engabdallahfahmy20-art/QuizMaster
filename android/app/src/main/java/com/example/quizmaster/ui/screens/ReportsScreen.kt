package com.example.quizmaster.ui.screens

import android.content.Context
import android.content.Intent
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.widget.Toast
import androidx.core.content.FileProvider
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.quizmaster.data.remote.*
import java.io.File
import java.io.FileOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import org.xml.sax.helpers.AttributesImpl

private enum class ReportType(
    val title: String,
    val description: String,
    val icon: ImageVector
) {
    STUDENTS(
        "Students Report",
        "Student accounts and academic information",
        Icons.Default.Groups
    ),
    INSTRUCTORS(
        "Instructors Report",
        "Instructor accounts and approval status",
        Icons.Default.People
    ),
    COURSES(
        "Courses Report",
        "Courses, instructors and enrollment",
        Icons.Default.MenuBook
    ),
    QUIZZES(
        "Quiz Overview",
        "Available quiz and success-rate statistics",
        Icons.Default.Quiz
    ),
    OVERALL(
        "Overall Statistics",
        "A summary of the platform statistics",
        Icons.Default.Assessment
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportsScreen(
    students: List<AdminStudentDto>,
    instructors: List<AdminInstructorDto>,
    courses: List<AdminCourseManagementDto>,
    dashboardStats: AdminDashboardStatsDto?,
    isLoading: Boolean,
    onBackClick: () -> Unit
) {
    val context = LocalContext.current
    val colorScheme = MaterialTheme.colorScheme

    val ReportBlue = colorScheme.primary
    val ReportDark = colorScheme.onSurface
    val ReportBackground = colorScheme.background
    val ReportMuted = colorScheme.onSurfaceVariant
    val ReportBorder = colorScheme.outlineVariant
    val ReportLightBlue = colorScheme.secondaryContainer
    val ReportGreen = Color(0xFF15803D)

    var selectedReport by remember {
        mutableStateOf(ReportType.OVERALL)
    }

    var isExporting by remember {
        mutableStateOf(false)
    }

    val reportRows = remember(
        selectedReport,
        students,
        instructors,
        courses,
        dashboardStats
    ) {
        buildReportRows(
            selectedReport,
            students,
            instructors,
            courses,
            dashboardStats
        )
    }

    Scaffold(
        containerColor = ReportBackground,
        topBar = {
            TopAppBar(
                title = {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            "Reports Center",
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold,
                            color = ReportDark
                        )
                        Text(
                            "QuizMaster Analytics",
                            fontSize = 10.sp,
                            color = ReportMuted
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            Icons.Default.ArrowBack,
                            contentDescription = "Back",
                            tint = ReportBlue
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = colorScheme.surface
                )
            )
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(top = 17.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {

            // Header

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(21.dp),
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
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        Text(
                            "REPORTING & INSIGHTS",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.4.sp,
                            color = colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                        )

                        Text(
                            "Your platform data,\none clear picture.",
                            fontSize = 21.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = colorScheme.onPrimaryContainer,
                            lineHeight = 27.sp
                        )

                        Text(
                            "Select a report and export it as PDF or Excel.",
                            fontSize = 10.sp,
                            color = colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                        )
                    }

                    Icon(
                        Icons.Default.Analytics,
                        contentDescription = null,
                        tint = colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(49.dp)
                    )
                }
            }

            // Summary cards

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "Platform Summary",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = ReportDark
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SummaryCard(
                        modifier = Modifier.weight(1f),
                        title = "Students",
                        value = students.size.toString(),
                        icon = Icons.Default.Groups
                    )
                    SummaryCard(
                        modifier = Modifier.weight(1f),
                        title = "Instructors",
                        value = instructors.size.toString(),
                        icon = Icons.Default.People
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SummaryCard(
                        modifier = Modifier.weight(1f),
                        title = "Courses",
                        value = courses.size.toString(),
                        icon = Icons.Default.MenuBook
                    )
                    SummaryCard(
                        modifier = Modifier.weight(1f),
                        title = "Quizzes",
                        value = dashboardStats?.totalQuizzes?.toString() ?: "—",
                        icon = Icons.Default.Quiz
                    )
                }
            }

            // Report selection

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "Available Reports",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = ReportDark
                )

                Text(
                    "Choose the report you want to preview and export.",
                    fontSize = 11.sp,
                    color = ReportMuted
                )

                ReportType.values().forEach { report ->
                    ReportTypeCard(
                        report = report,
                        selected = selectedReport == report,
                        onClick = { selectedReport = report }
                    )
                }
            }

            // Preview

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Report Preview",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = ReportDark
                    )

                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = ReportLightBlue
                    ) {
                        Text(
                            "${reportRows.size} records",
                            modifier = Modifier.padding(
                                horizontal = 9.dp,
                                vertical = 5.dp
                            ),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = ReportBlue
                        )
                    }
                }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(17.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = colorScheme.surface
                    ),
                    border = BorderStroke(1.dp, ReportBorder)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(15.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            selectedReport.title,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = ReportDark
                        )

                        HorizontalDivider(color = ReportBorder)

                        when {
                            isLoading -> {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(20.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    CircularProgressIndicator(
                                        color = ReportBlue
                                    )
                                }
                            }

                            reportRows.isEmpty() -> {
                                Text(
                                    "No data available for this report.",
                                    fontSize = 12.sp,
                                    color = ReportMuted,
                                    modifier = Modifier.padding(vertical = 12.dp)
                                )
                            }

                            else -> {
                                reportRows.take(8).forEachIndexed { index, row ->
                                    Column(
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            row.first,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = ReportDark
                                        )
                                        Text(
                                            row.second,
                                            fontSize = 10.sp,
                                            color = ReportMuted
                                        )
                                    }

                                    if (index != reportRows.take(8).lastIndex) {
                                        HorizontalDivider(color = ReportBorder)
                                    }
                                }

                                if (reportRows.size > 8) {
                                    Text(
                                        "+ ${reportRows.size - 8} more records in the exported report",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = ReportBlue
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Export

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "Export Report",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = ReportDark
                )

                Text(
                    "Generate a file containing the complete available report data.",
                    fontSize = 11.sp,
                    color = ReportMuted
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = {
                            if (isExporting) return@Button

                            isExporting = true
                            try {
                                val file = createExcelReport(
                                    context,
                                    selectedReport.title,
                                    reportRows
                                )
                                shareReport(
                                    context,
                                    file,
                                    "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
                                )
                            } catch (e: Exception) {
                                Toast.makeText(
                                    context,
                                    "Excel export failed: ${e.message}",
                                    Toast.LENGTH_LONG
                                ).show()
                            } finally {
                                isExporting = false
                            }
                        },
                        enabled = !isExporting && !isLoading && reportRows.isNotEmpty(),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp),
                        shape = RoundedCornerShape(13.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ReportGreen
                        )
                    ) {
                        Icon(
                            Icons.Default.TableChart,
                            contentDescription = null
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("Excel", fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = {
                            if (isExporting) return@Button

                            isExporting = true
                            try {
                                val file = createPdfReport(
                                    context,
                                    selectedReport.title,
                                    reportRows
                                )
                                shareReport(context, file, "application/pdf")
                            } catch (e: Exception) {
                                Toast.makeText(
                                    context,
                                    "PDF export failed: ${e.message}",
                                    Toast.LENGTH_LONG
                                ).show()
                            } finally {
                                isExporting = false
                            }
                        },
                        enabled = !isExporting && !isLoading && reportRows.isNotEmpty(),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp),
                        shape = RoundedCornerShape(13.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ReportBlue
                        )
                    ) {
                        Icon(
                            Icons.Default.PictureAsPdf,
                            contentDescription = null
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("PDF", fontWeight = FontWeight.Bold)
                    }
                }

                if (isExporting) {
                    LinearProgressIndicator(
                        modifier = Modifier.fillMaxWidth(),
                        color = ReportBlue
                    )
                }
            }

            // Information note

            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(
                    containerColor = colorScheme.tertiaryContainer
                )
            ) {
                Row(
                    modifier = Modifier.padding(13.dp),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    Icon(
                        Icons.Default.Info,
                        contentDescription = null,
                        tint = colorScheme.onTertiaryContainer,
                        modifier = Modifier.size(19.dp)
                    )
                    Text(
                        "Student performance details require a dedicated Admin API. This screen only exports data currently available through the Admin endpoints.",
                        fontSize = 10.sp,
                        color = colorScheme.onTertiaryContainer,
                        lineHeight = 16.sp
                    )
                }
            }
        }
    }
}

// ================= REPORT DATA =================

private fun buildReportRows(
    report: ReportType,
    students: List<AdminStudentDto>,
    instructors: List<AdminInstructorDto>,
    courses: List<AdminCourseManagementDto>,
    stats: AdminDashboardStatsDto?
): List<Pair<String, String>> {
    return when (report) {

        ReportType.STUDENTS -> students.map {
            it.FullName to
                    "Email: ${it.Email} | Active: ${if (it.IsActive) "Yes" else "No"} | " +
                    "College: ${it.College} | Department: ${it.Department} | " +
                    "Academic Year: ${it.AcademicYear} | Phone: ${it.PhoneNumber}"
        }

        ReportType.INSTRUCTORS -> instructors.map {
            it.FullName to
                    "Email: ${it.Email} | Active: ${if (it.IsActive) "Yes" else "No"} | " +
                    "Approved: ${if (it.IsApproved) "Yes" else "No"} | " +
                    "College: ${it.College ?: "—"} | Department: ${it.Department ?: "—"} | " +
                    "Specialization: ${it.Specialization ?: "—"}"
        }

        ReportType.COURSES -> courses.map {
            it.CourseName to
                    "Instructor: ${it.InstructorName} | Students: ${it.StudentsCount} | " +
                    "Join Code: ${it.JoinCode} | Active: ${if (it.IsActive) "Yes" else "No"}"
        }

        ReportType.QUIZZES -> listOf(
            "Total Quizzes" to (stats?.totalQuizzes?.toString() ?: "Unavailable"),
            "Average Success Rate" to (
                    stats?.averageSuccessRate?.let { "$it%" } ?: "Unavailable"
                    ),
            "Total Students" to (stats?.totalStudents?.toString() ?: "Unavailable")
        )

        ReportType.OVERALL -> listOf(
            "Total Students" to (stats?.totalStudents?.toString() ?: "Unavailable"),
            "Total Instructors" to instructors.size.toString(),
            "Total Courses" to courses.size.toString(),
            "Total Quizzes" to (stats?.totalQuizzes?.toString() ?: "Unavailable"),
            "Average Success Rate" to (
                    stats?.averageSuccessRate?.let { "$it%" } ?: "Unavailable"
                    ),
            "Active Instructors" to instructors.count { it.IsActive }.toString(),
            "Approved Instructors" to instructors.count { it.IsApproved }.toString(),
            "Active Courses" to courses.count { it.IsActive }.toString()
        )
    }
}

// ================= REPORT CARDS =================

@Composable
private fun SummaryCard(
    modifier: Modifier,
    title: String,
    value: String,
    icon: ImageVector
) {
    val colorScheme = MaterialTheme.colorScheme

    Card(
        modifier = modifier.height(94.dp),
        shape = RoundedCornerShape(15.dp),
        colors = CardDefaults.cardColors(
            containerColor = colorScheme.surface
        ),
        border = BorderStroke(1.dp, colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(11.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = colorScheme.primary,
                modifier = Modifier.size(21.dp)
            )

            Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                Text(
                    value,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = colorScheme.onSurface
                )
                Text(
                    title,
                    fontSize = 10.sp,
                    color = colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun ReportTypeCard(
    report: ReportType,
    selected: Boolean,
    onClick: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(15.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (selected) {
                colorScheme.secondaryContainer
            } else {
                colorScheme.surface
            }
        ),
        border = BorderStroke(
            if (selected) 1.5.dp else 1.dp,
            if (selected) colorScheme.primary else colorScheme.outlineVariant
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(13.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier.size(42.dp),
                shape = RoundedCornerShape(12.dp),
                color = if (selected) {
                    colorScheme.surface
                } else {
                    colorScheme.secondaryContainer
                }
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        report.icon,
                        contentDescription = null,
                        tint = colorScheme.primary,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Spacer(Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    report.title,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = colorScheme.onSurface
                )
                Text(
                    report.description,
                    fontSize = 10.sp,
                    color = colorScheme.onSurfaceVariant
                )
            }

            if (selected) {
                Icon(
                    Icons.Default.CheckCircle,
                    contentDescription = "Selected",
                    tint = colorScheme.primary,
                    modifier = Modifier.size(21.dp)
                )
            } else {
                Icon(
                    Icons.Default.ChevronRight,
                    contentDescription = null,
                    tint = colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

// ================= EXCEL EXPORT =================

private fun createExcelReport(
    context: Context,
    title: String,
    rows: List<Pair<String, String>>
): File {
    val directory = File(context.cacheDir, "reports").apply { mkdirs() }
    val file = File(directory, "${safeFileName(title)}.xlsx")

    ZipOutputStream(FileOutputStream(file)).use { zip ->

        fun entry(name: String, content: String) {
            zip.putNextEntry(ZipEntry(name))
            zip.write(content.toByteArray(Charsets.UTF_8))
            zip.closeEntry()
        }

        entry(
            "[Content_Types].xml",
            """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types">
<Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/>
<Default Extension="xml" ContentType="application/xml"/>
<Override PartName="/xl/workbook.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml"/>
<Override PartName="/xl/worksheets/sheet1.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml"/>
</Types>"""
        )

        entry(
            "_rels/.rels",
            """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
<Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" Target="xl/workbook.xml"/>
</Relationships>"""
        )

        entry(
            "xl/workbook.xml",
            """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<workbook xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main" xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships">
<sheets><sheet name="Report" sheetId="1" r:id="rId1"/></sheets>
</workbook>"""
        )

        entry(
            "xl/_rels/workbook.xml.rels",
            """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
<Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet" Target="worksheets/sheet1.xml"/>
</Relationships>"""
        )

        val sheet = StringBuilder()
        sheet.append(
            """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<worksheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main"><sheetData>"""
        )

        fun xmlEscape(value: String): String {
            return value
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&apos;")
        }

        fun cell(reference: String, value: String): String {
            return """<c r="$reference" t="inlineStr"><is><t xml:space="preserve">${xmlEscape(value)}</t></is></c>"""
        }

        sheet.append("<row r=\"1\">")
        sheet.append(cell("A1", title))
        sheet.append("</row>")

        sheet.append("<row r=\"2\">")
        sheet.append(cell("A2", "Name / Metric"))
        sheet.append(cell("B2", "Details / Value"))
        sheet.append("</row>")

        rows.forEachIndexed { index, row ->
            val rowNumber = index + 3
            sheet.append("<row r=\"$rowNumber\">")
            sheet.append(cell("A$rowNumber", row.first))
            sheet.append(cell("B$rowNumber", row.second))
            sheet.append("</row>")
        }

        sheet.append("</sheetData></worksheet>")

        entry("xl/worksheets/sheet1.xml", sheet.toString())
    }

    return file
}

// ================= PDF EXPORT =================

private fun createPdfReport(
    context: Context,
    title: String,
    rows: List<Pair<String, String>>
): File {
    val document = PdfDocument()

    val pageWidth = 595
    val pageHeight = 842
    val margin = 42f

    val titlePaint = Paint().apply {
        color = android.graphics.Color.rgb(23, 37, 84)
        textSize = 22f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        isAntiAlias = true
    }

    val subtitlePaint = Paint().apply {
        color = android.graphics.Color.rgb(100, 116, 139)
        textSize = 10f
        isAntiAlias = true
    }

    val headingPaint = Paint().apply {
        color = android.graphics.Color.rgb(49, 89, 168)
        textSize = 12f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        isAntiAlias = true
    }

    val bodyPaint = Paint().apply {
        color = android.graphics.Color.rgb(51, 65, 85)
        textSize = 10f
        isAntiAlias = true
    }

    val linePaint = Paint().apply {
        color = android.graphics.Color.rgb(229, 234, 243)
        strokeWidth = 1f
    }

    var pageNumber = 1
    var page = document.startPage(
        PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create()
    )
    var canvas = page.canvas
    var y = 65f

    fun drawHeader() {
        canvas.drawText("QuizMaster", margin, 35f, headingPaint)
        canvas.drawText(title, margin, y, titlePaint)
        y += 24f
        canvas.drawText(
            "Generated platform report",
            margin,
            y,
            subtitlePaint
        )
        y += 28f
        canvas.drawLine(
            margin,
            y,
            pageWidth - margin,
            y,
            linePaint
        )
        y += 23f
    }

    fun nextPage() {
        document.finishPage(page)
        pageNumber++
        page = document.startPage(
            PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create()
        )
        canvas = page.canvas
        y = 65f
        drawHeader()
    }

    fun drawWrappedText(
        text: String,
        x: Float,
        paint: Paint,
        maxWidth: Float
    ) {
        val words = text.split(" ")
        var line = ""

        words.forEach { word ->
            val candidate = if (line.isEmpty()) word else "$line $word"

            if (paint.measureText(candidate) > maxWidth && line.isNotEmpty()) {
                canvas.drawText(line, x, y, paint)
                y += 15f
                line = word
            } else {
                line = candidate
            }
        }

        if (line.isNotEmpty()) {
            canvas.drawText(line, x, y, paint)
            y += 15f
        }
    }

    drawHeader()

    rows.forEachIndexed { index, row ->
        if (y > pageHeight - 85f) {
            nextPage()
        }

        canvas.drawText(
            "${index + 1}. ${row.first}",
            margin,
            y,
            headingPaint
        )
        y += 17f

        drawWrappedText(
            row.second,
            margin + 12f,
            bodyPaint,
            pageWidth - margin * 2 - 12f
        )

        y += 8f
        canvas.drawLine(
            margin,
            y,
            pageWidth - margin,
            y,
            linePaint
        )
        y += 17f
    }

    document.finishPage(page)

    val directory = File(context.cacheDir, "reports").apply { mkdirs() }
    val file = File(directory, "${safeFileName(title)}.pdf")

    FileOutputStream(file).use { output ->
        document.writeTo(output)
    }

    document.close()
    return file
}

// ================= SHARE FILE =================

private fun shareReport(
    context: Context,
    file: File,
    mimeType: String
) {
    val uri = FileProvider.getUriForFile(
        context,
        "${context.packageName}.fileprovider",
        file
    )

    val intent = Intent(Intent.ACTION_SEND).apply {
        type = mimeType
        putExtra(Intent.EXTRA_STREAM, uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }

    context.startActivity(
        Intent.createChooser(intent, "Share ${file.name}")
    )
}

private fun safeFileName(value: String): String {
    return value
        .replace(Regex("[^A-Za-z0-9_-]"), "_")
        .trim('_')
        .ifBlank { "QuizMaster_Report" }
}