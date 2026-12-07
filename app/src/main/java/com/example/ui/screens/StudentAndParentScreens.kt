package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContactEmergency
import androidx.compose.material.icons.filled.CurrencyRupee
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.OndemandVideo
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.i18n.LocalAppStrings
import com.example.model.AcademyClass
import com.example.model.AssignmentSubmission
import com.example.model.AttendanceRecord
import com.example.model.ExamResult
import com.example.model.ExamScheduleItem
import com.example.model.FeeRecord
import com.example.model.HomeworkItem
import com.example.model.NoticeItem
import com.example.model.OnlineTest
import com.example.model.StudyMaterial
import com.example.model.TestAttempt
import com.example.model.TestQuestion
import com.example.model.UserProfile
import com.example.model.UserRole
import com.example.ui.components.ClassGradeSelector
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.KpiMetricCard
import com.example.ui.components.LakshyaHeroBanner
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.components.VoiceMicIconButton
import com.example.ui.theme.AcademicGold
import com.example.ui.theme.CeruleanSky
import com.example.ui.theme.CrestCrimson
import com.example.ui.theme.LaurelEmerald
import com.example.ui.theme.RoyalBlue
import com.example.util.PdfAndShareUtil

fun calculateAttendancePercent(records: List<AttendanceRecord>): Int {
    if (records.isEmpty()) return 0
    val presentCount = records.count { it.status == "PRESENT" || it.status == "LATE" }
    return (presentCount * 100) / records.size
}

private data class KvsDashboardTile(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val accent: Color,
    val testTag: String,
    val onClick: () -> Unit
)

@Composable
fun StudentDashboardScreen(
    profile: UserProfile,
    attendance: List<AttendanceRecord>,
    homework: List<HomeworkItem>,
    exams: List<ExamScheduleItem>,
    results: List<ExamResult>,
    notices: List<NoticeItem>,
    onNavigateLearn: () -> Unit,
    onNavigateAi: () -> Unit,
    onNavigateSchedule: () -> Unit,
    onNavigateProfile: () -> Unit = {},
    onNavigateAcademicsHub: () -> Unit = onNavigateSchedule,
    onNavigateTuitionDiary: () -> Unit = onNavigateLearn,
    onNavigateGallery: () -> Unit = {},
    onNavigateCommunication: () -> Unit = {},
    onNavigateEmergency: () -> Unit = {},
    onNavigateTuitionVideos: () -> Unit = {},
    onNavigateSettings: () -> Unit = {},
    defaultShiftSummary: String = ""
) {
    val strings = LocalAppStrings.current
    val attendancePct = calculateAttendancePercent(attendance)
    val greeting = strings.greetingForHour()
    val shiftText = profile.shiftTiming.ifBlank { defaultShiftSummary.ifBlank { "Regular Tuition Batch" } }
    val lowAttendance = attendance.isNotEmpty() && attendancePct < 75

    var animateIn by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { animateIn = true }

    val kvsTiles = remember(strings, homework.size, results.size, attendancePct) {
        listOf(
            KvsDashboardTile(
                title = strings.studentProfile,
                subtitle = "Tuition & Parent Info",
                icon = Icons.Filled.Person,
                accent = RoyalBlue,
                testTag = "kvs_tile_profile",
                onClick = onNavigateProfile
            ),
            KvsDashboardTile(
                title = strings.navAcademics,
                subtitle = "Calendar, Marks & Rank",
                icon = Icons.Filled.School,
                accent = CeruleanSky,
                testTag = "kvs_tile_academics",
                onClick = onNavigateAcademicsHub
            ),
            KvsDashboardTile(
                title = strings.tuitionDiary,
                subtitle = "${homework.size} Homework & Activities",
                icon = Icons.Filled.Book,
                accent = LaurelEmerald,
                testTag = "kvs_tile_diary",
                onClick = onNavigateTuitionDiary
            ),
            KvsDashboardTile(
                title = strings.tuitionCommunication,
                subtitle = "Complaints & Requests",
                icon = Icons.Filled.Forum,
                accent = AcademicGold,
                testTag = "kvs_tile_communication",
                onClick = onNavigateCommunication
            ),
            KvsDashboardTile(
                title = "${strings.photoGallery} & Video",
                subtitle = "Albums & Tuition Clips",
                icon = Icons.Filled.PhotoLibrary,
                accent = Color(0xFF7C3AED),
                testTag = "kvs_tile_gallery",
                onClick = onNavigateGallery
            ),
            KvsDashboardTile(
                title = strings.emergencyAndTeachers,
                subtitle = "Parents & Subject Faculty",
                icon = Icons.Filled.ContactEmergency,
                accent = CrestCrimson,
                testTag = "kvs_tile_emergency",
                onClick = onNavigateEmergency
            ),
            KvsDashboardTile(
                title = strings.studyNotesPdf,
                subtitle = "PDFs & Online Tests",
                icon = Icons.Filled.MenuBook,
                accent = Color(0xFF0F766E),
                testTag = "student_quick_learn",
                onClick = onNavigateLearn
            ),
            KvsDashboardTile(
                title = strings.navAiTutor,
                subtitle = "Study Helper & Visuals",
                icon = Icons.Filled.AutoAwesome,
                accent = Color(0xFF2563EB),
                testTag = "student_quick_ai",
                onClick = onNavigateAi
            ),
            KvsDashboardTile(
                title = strings.tuitionVideos,
                subtitle = "Recorded Video Lessons",
                icon = Icons.Filled.OndemandVideo,
                accent = Color(0xFFDB2777),
                testTag = "kvs_tile_videos",
                onClick = onNavigateTuitionVideos
            ),
            KvsDashboardTile(
                title = strings.settingsTitle,
                subtitle = "Theme, 50 Languages, Lock",
                icon = Icons.Filled.Settings,
                accent = Color(0xFF475569),
                testTag = "kvs_tile_settings",
                onClick = onNavigateSettings
            )
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // KVS-Inspired Student Greeting Header Card
        item {
            AnimatedVisibility(
                visible = animateIn,
                enter = fadeIn(tween(380)) + slideInVertically(tween(420)) { -it / 4 }
            ) {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(
                                        MaterialTheme.colorScheme.primary,
                                        MaterialTheme.colorScheme.secondary
                                    )
                                )
                            )
                            .padding(18.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Text(
                                        text = "$greeting,",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = Color.White.copy(alpha = 0.88f)
                                    )
                                    Text(
                                        text = profile.name,
                                        style = MaterialTheme.typography.headlineSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White
                                    )
                                    Text(
                                        text = strings.appName,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = Color(0xFFFDE68A),
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(Color.White.copy(alpha = 0.18f))
                                        .clickable(onClick = onNavigateAcademicsHub)
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            text = "$attendancePct%",
                                            style = MaterialTheme.typography.titleLarge,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = Color.White
                                        )
                                        Text(
                                            text = strings.attendance,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White.copy(alpha = 0.9f)
                                        )
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Color.White.copy(alpha = 0.16f))
                                        .padding(horizontal = 10.dp, vertical = 5.dp)
                                ) {
                                    Text(
                                        text = buildString {
                                            append(profile.classId.ifBlank { "Student Batch" })
                                            if (profile.rollNumber.isNotBlank()) append(" • Roll ${profile.rollNumber}")
                                        },
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color.White
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Color.White.copy(alpha = 0.16f))
                                        .padding(horizontal = 10.dp, vertical = 5.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            Icons.Filled.AccessTime,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = shiftText,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = Color.White,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (lowAttendance) {
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onNavigateTuitionDiary)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            Icons.Filled.Warning,
                            contentDescription = "Low attendance alert",
                            tint = MaterialTheme.colorScheme.error
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Low Attendance Alert ($attendancePct%)",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Your tuition attendance is below 75%. Tap to view Tuition Diary & Calendar.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                        }
                    }
                }
            }
        }

        // Live KPI Summary Row
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                KpiMetricCard(
                    title = strings.attendance,
                    value = "$attendancePct%",
                    icon = Icons.Filled.FactCheck,
                    accentColor = if (lowAttendance) CrestCrimson else LaurelEmerald,
                    modifier = Modifier.weight(1f),
                    onClick = onNavigateAcademicsHub
                )
                KpiMetricCard(
                    title = strings.homework,
                    value = "${homework.size}",
                    icon = Icons.Filled.Assignment,
                    accentColor = RoyalBlue,
                    modifier = Modifier.weight(1f),
                    onClick = onNavigateTuitionDiary
                )
                KpiMetricCard(
                    title = "Results",
                    value = "${results.size}",
                    icon = Icons.Filled.EmojiEvents,
                    accentColor = AcademicGold,
                    modifier = Modifier.weight(1f),
                    onClick = onNavigateAcademicsHub
                )
            }
        }

        // KVS-Style Animated Quick-Access Tile Grid
        item {
            SectionHeader(title = "Student Dashboard")
        }

        items(kvsTiles.chunked(2).withIndex().toList(), key = { (idx, _) -> "tile_row_$idx" }) { (rowIdx, rowTiles) ->
            AnimatedVisibility(
                visible = animateIn,
                enter = fadeIn(tween(durationMillis = 320, delayMillis = rowIdx * 65)) +
                    slideInVertically(tween(durationMillis = 360, delayMillis = rowIdx * 65)) { it / 3 }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    rowTiles.forEach { tile ->
                        Card(
                            onClick = tile.onClick,
                            modifier = Modifier
                                .weight(1f)
                                .testTag(tile.testTag),
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            elevation = CardDefaults.cardElevation(defaultElevation = 1.5.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(42.dp)
                                        .clip(CircleShape)
                                        .background(tile.accent.copy(alpha = 0.14f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = tile.icon,
                                        contentDescription = tile.title,
                                        tint = tile.accent,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                                Text(
                                    text = tile.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = tile.subtitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                    if (rowTiles.size == 1) Spacer(Modifier.weight(1f))
                }
            }
        }

        item { SectionHeader(title = strings.notices) }
        if (notices.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Filled.Assignment,
                    title = strings.notices,
                    subtitle = strings.emptyStateTip
                )
            }
        } else {
            items(notices.take(3), key = { it.id }) { notice ->
                NoticePreviewCard(notice)
            }
        }
    }
}

@Composable
fun ParentDashboardScreen(
    profile: UserProfile,
    attendance: List<AttendanceRecord>,
    homework: List<HomeworkItem>,
    results: List<ExamResult>,
    fees: List<FeeRecord>,
    notices: List<NoticeItem>,
    onNavigateProgress: () -> Unit,
    onNavigateFees: () -> Unit,
    onNavigateNoticesForms: () -> Unit,
    onFeedback: (String) -> Unit
) {
    val context = LocalContext.current
    val strings = LocalAppStrings.current
    val attendancePct = calculateAttendancePercent(attendance)
    val pendingFeeTotal = fees.filter { it.status != "PAID" }.sumOf { it.amountInr }
    val childDisplayName = results.firstOrNull()?.studentName
        ?: attendance.firstOrNull()?.studentName
        ?: fees.firstOrNull()?.studentName
        ?: profile.linkedStudentId.ifBlank { "Linked Student" }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            LakshyaHeroBanner(
                greeting = "Namaste, ${profile.name}",
                subtitle = "Child Monitor: $childDisplayName • Lakshya Academy",
                roleBadge = strings.roleParent,
                actionLabel = "Fee Details",
                onActionClick = onNavigateFees
            )
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                KpiMetricCard(
                    title = "Child Attendance",
                    value = "$attendancePct%",
                    icon = Icons.Filled.FactCheck,
                    accentColor = LaurelEmerald,
                    modifier = Modifier.weight(1f),
                    onClick = onNavigateProgress
                )
                KpiMetricCard(
                    title = "Fee Due",
                    value = "₹$pendingFeeTotal",
                    icon = Icons.Filled.CurrencyRupee,
                    accentColor = if (pendingFeeTotal > 0L) CrestCrimson else LaurelEmerald,
                    modifier = Modifier.weight(1f),
                    onClick = onNavigateFees
                )
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                KpiMetricCard(
                    title = "Child Homework",
                    value = "${homework.size}",
                    icon = Icons.Filled.Assignment,
                    accentColor = RoyalBlue,
                    modifier = Modifier.weight(1f),
                    onClick = onNavigateProgress
                )
                KpiMetricCard(
                    title = "Exam Results",
                    value = "${results.size}",
                    icon = Icons.Filled.EmojiEvents,
                    accentColor = AcademicGold,
                    modifier = Modifier.weight(1f),
                    onClick = onNavigateProgress
                )
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = {
                        PdfAndShareUtil.exportProgressReportPdf(
                            context = context,
                            studentName = childDisplayName,
                            classId = profile.classId,
                            attendancePercent = attendancePct,
                            results = results
                        ).onFailure { onFeedback("Could not generate PDF report.") }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("parent_download_report_pdf")
                ) {
                    Icon(Icons.Filled.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Progress PDF", maxLines = 1)
                }
                FilledTonalButton(
                    onClick = onNavigateNoticesForms,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Parent Feedback", maxLines = 1)
                }
            }
        }

        item { SectionHeader(title = "Academy Notices") }
        if (notices.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Filled.Assignment,
                    title = strings.notices,
                    subtitle = strings.emptyStateTip
                )
            }
        } else {
            items(notices.take(3), key = { it.id }) { notice ->
                NoticePreviewCard(notice)
            }
        }
    }
}

@Composable
fun LearningHubScreen(
    profile: UserProfile,
    homework: List<HomeworkItem>,
    submissions: List<AssignmentSubmission>,
    materials: List<StudyMaterial>,
    onlineTests: List<OnlineTest>,
    attempts: List<TestAttempt>,
    onAddHomework: (classId: String, subject: String, title: String, desc: String, dueDate: String) -> Unit,
    onSubmitAssignment: (hwId: String, answer: String, attachmentUrl: String) -> Unit,
    onAddMaterial: (classId: String, subject: String, title: String, content: String, pdfUrl: String) -> Unit,
    onCreateOnlineTest: (title: String, classId: String, subject: String, duration: Long, questions: List<TestQuestion>) -> Unit,
    onSubmitTestAttempt: (testId: String, testTitle: String, score: Long, total: Long) -> Unit,
    onFeedback: (String) -> Unit
) {
    val context = LocalContext.current
    val strings = LocalAppStrings.current
    val isStaff = profile.resolvedRole() == UserRole.ADMIN || profile.resolvedRole() == UserRole.TEACHER
    val isStudent = profile.resolvedRole() == UserRole.STUDENT

    var selectedTab by remember { mutableStateOf("HOMEWORK") }
    var showAddHomework by remember { mutableStateOf(false) }
    var showAddMaterial by remember { mutableStateOf(false) }
    var showCreateTest by remember { mutableStateOf(false) }
    var submittingHw by remember { mutableStateOf<HomeworkItem?>(null) }
    var activeTest by remember { mutableStateOf<OnlineTest?>(null) }

    val submittedHwIds = remember(submissions) { submissions.map { it.homeworkId }.toSet() }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = selectedTab == "HOMEWORK",
                    onClick = { selectedTab = "HOMEWORK" },
                    label = { Text(strings.homework) }
                )
                FilterChip(
                    selected = selectedTab == "NOTES",
                    onClick = { selectedTab = "NOTES" },
                    label = { Text(strings.studyNotesPdf) }
                )
                FilterChip(
                    selected = selectedTab == "TESTS",
                    onClick = { selectedTab = "TESTS" },
                    label = { Text(strings.onlineTests) }
                )
            }
        }

        if (isStaff) {
            item {
                Button(
                    onClick = {
                        when (selectedTab) {
                            "HOMEWORK" -> showAddHomework = true
                            "NOTES" -> showAddMaterial = true
                            else -> showCreateTest = true
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("learning_staff_add_button")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        when (selectedTab) {
                            "HOMEWORK" -> "Upload Homework"
                            "NOTES" -> "Upload Notes & PDF Link"
                            else -> "Create Online MCQ Test"
                        }
                    )
                }
            }
        }

        when (selectedTab) {
            "HOMEWORK" -> {
                if (homework.isEmpty()) {
                    item {
                        EmptyStateCard(
                            icon = Icons.Filled.Assignment,
                            title = strings.homework,
                            subtitle = "No homework posted yet."
                        )
                    }
                } else {
                    items(homework, key = { it.id }) { hw ->
                        val isSubmitted = hw.id in submittedHwIds
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(hw.title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                                    StatusPill(
                                        label = if (isSubmitted) "SUBMITTED" else "Due: ${hw.dueDate}",
                                        tone = if (isSubmitted) "SUCCESS" else "WARNING"
                                    )
                                }
                                Text(
                                    "${hw.subject} • ${hw.classId} • By ${hw.teacherName}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = RoyalBlue
                                )
                                Text(
                                    hw.description,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (isStudent && !isSubmitted) {
                                    FilledTonalButton(
                                        onClick = { submittingHw = hw },
                                        modifier = Modifier.testTag("submit_hw_${hw.id}")
                                    ) {
                                        Icon(Icons.Filled.UploadFile, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text(strings.submitAssignment)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            "NOTES" -> {
                if (materials.isEmpty()) {
                    item {
                        EmptyStateCard(
                            icon = Icons.Filled.MenuBook,
                            title = strings.studyNotesPdf,
                            subtitle = "Study notes and PDF materials uploaded by teachers will appear here."
                        )
                    }
                } else {
                    items(materials, key = { it.id }) { mat ->
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(mat.title, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    "${mat.subject} • ${mat.classId} • By ${mat.uploadedByName}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = CeruleanSky
                                )
                                Text(
                                    mat.contentText,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Button(
                                        onClick = {
                                            PdfAndShareUtil.exportStudyMaterialPdf(context, mat)
                                                .onFailure { onFeedback("Could not export PDF.") }
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("download_pdf_${mat.id}")
                                    ) {
                                        Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text(strings.downloadPdf, maxLines = 1)
                                    }
                                    if (mat.pdfUrl.isNotBlank()) {
                                        OutlinedButton(
                                            onClick = {
                                                PdfAndShareUtil.openWebUrl(context, mat.pdfUrl)
                                                    .onFailure { onFeedback("Invalid PDF URL.") }
                                            },
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Icon(Icons.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text(strings.openPdfLink, maxLines = 1)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            else -> {
                if (onlineTests.isEmpty()) {
                    item {
                        EmptyStateCard(
                            icon = Icons.Filled.Quiz,
                            title = strings.onlineTests,
                            subtitle = "Online MCQ practice tests created by Teachers/Admin will appear here."
                        )
                    }
                } else {
                    items(onlineTests, key = { it.id }) { test ->
                        val pastAttempt = attempts.firstOrNull { it.testId == test.id }
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(test.title, style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        "${test.subject} • ${test.questions.size} Qs • ${test.durationMinutes} min",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    if (pastAttempt != null) {
                                        StatusPill(
                                            label = "Score: ${pastAttempt.score}/${pastAttempt.totalQuestions}",
                                            tone = "SUCCESS"
                                        )
                                    }
                                }
                                if (isStudent) {
                                    Button(onClick = { activeTest = test }) {
                                        Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Text("Start")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddHomework) {
        UploadHomeworkDialog(
            defaultClass = profile.classId.ifBlank { "Class 10" },
            onDismiss = { showAddHomework = false },
            onSave = { cls, sub, title, desc, due ->
                onAddHomework(cls, sub, title, desc, due)
                showAddHomework = false
            },
            onFeedback = onFeedback
        )
    }

    if (showAddMaterial) {
        UploadMaterialDialog(
            defaultClass = profile.classId.ifBlank { "Class 10" },
            onDismiss = { showAddMaterial = false },
            onSave = { cls, sub, title, content, pdfUrl ->
                onAddMaterial(cls, sub, title, content, pdfUrl)
                showAddMaterial = false
            },
            onFeedback = onFeedback
        )
    }

    if (showCreateTest) {
        CreateOnlineTestDialog(
            defaultClass = profile.classId.ifBlank { "Class 10" },
            onDismiss = { showCreateTest = false },
            onSave = { title, cls, sub, duration, questions ->
                onCreateOnlineTest(title, cls, sub, duration, questions)
                showCreateTest = false
            }
        )
    }

    submittingHw?.let { hw ->
        SubmitAssignmentDialog(
            homework = hw,
            onDismiss = { submittingHw = null },
            onSubmit = { ans, url ->
                onSubmitAssignment(hw.id, ans, url)
                submittingHw = null
            },
            onFeedback = onFeedback
        )
    }

    activeTest?.let { test ->
        TakeOnlineTestDialog(
            test = test,
            onDismiss = { activeTest = null },
            onComplete = { score, total ->
                onSubmitTestAttempt(test.id, test.title, score, total)
                activeTest = null
            }
        )
    }
}

@Composable
fun ScheduleAndProgressScreen(
    profile: UserProfile,
    classes: List<AcademyClass>,
    exams: List<ExamScheduleItem>,
    results: List<ExamResult>,
    attendance: List<AttendanceRecord>,
    students: List<UserProfile>,
    onAddExam: (title: String, classId: String, subject: String, date: String, timeSlot: String, maxMarks: Long, syllabus: String) -> Unit,
    onPublishResult: (studentId: String, studentName: String, classId: String, examTitle: String, subject: String, marks: Long, maxMarks: Long, remarks: String) -> Unit,
    onFeedback: (String) -> Unit
) {
    val context = LocalContext.current
    val strings = LocalAppStrings.current
    val isStaff = profile.resolvedRole() == UserRole.ADMIN || profile.resolvedRole() == UserRole.TEACHER

    var selectedTab by remember { mutableStateOf("EXAMS") }
    var showAddExam by remember { mutableStateOf(false) }
    var showAddResult by remember { mutableStateOf(false) }

    val attendancePct = calculateAttendancePercent(attendance)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                FilterChip(selected = selectedTab == "EXAMS", onClick = { selectedTab = "EXAMS" }, label = { Text("Exams") })
                FilterChip(selected = selectedTab == "RESULTS", onClick = { selectedTab = "RESULTS" }, label = { Text("Results") })
                FilterChip(selected = selectedTab == "TIMETABLE", onClick = { selectedTab = "TIMETABLE" }, label = { Text("Classes") })
                FilterChip(selected = selectedTab == "ATTENDANCE", onClick = { selectedTab = "ATTENDANCE" }, label = { Text("Attendance") })
            }
        }

        when (selectedTab) {
            "EXAMS" -> {
                if (isStaff) {
                    item {
                        Button(onClick = { showAddExam = true }, modifier = Modifier.fillMaxWidth()) {
                            Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Schedule Exam")
                        }
                    }
                }
                if (exams.isEmpty()) {
                    item {
                        EmptyStateCard(Icons.Filled.CalendarMonth, strings.examTimetable, "No exams scheduled yet.")
                    }
                } else {
                    items(exams, key = { it.id }) { exam ->
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(exam.title, style = MaterialTheme.typography.titleMedium)
                                    StatusPill(label = exam.examDate, tone = "INFO")
                                }
                                Text("${exam.subject} • ${exam.classId} • ${exam.timeSlot} • Max ${exam.maxMarks}", style = MaterialTheme.typography.bodySmall, color = RoyalBlue)
                                if (exam.syllabus.isNotBlank()) {
                                    Text("Syllabus: ${exam.syllabus}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            }

            "RESULTS" -> {
                item {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (isStaff) {
                            Button(onClick = { showAddResult = true }, modifier = Modifier.weight(1f)) {
                                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Update Marks")
                            }
                        }
                        OutlinedButton(
                            onClick = {
                                PdfAndShareUtil.exportProgressReportPdf(
                                    context = context,
                                    studentName = results.firstOrNull()?.studentName ?: profile.name,
                                    classId = profile.classId,
                                    attendancePercent = attendancePct,
                                    results = results
                                ).onFailure { onFeedback("PDF export failed") }
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Filled.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Report PDF")
                        }
                    }
                }

                if (results.isEmpty()) {
                    item {
                        EmptyStateCard(Icons.Filled.EmojiEvents, strings.resultsReport, "Exam marks & progress reports will appear here.")
                    }
                } else {
                    items(results, key = { it.id }) { res ->
                        val ratio = if (res.maxMarks > 0L) (res.marksObtained.toFloat() / res.maxMarks.toFloat()).coerceIn(0f, 1f) else 0f
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("${res.examTitle} • ${res.subject}", style = MaterialTheme.typography.titleMedium)
                                        Text("${res.studentName} (${res.classId})", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    StatusPill(label = "Grade ${res.grade}", tone = if (ratio >= 0.7f) "SUCCESS" else "WARNING")
                                }
                                LinearProgressIndicator(
                                    progress = { ratio },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp),
                                    color = RoyalBlue
                                )
                                Text(
                                    "${res.marksObtained} / ${res.maxMarks} (${(ratio * 100).toInt()}%) ${if (res.remarks.isNotBlank()) "• ${res.remarks}" else ""}",
                                    style = MaterialTheme.typography.labelMedium
                                )
                            }
                        }
                    }
                }
            }

            "TIMETABLE" -> {
                if (classes.isEmpty()) {
                    item {
                        EmptyStateCard(Icons.Filled.CalendarMonth, strings.classTimetable, "Class timetables will appear once Admin adds classes.")
                    }
                } else {
                    items(classes, key = { it.id }) { cls ->
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(cls.name, style = MaterialTheme.typography.titleMedium, color = RoyalBlue)
                                Text("Teacher: ${cls.teacherName}", style = MaterialTheme.typography.bodySmall)
                                Text(cls.scheduleSummary, style = MaterialTheme.typography.labelMedium)
                                if (cls.timetableSummary.isNotBlank()) {
                                    Text(cls.timetableSummary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            }

            else -> {
                item {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Overall Attendance Rate", style = MaterialTheme.typography.titleMedium)
                                Text("${attendance.size} recorded session(s)", style = MaterialTheme.typography.bodySmall)
                            }
                            Text("$attendancePct%", style = MaterialTheme.typography.headlineMedium, color = RoyalBlue)
                        }
                    }
                }
                if (attendance.isEmpty()) {
                    item {
                        EmptyStateCard(Icons.Filled.FactCheck, strings.attendance, "Daily attendance logs will appear here.")
                    }
                } else {
                    items(attendance, key = { it.id }) { rec ->
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(rec.date, style = MaterialTheme.typography.titleSmall)
                                    Text("${rec.studentName} • ${rec.classId}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                StatusPill(label = rec.status, tone = rec.status)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddExam) {
        AddExamDialog(
            defaultClass = profile.classId.ifBlank { "Class 10" },
            onDismiss = { showAddExam = false },
            onSave = { t, c, s, d, slot, max, syl ->
                onAddExam(t, c, s, d, slot, max, syl)
                showAddExam = false
            }
        )
    }

    if (showAddResult) {
        PublishMarksDialog(
            students = students,
            onDismiss = { showAddResult = false },
            onSave = { stId, stName, cls, ex, sub, marks, max, rem ->
                onPublishResult(stId, stName, cls, ex, sub, marks, max, rem)
                showAddResult = false
            }
        )
    }
}

@Composable
private fun UploadHomeworkDialog(
    defaultClass: String,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String, String) -> Unit,
    onFeedback: (String) -> Unit
) {
    var classId by remember { mutableStateOf(defaultClass) }
    var subject by remember { mutableStateOf("Mathematics") }
    var title by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    var dueDate by remember { mutableStateOf("2026-12-12") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Upload Homework") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ClassGradeSelector(
                    selectedClass = classId,
                    onSelectClass = { classId = it },
                    testTagPrefix = "hw_grade"
                )
                OutlinedTextField(value = classId, onValueChange = { classId = it }, label = { Text("Class / Batch (1st–12th)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = subject, onValueChange = { subject = it }, label = { Text("Subject") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Homework Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Instructions") }, minLines = 2, modifier = Modifier.weight(1f))
                    VoiceMicIconButton(
                        onTranscribed = { spoken -> desc = if (desc.isBlank()) spoken else "$desc $spoken" },
                        onError = onFeedback
                    )
                }
                OutlinedTextField(value = dueDate, onValueChange = { dueDate = it }, label = { Text("Due Date") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(onClick = { if (title.isNotBlank() && desc.isNotBlank()) onSave(classId, subject, title, desc, dueDate) }) {
                Text("Publish")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun UploadMaterialDialog(
    defaultClass: String,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String, String) -> Unit,
    onFeedback: (String) -> Unit
) {
    var classId by remember { mutableStateOf(defaultClass) }
    var subject by remember { mutableStateOf("Science") }
    var title by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }
    var pdfUrl by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Upload Study Notes & PDF") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ClassGradeSelector(
                    selectedClass = classId,
                    onSelectClass = { classId = it },
                    testTagPrefix = "notes_grade"
                )
                OutlinedTextField(value = classId, onValueChange = { classId = it }, label = { Text("Class / Batch (1st–12th)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = subject, onValueChange = { subject = it }, label = { Text("Subject") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Chapter / Topic Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(value = content, onValueChange = { content = it }, label = { Text("Study Notes (Exportable to PDF)") }, minLines = 3, modifier = Modifier.weight(1f))
                    VoiceMicIconButton(
                        onTranscribed = { spoken -> content = if (content.isBlank()) spoken else "$content $spoken" },
                        onError = onFeedback
                    )
                }
                OutlinedTextField(value = pdfUrl, onValueChange = { pdfUrl = it }, label = { Text("Google Drive / PDF Link (Optional)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(onClick = { if (title.isNotBlank() && content.isNotBlank()) onSave(classId, subject, title, content, pdfUrl) }) {
                Text("Upload")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun SubmitAssignmentDialog(
    homework: HomeworkItem,
    onDismiss: () -> Unit,
    onSubmit: (String, String) -> Unit,
    onFeedback: (String) -> Unit
) {
    var answer by remember { mutableStateOf("") }
    var link by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Submit: ${homework.title}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(value = answer, onValueChange = { answer = it }, label = { Text("Your Answer / Notes") }, minLines = 3, modifier = Modifier.weight(1f))
                    VoiceMicIconButton(
                        onTranscribed = { spoken -> answer = if (answer.isBlank()) spoken else "$answer $spoken" },
                        onError = onFeedback
                    )
                }
                OutlinedTextField(value = link, onValueChange = { link = it }, label = { Text("Google Drive / PDF Link (Optional)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(onClick = { if (answer.isNotBlank()) onSubmit(answer, link) }) { Text("Submit") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun CreateOnlineTestDialog(
    defaultClass: String,
    onDismiss: () -> Unit,
    onSave: (String, String, String, Long, List<TestQuestion>) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var classId by remember { mutableStateOf(defaultClass) }
    var subject by remember { mutableStateOf("Science") }
    var qText by remember { mutableStateOf("") }
    var optA by remember { mutableStateOf("") }
    var optB by remember { mutableStateOf("") }
    var optC by remember { mutableStateOf("") }
    var optD by remember { mutableStateOf("") }
    var correctIdx by remember { mutableIntStateOf(0) }
    var addedQuestions by remember { mutableStateOf<List<TestQuestion>>(emptyList()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Create Online MCQ Test (${addedQuestions.size} Qs)") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Test Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                ClassGradeSelector(
                    selectedClass = classId,
                    onSelectClass = { classId = it },
                    testTagPrefix = "test_grade"
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(value = classId, onValueChange = { classId = it }, label = { Text("Class") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = subject, onValueChange = { subject = it }, label = { Text("Subject") }, singleLine = true, modifier = Modifier.weight(1f))
                }
                OutlinedTextField(value = qText, onValueChange = { qText = it }, label = { Text("Question") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(value = optA, onValueChange = { optA = it }, label = { Text("Option A") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = optB, onValueChange = { optB = it }, label = { Text("Option B") }, singleLine = true, modifier = Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(value = optC, onValueChange = { optC = it }, label = { Text("Option C") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = optD, onValueChange = { optD = it }, label = { Text("Option D") }, singleLine = true, modifier = Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("Ans:", style = MaterialTheme.typography.labelMedium)
                    listOf("A", "B", "C", "D").forEachIndexed { idx, lbl ->
                        FilterChip(selected = correctIdx == idx, onClick = { correctIdx = idx }, label = { Text(lbl) })
                    }
                }
                FilledTonalButton(
                    onClick = {
                        if (qText.isNotBlank() && optA.isNotBlank() && optB.isNotBlank()) {
                            val opts = listOf(optA, optB, optC.ifBlank { "Option C" }, optD.ifBlank { "Option D" })
                            addedQuestions = addedQuestions + TestQuestion(qText, opts, correctIdx.toLong())
                            qText = ""; optA = ""; optB = ""; optC = ""; optD = ""
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("+ Add Question to Test")
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank() && addedQuestions.isNotEmpty()) {
                        onSave(title, classId, subject, 15L, addedQuestions)
                    }
                },
                enabled = title.isNotBlank() && addedQuestions.isNotEmpty()
            ) {
                Text("Publish Test")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun TakeOnlineTestDialog(
    test: OnlineTest,
    onDismiss: () -> Unit,
    onComplete: (score: Long, total: Long) -> Unit
) {
    val selectedAnswers = remember { mutableStateMapOf<Int, Int>() }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(test.title) },
        text = {
            LazyColumn(
                modifier = Modifier.height(360.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(test.questions.indices.toList()) { qIdx ->
                    val q = test.questions[qIdx]
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("${qIdx + 1}. ${q.question}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        q.options.forEachIndexed { oIdx, option ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { selectedAnswers[qIdx] = oIdx }
                                    .padding(vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = selectedAnswers[qIdx] == oIdx,
                                    onClick = { selectedAnswers[qIdx] = oIdx }
                                )
                                Text(option, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                var score = 0L
                test.questions.forEachIndexed { idx, q ->
                    if (selectedAnswers[idx]?.toLong() == q.correctIndex) score++
                }
                onComplete(score, test.questions.size.toLong().coerceAtLeast(1L))
            }) {
                Text("Submit Test")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun AddExamDialog(
    defaultClass: String,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String, String, Long, String) -> Unit
) {
    var title by remember { mutableStateOf("Unit Test") }
    var classId by remember { mutableStateOf(defaultClass) }
    var subject by remember { mutableStateOf("Mathematics") }
    var date by remember { mutableStateOf("2026-12-20") }
    var timeSlot by remember { mutableStateOf("4:00 PM - 5:30 PM") }
    var maxMarks by remember { mutableStateOf("50") }
    var syllabus by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Exam Timetable Entry") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Exam Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                ClassGradeSelector(
                    selectedClass = classId,
                    onSelectClass = { classId = it },
                    testTagPrefix = "exam_grade"
                )
                OutlinedTextField(value = classId, onValueChange = { classId = it }, label = { Text("Class / Batch (1st–12th)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = subject, onValueChange = { subject = it }, label = { Text("Subject") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(value = date, onValueChange = { date = it }, label = { Text("Date") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = maxMarks, onValueChange = { maxMarks = it }, label = { Text("Max Marks") }, singleLine = true, modifier = Modifier.weight(1f))
                }
                OutlinedTextField(value = timeSlot, onValueChange = { timeSlot = it }, label = { Text("Time Slot") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = syllabus, onValueChange = { syllabus = it }, label = { Text("Syllabus (Optional)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(onClick = {
                if (title.isNotBlank() && date.isNotBlank()) {
                    onSave(title, classId, subject, date, timeSlot, maxMarks.toLongOrNull() ?: 100L, syllabus)
                }
            }) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PublishMarksDialog(
    students: List<UserProfile>,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String, String, Long, Long, String) -> Unit
) {
    var selectedStudent by remember { mutableStateOf(students.firstOrNull()) }
    var manualName by remember { mutableStateOf(selectedStudent?.name.orEmpty()) }
    var examTitle by remember { mutableStateOf("Unit Test") }
    var subject by remember { mutableStateOf("Mathematics") }
    var marks by remember { mutableStateOf("45") }
    var maxMarks by remember { mutableStateOf("50") }
    var remarks by remember { mutableStateOf("Good performance") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Update Student Marks") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (students.isNotEmpty()) {
                    Text("Select Student", style = MaterialTheme.typography.labelLarge)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        students.take(6).forEach { st ->
                            FilterChip(
                                selected = selectedStudent?.uid == st.uid,
                                onClick = {
                                    selectedStudent = st
                                    manualName = st.name
                                },
                                label = { Text(st.name) }
                            )
                        }
                    }
                }
                OutlinedTextField(value = manualName, onValueChange = { manualName = it }, label = { Text("Student Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = examTitle, onValueChange = { examTitle = it }, label = { Text("Exam Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = subject, onValueChange = { subject = it }, label = { Text("Subject") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(value = marks, onValueChange = { marks = it }, label = { Text("Marks") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = maxMarks, onValueChange = { maxMarks = it }, label = { Text("Out Of") }, singleLine = true, modifier = Modifier.weight(1f))
                }
                OutlinedTextField(value = remarks, onValueChange = { remarks = it }, label = { Text("Remarks") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(onClick = {
                val stId = selectedStudent?.uid ?: "student_${manualName.lowercase().replace(Regex("[^a-z0-9]"), "_")}"
                if (manualName.isNotBlank() && examTitle.isNotBlank()) {
                    onSave(
                        stId,
                        manualName,
                        selectedStudent?.classId.orEmpty().ifBlank { "General" },
                        examTitle,
                        subject,
                        marks.toLongOrNull() ?: 0L,
                        maxMarks.toLongOrNull() ?: 100L,
                        remarks
                    )
                }
            }) { Text("Publish Marks") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
