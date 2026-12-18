package com.example.quizmaster.ui.screens

import android.annotation.SuppressLint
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.quizmaster.R
import com.example.quizmaster.data.remote.*
import com.example.quizmaster.model.Student
import com.example.quizmaster.model.Instructor
import java.io.File
import java.io.FileOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import org.xml.sax.helpers.AttributesImpl
import androidx.compose.ui.res.stringResource

private enum class ReportType(
    val titleRes: Int,
    val descriptionRes: Int,
    val icon: ImageVector
) {
    STUDENTS(
        R.string.report_students_title,
        R.string.report_students_description,
        Icons.Default.Groups
    ),
    INSTRUCTORS(
        R.string.report_instructors_title,
        R.string.report_instructors_description,
        Icons.Default.People
    ),
    COURSES(
        R.string.report_courses_title,
        R.string.report_courses_description,
        Icons.Default.MenuBook
    ),
    QUIZZES(
        R.string.report_quizzes_title,
        R.string.report_quizzes_description,
        Icons.Default.Quiz
    ),
    OVERALL(
        R.string.report_overall_title,
        R.string.report_overall_description,
        Icons.Default.Assessment
    )
}

@SuppressLint("LocalContextGetResourceValueCall", "StringFormatInvalid")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportsScreen(
    students: List<Student>,
    instructors: List<Instructor>,
    courses: List<AdminCourseManagementDto>,
    dashboardStats: AdminDashboardStatsDto?,
    isLoading: Boolean,
    selectedReportType: String,
    isExporting: Boolean,
    onBeginExport: () -> Boolean,
    onFinishExport: () -> Unit,
    onReportTypeChange: (String) -> Unit,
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

    val selectedReport = ReportType.values().firstOrNull { it.name == selectedReportType }
        ?: ReportType.OVERALL

    val reportRows = remember(
        selectedReport,
        students,
        instructors,
        courses,
        dashboardStats,
        context
    ) {
        buildReportRows(
            context,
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
                            stringResource(R.string.report_center_title),
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold,
                            color = ReportDark
                        )
                        Text(
                            stringResource(R.string.quizmaster_analytics),
                            fontSize = 10.sp,
                            color = ReportMuted
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            Icons.Default.ArrowBack,
                            contentDescription = stringResource(R.string.back),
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
                            stringResource(R.string.reporting_insights),
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.4.sp,
                            color = colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                        )

                        Text(
                            stringResource(R.string.report_header_title),
                            fontSize = 21.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = colorScheme.onPrimaryContainer,
                            lineHeight = 27.sp
                        )

                        Text(
                            stringResource(R.string.report_header_description),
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
                    stringResource(R.string.platform_summary),
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = ReportDark
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SummaryCard(
                        modifier = Modifier.weight(1f),
                        title = stringResource(R.string.students),
                        value = students.size.toString(),
                        icon = Icons.Default.Groups
                    )
                    SummaryCard(
                        modifier = Modifier.weight(1f),
                        title = stringResource(R.string.instructors),
                        value = instructors.size.toString(),
                        icon = Icons.Default.People
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SummaryCard(
                        modifier = Modifier.weight(1f),
                        title = stringResource(R.string.courses),
                        value = courses.size.toString(),
                        icon = Icons.Default.MenuBook
                    )
                    SummaryCard(
                        modifier = Modifier.weight(1f),
                        title = stringResource(R.string.quizzes),
                        value = dashboardStats?.totalQuizzes?.toString() ?: "—",
                        icon = Icons.Default.Quiz
                    )
                }
            }

            // Report selection

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    stringResource(R.string.available_reports),
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = ReportDark
                )

                Text(
                    stringResource(R.string.choose_report_hint),
                    fontSize = 11.sp,
                    color = ReportMuted
                )

                ReportType.values().forEach { report ->
                    ReportTypeCard(
                        report = report,
                        selected = selectedReport == report,
                        onClick = { onReportTypeChange(report.name) }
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
                        stringResource(R.string.report_preview),
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = ReportDark
                    )

                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = ReportLightBlue
                    ) {
                        Text(
                            stringResource(R.string.report_records_count, reportRows.size),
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
                            stringResource(selectedReport.titleRes),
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
                                    stringResource(R.string.report_no_data),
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
                                        stringResource(R.string.report_more_records, reportRows.size - 8),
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
                    stringResource(R.string.export_report),
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = ReportDark
                )

                Text(
                    stringResource(R.string.export_report_description),
                    fontSize = 11.sp,
                    color = ReportMuted
                )
                val reportTitle = stringResource(selectedReport.titleRes)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = {
                            if (!onBeginExport()) return@Button

                            try {
                                val file = createExcelReport(
                                    context,
                                    context.getString(selectedReport.titleRes),
                                    context.getString(R.string.report_generated_subtitle),
                                    reportRows
                                )
                                shareReport(
                                    context,
                                    file,
                                    "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
                                )
                            } catch (e: Exception) {
                                e.printStackTrace()
                                Toast.makeText(
                                    context,
                                    e.toString(),
                                    Toast.LENGTH_LONG
                                ).show()
                            } finally {
                                onFinishExport()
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
                        Text(stringResource(R.string.excel), fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = {
                            if (!onBeginExport()) return@Button

                            try {
                                val file = createPdfReport(
                                    context,
                                    context.getString(selectedReport.titleRes),
                                    context.getString(R.string.report_generated_subtitle),
                                    reportRows
                                )
                                shareReport(context, file, "application/pdf")
                            } catch (e: Exception) {
                                Toast.makeText(
                                    context,
                                    context.getString(R.string.pdf_export_failed, e.message ?: ""),
                                    Toast.LENGTH_LONG
                                ).show()
                            } finally {
                                onFinishExport()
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
                        Text(stringResource(R.string.pdf), fontWeight = FontWeight.Bold)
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
                        stringResource(R.string.report_api_limitation),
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
    context: Context,
    report: ReportType,
    students: List<Student>,
    instructors: List<Instructor>,
    courses: List<AdminCourseManagementDto>,
    stats: AdminDashboardStatsDto?
): List<Pair<String, String>> {
    fun text(resId: Int, vararg args: Any): String = context.getString(resId, *args)
    val yes = text(R.string.yes)
    val no = text(R.string.no)
    val unavailable = text(R.string.unavailable)

    return when (report) {
        ReportType.STUDENTS -> students.map {
            it.FullName to text(
                R.string.report_student_row_details,
                it.Email,
                if (it.IsActive) yes else no,
                it.College,
                it.Department,
                it.AcademicYear,
                it.PhoneNumber
            )
        }

        ReportType.INSTRUCTORS -> instructors.map {
            it.FullName to text(
                R.string.report_instructor_row_details,
                it.Email,
                if (it.IsActive) yes else no,
                if (it.IsApproved) yes else no,
                it.College ?: "—",
                it.Department ?: "—",
                it.Specialization ?: "—"
            )
        }

        ReportType.COURSES -> courses.map {
            it.CourseName to text(
                R.string.report_course_row_details,
                it.InstructorName,
                it.StudentsCount,
                it.JoinCode,
                if (it.IsActive) yes else no
            )
        }

        ReportType.QUIZZES -> listOf(
            text(R.string.total_quizzes) to (stats?.totalQuizzes?.toString() ?: unavailable),
            text(R.string.average_success_rate) to (
                stats?.averageSuccessRate?.let { "$it%" } ?: unavailable
            ),
            text(R.string.total_students) to (stats?.totalStudents?.toString() ?: unavailable)
        )

        ReportType.OVERALL -> listOf(
            text(R.string.total_students) to (stats?.totalStudents?.toString() ?: unavailable),
            text(R.string.total_instructors) to instructors.size.toString(),
            text(R.string.total_courses) to courses.size.toString(),
            text(R.string.total_quizzes) to (stats?.totalQuizzes?.toString() ?: unavailable),
            text(R.string.average_success_rate) to (
                stats?.averageSuccessRate?.let { "$it%" } ?: unavailable
            ),
            text(R.string.active_instructors) to instructors.count { it.IsActive }.toString(),
            text(R.string.approved_instructors) to instructors.count { it.IsApproved }.toString(),
            text(R.string.active_courses) to courses.count { it.IsActive }.toString()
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
                    stringResource(report.titleRes),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = colorScheme.onSurface
                )
                Text(
                    stringResource(report.descriptionRes),
                    fontSize = 10.sp,
                    color = colorScheme.onSurfaceVariant
                )
            }

            if (selected) {
                Icon(
                    Icons.Default.CheckCircle,

                    contentDescription = stringResource(R.string.selected),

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
    subtitle: String,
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
        sheet.append(cell("A2", subtitle))
        sheet.append("</row>")

        sheet.append("<row r=\"3\">")
        sheet.append(cell("A3", "Name / Metric"))
        sheet.append(cell("B3", "Details / Value"))
        sheet.append("</row>")

        rows.forEachIndexed { index, row ->
            val rowNumber = index + 4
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
    subtitle: String,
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
        val subtitleLayout = android.text.StaticLayout.Builder.obtain(
            subtitle,
            0,
            subtitle.length,
            android.text.TextPaint(subtitlePaint),
            (pageWidth - margin * 2).toInt()
        )
            .setAlignment(android.text.Layout.Alignment.ALIGN_NORMAL)
            .setTextDirection(android.text.TextDirectionHeuristics.FIRSTSTRONG_LTR)
            .setIncludePad(false)
            .build()
        canvas.save()
        canvas.translate(margin, y)
        subtitleLayout.draw(canvas)
        canvas.restore()
        y += subtitleLayout.height + 12f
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

    val chooser = Intent.createChooser(
        intent,
        "Share ${file.name}"
    ).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }

    context.startActivity(chooser)
}


private fun safeFileName(value: String): String {
    return value
        .replace(Regex("[^A-Za-z0-9_-]"), "_")
        .trim('_')
        .ifBlank { "QuizMaster_Report" }
}