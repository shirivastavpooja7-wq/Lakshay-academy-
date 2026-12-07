package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.i18n.LocalAppStrings
import com.example.model.ACADEMY_CLASSES_1_TO_12
import com.example.model.AchievementItem
import com.example.model.AttendanceRecord
import com.example.model.ExamResult
import com.example.model.SyllabusItem
import com.example.model.TestCategory
import com.example.model.UserProfile
import com.example.model.UserRole
import com.example.ui.components.ClassGradeSelector
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.theme.AcademicGold
import com.example.ui.theme.CrestCrimson
import com.example.ui.theme.LaurelEmerald
import java.text.DateFormatSymbols
import java.util.Calendar
import java.util.Locale

@Composable
fun StudentAcademicsHubScreen(
    profile: UserProfile,
    attendance: List<AttendanceRecord>,
    results: List<ExamResult>,
    testCategories: List<TestCategory>,
    syllabusItems: List<SyllabusItem>,
    achievements: List<AchievementItem>,
    students: List<UserProfile>,
    onAddTestCategory: (name: String, description: String, classId: String) -> Unit,
    onDeleteTestCategory: (String) -> Unit,
    onPublishCategorizedResult: (
        studentId: String,
        studentName: String,
        classId: String,
        examTitle: String,
        subject: String,
        marks: Long,
        maxMarks: Long,
        remarks: String,
        testCategoryId: String,
        testCategoryName: String,
        examPeriod: String
    ) -> Unit,
    onAddSyllabus: (classId: String, subject: String, unitTitle: String, topics: String, termLabel: String, status: String) -> Unit,
    onUpdateSyllabusStatus: (syllabusId: String, newStatus: String) -> Unit,
    onDeleteSyllabus: (String) -> Unit,
    onAddAchievement: (studentId: String, studentName: String, classId: String, title: String, category: String, description: String, awardedDate: String) -> Unit,
    onDeleteAchievement: (String) -> Unit
) {
    val strings = LocalAppStrings.current
    val isStaff = profile.resolvedRole() == UserRole.ADMIN || profile.resolvedRole() == UserRole.TEACHER
    val isAdmin = profile.resolvedRole() == UserRole.ADMIN

    var selectedTab by remember { mutableStateOf("CALENDAR") }
    var showAddCategory by remember { mutableStateOf(false) }
    var showPublishMarks by remember { mutableStateOf(false) }
    var showAddSyllabus by remember { mutableStateOf(false) }
    var showAddAchievement by remember { mutableStateOf(false) }

    // Calendar state — always initializes to current live device year & month (auto-updates 2026 -> 2027, etc.)
    val nowCal = remember { Calendar.getInstance() }
    var calYear by remember { mutableIntStateOf(nowCal.get(Calendar.YEAR)) }
    var calMonth by remember { mutableIntStateOf(nowCal.get(Calendar.MONTH)) }

    // Performance Filters
    var selectedCategoryFilter by remember { mutableStateOf("ALL") }
    var selectedClassFilter by remember { mutableStateOf(if (isStaff) "ALL" else profile.classId.ifBlank { "ALL" }) }
    var selectedPeriodFilter by remember { mutableStateOf("ALL") }
    var viewModeClassWise by remember { mutableStateOf(isStaff) }
    var selectedSyllabusClass by remember { mutableStateOf(if (isStaff) "ALL" else profile.classId.ifBlank { "ALL" }) }

    val availablePeriods = remember(results, calYear) {
        val dynamicPeriods = results.mapNotNull { it.examPeriod.takeIf { p -> p.isNotBlank() } }.distinct().sortedDescending()
        val yearDefaults = listOf(calYear.toString(), (calYear + 1).toString())
        (listOf("ALL") + dynamicPeriods + yearDefaults).distinct()
    }

    Column(modifier = Modifier.fillMaxSize()) {
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                FilterChip(
                    selected = selectedTab == "CALENDAR",
                    onClick = { selectedTab = "CALENDAR" },
                    label = { Text(strings.attendance) },
                    modifier = Modifier.testTag("acad_tab_calendar")
                )
            }
            item {
                FilterChip(
                    selected = selectedTab == "PERFORMANCE",
                    onClick = { selectedTab = "PERFORMANCE" },
                    label = { Text(strings.academicPerformance) },
                    modifier = Modifier.testTag("acad_tab_performance")
                )
            }
            item {
                FilterChip(
                    selected = selectedTab == "SYLLABUS",
                    onClick = { selectedTab = "SYLLABUS" },
                    label = { Text(strings.syllabus) },
                    modifier = Modifier.testTag("acad_tab_syllabus")
                )
            }
            item {
                FilterChip(
                    selected = selectedTab == "ACHIEVEMENTS",
                    onClick = { selectedTab = "ACHIEVEMENTS" },
                    label = { Text(strings.achievements) },
                    modifier = Modifier.testTag("acad_tab_achievements")
                )
            }
        }

        AnimatedContent(targetState = selectedTab, label = "academics_tab") { tab ->
            when (tab) {
                "CALENDAR" -> AttendanceCalendarTab(
                    year = calYear,
                    monthZeroBased = calMonth,
                    attendance = attendance,
                    onChangeMonth = { newYear, newMonth ->
                        calYear = newYear
                        calMonth = newMonth
                    }
                )

                "PERFORMANCE" -> PerformanceTab(
                    isStaff = isStaff,
                    isAdmin = isAdmin,
                    results = results,
                    testCategories = testCategories,
                    selectedCategory = selectedCategoryFilter,
                    onSelectCategory = { selectedCategoryFilter = it },
                    selectedClass = selectedClassFilter,
                    onSelectClass = { selectedClassFilter = it },
                    availablePeriods = availablePeriods,
                    selectedPeriod = selectedPeriodFilter,
                    onSelectPeriod = { selectedPeriodFilter = it },
                    viewModeClassWise = viewModeClassWise,
                    onToggleViewMode = { viewModeClassWise = it },
                    onAddCategory = { showAddCategory = true },
                    onDeleteCategory = onDeleteTestCategory,
                    onPublishMarks = { showPublishMarks = true }
                )

                "SYLLABUS" -> SyllabusTab(
                    isStaff = isStaff,
                    isAdmin = isAdmin,
                    syllabusItems = syllabusItems,
                    selectedClass = selectedSyllabusClass,
                    onSelectClass = { selectedSyllabusClass = it },
                    onAddSyllabus = { showAddSyllabus = true },
                    onCycleStatus = { item ->
                        val next = when (item.status) {
                            "UPCOMING" -> "IN_PROGRESS"
                            "IN_PROGRESS" -> "COMPLETED"
                            else -> "UPCOMING"
                        }
                        onUpdateSyllabusStatus(item.id, next)
                    },
                    onDelete = onDeleteSyllabus
                )

                else -> AchievementsTab(
                    isStaff = isStaff,
                    isAdmin = isAdmin,
                    achievements = achievements,
                    onAddAchievement = { showAddAchievement = true },
                    onDelete = onDeleteAchievement
                )
            }
        }
    }

    if (showAddCategory) {
        var name by remember { mutableStateOf("") }
        var desc by remember { mutableStateOf("") }
        var cls by remember { mutableStateOf("All Classes") }
        AlertDialog(
            onDismissRequest = { showAddCategory = false },
            title = { Text("Create Test Category") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Create your own test type (e.g. Sunday Test, Weekly Test, Monthly Test).", style = MaterialTheme.typography.bodySmall)
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Test Category Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Description (Optional)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = cls, onValueChange = { cls = it }, label = { Text("Class Scope (or All Classes)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (name.isNotBlank()) {
                        onAddTestCategory(name, desc, cls)
                        showAddCategory = false
                    }
                }) { Text("Create") }
            },
            dismissButton = { TextButton(onClick = { showAddCategory = false }) { Text("Cancel") } }
        )
    }

    if (showPublishMarks) {
        PublishCategorizedResultDialog(
            students = students,
            categories = testCategories,
            defaultPeriod = String.format(Locale.US, "%04d-%02d", calYear, calMonth + 1),
            onDismiss = { showPublishMarks = false },
            onSave = { stId, stName, cls, examTitle, subject, marks, maxMarks, remarks, catId, catName, period ->
                onPublishCategorizedResult(stId, stName, cls, examTitle, subject, marks, maxMarks, remarks, catId, catName, period)
                showPublishMarks = false
            }
        )
    }

    if (showAddSyllabus) {
        var classId by remember { mutableStateOf(profile.classId.ifBlank { "Class 10" }) }
        var subject by remember { mutableStateOf("Science") }
        var unitTitle by remember { mutableStateOf("") }
        var topics by remember { mutableStateOf("") }
        var termLabel by remember { mutableStateOf("Session $calYear-${calYear + 1}") }
        var status by remember { mutableStateOf("IN_PROGRESS") }
        AlertDialog(
            onDismissRequest = { showAddSyllabus = false },
            title = { Text("Add Syllabus Unit") },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    ClassGradeSelector(selectedClass = classId, onSelectClass = { classId = it }, testTagPrefix = "syl_grade")
                    OutlinedTextField(value = subject, onValueChange = { subject = it }, label = { Text("Subject") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = unitTitle, onValueChange = { unitTitle = it }, label = { Text("Chapter / Unit Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = topics, onValueChange = { topics = it }, label = { Text("Topics Covered") }, minLines = 3, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = termLabel, onValueChange = { termLabel = it }, label = { Text("Term / Session") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("UPCOMING", "IN_PROGRESS", "COMPLETED").forEach { st ->
                            FilterChip(selected = status == st, onClick = { status = st }, label = { Text(st.replace('_', ' ')) })
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (unitTitle.isNotBlank() && topics.isNotBlank()) {
                        onAddSyllabus(classId, subject, unitTitle, topics, termLabel, status)
                        showAddSyllabus = false
                    }
                }) { Text("Save Syllabus") }
            },
            dismissButton = { TextButton(onClick = { showAddSyllabus = false }) { Text("Cancel") } }
        )
    }

    if (showAddAchievement) {
        var selectedStudent by remember { mutableStateOf(students.firstOrNull { it.resolvedRole() == UserRole.STUDENT } ?: students.firstOrNull()) }
        var title by remember { mutableStateOf("") }
        var category by remember { mutableStateOf("TEST_TOPPER") }
        var desc by remember { mutableStateOf("") }
        var date by remember { mutableStateOf(String.format(Locale.US, "%04d-%02d-%02d", calYear, calMonth + 1, nowCal.get(Calendar.DAY_OF_MONTH))) }
        val studentPool = students.filter { it.resolvedRole() == UserRole.STUDENT }.ifEmpty { students }

        AlertDialog(
            onDismissRequest = { showAddAchievement = false },
            title = { Text("Award Student Achievement") },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Select Student:", style = MaterialTheme.typography.labelMedium)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(studentPool, key = { it.uid.ifBlank { it.id } }) { st ->
                            FilterChip(
                                selected = selectedStudent?.uid == st.uid,
                                onClick = { selectedStudent = st },
                                label = { Text(st.name) }
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("ACADEMIC", "TEST_TOPPER", "ATTENDANCE", "DISCIPLINE").forEach { cat ->
                            FilterChip(selected = category == cat, onClick = { category = cat }, label = { Text(cat.replace('_', ' ').take(10)) })
                        }
                    }
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Achievement Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Details") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = date, onValueChange = { date = it }, label = { Text("Date") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(onClick = {
                    val st = selectedStudent
                    if (st != null && title.isNotBlank()) {
                        onAddAchievement(st.uid.ifBlank { st.id }, st.name, st.classId.ifBlank { "Class 10" }, title, category, desc, date)
                        showAddAchievement = false
                    }
                }) { Text("Award") }
            },
            dismissButton = { TextButton(onClick = { showAddAchievement = false }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun AttendanceCalendarTab(
    year: Int,
    monthZeroBased: Int,
    attendance: List<AttendanceRecord>,
    onChangeMonth: (Int, Int) -> Unit
) {
    val monthNames = remember { DateFormatSymbols(Locale.ENGLISH).months }
    val monthTitle = "${monthNames.getOrElse(monthZeroBased) { "Month" }} $year"

    val firstDayCal = remember(year, monthZeroBased) {
        Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, monthZeroBased)
            set(Calendar.DAY_OF_MONTH, 1)
        }
    }
    val daysInMonth = firstDayCal.getActualMaximum(Calendar.DAY_OF_MONTH)
    val startOffset = firstDayCal.get(Calendar.DAY_OF_WEEK) - 1 // Sunday = 0

    val monthPrefix = String.format(Locale.US, "%04d-%02d", year, monthZeroBased + 1)
    val monthMap = remember(attendance, monthPrefix) {
        attendance.filter { it.date.startsWith(monthPrefix) }
            .associate { rec ->
                val dayNum = rec.date.takeLast(2).toIntOrNull() ?: -1
                dayNum to rec.status
            }
    }
    val monthRecords = remember(attendance, monthPrefix) { attendance.filter { it.date.startsWith(monthPrefix) } }
    val overallPct = calculateAttendancePercent(attendance)
    val monthPct = calculateAttendancePercent(monthRecords)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    // Month & Year Header (auto-rolls across years e.g. Dec 2026 -> Jan 2027)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = {
                                if (monthZeroBased == 0) onChangeMonth(year - 1, 11)
                                else onChangeMonth(year, monthZeroBased - 1)
                            },
                            modifier = Modifier.testTag("calendar_prev_month")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Previous month")
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(monthTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text("Auto-updating Academic Calendar", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        IconButton(
                            onClick = {
                                if (monthZeroBased == 11) onChangeMonth(year + 1, 0)
                                else onChangeMonth(year, monthZeroBased + 1)
                            },
                            modifier = Modifier.testTag("calendar_next_month")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Next month")
                        }
                    }

                    // Quick Year Switcher (e.g. 2025, 2026, 2027, 2028)
                    val baseYear = remember { Calendar.getInstance().get(Calendar.YEAR) }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally)
                    ) {
                        listOf(baseYear - 1, baseYear, baseYear + 1, baseYear + 2).forEach { yr ->
                            FilterChip(
                                selected = year == yr,
                                onClick = { onChangeMonth(yr, monthZeroBased) },
                                label = { Text("$yr") }
                            )
                        }
                    }

                    // Weekday Headers
                    Row(modifier = Modifier.fillMaxWidth()) {
                        listOf("S", "M", "T", "W", "T", "F", "S").forEach { wd ->
                            Text(
                                text = wd,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    // Calendar Grid Rows
                    val totalCells = startOffset + daysInMonth
                    val rows = (totalCells + 6) / 7
                    for (r in 0 until rows) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            for (c in 0 until 7) {
                                val cellIndex = r * 7 + c
                                val dayNum = cellIndex - startOffset + 1
                                if (dayNum in 1..daysInMonth) {
                                    val status = monthMap[dayNum]
                                    val bgColor = when (status) {
                                        "PRESENT" -> LaurelEmerald.copy(alpha = 0.22f)
                                        "ABSENT" -> CrestCrimson.copy(alpha = 0.22f)
                                        "LATE" -> AcademicGold.copy(alpha = 0.25f)
                                        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                                    }
                                    val txtColor = when (status) {
                                        "PRESENT" -> LaurelEmerald
                                        "ABSENT" -> CrestCrimson
                                        "LATE" -> AcademicGold
                                        else -> MaterialTheme.colorScheme.onSurface
                                    }
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .aspectRatio(1f)
                                            .clip(CircleShape)
                                            .background(bgColor),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "$dayNum",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = if (status != null) FontWeight.Bold else FontWeight.Normal,
                                            color = txtColor
                                        )
                                    }
                                } else {
                                    Spacer(Modifier.weight(1f))
                                }
                            }
                        }
                    }

                    // Legend & Stats
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        LegendDot("Present", LaurelEmerald)
                        LegendDot("Absent", CrestCrimson)
                        LegendDot("Late", AcademicGold)
                    }
                }
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Card(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f))
                ) {
                    Column(Modifier.padding(14.dp)) {
                        Text("This Month", style = MaterialTheme.typography.labelMedium)
                        Text("$monthPct%", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Text("${monthRecords.size} session(s)", style = MaterialTheme.typography.labelSmall)
                    }
                }
                Card(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f))
                ) {
                    Column(Modifier.padding(14.dp)) {
                        Text("Overall Attendance", style = MaterialTheme.typography.labelMedium)
                        Text("$overallPct%", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Text("${attendance.size} total session(s)", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }

        item { SectionHeader(title = "Records in $monthTitle") }
        if (monthRecords.isEmpty()) {
            item {
                EmptyStateCard(Icons.Filled.CalendarMonth, monthTitle, "No attendance entries marked for $monthTitle yet.")
            }
        } else {
            items(monthRecords, key = { it.id }) { rec ->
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
                            Text(rec.date, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text("${rec.studentName} • ${rec.classId}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        StatusPill(label = rec.status, tone = rec.status)
                    }
                }
            }
        }
    }
}

@Composable
private fun LegendDot(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(color))
        Text(label, style = MaterialTheme.typography.labelSmall)
    }
}

@Composable
private fun PerformanceTab(
    isStaff: Boolean,
    isAdmin: Boolean,
    results: List<ExamResult>,
    testCategories: List<TestCategory>,
    selectedCategory: String,
    onSelectCategory: (String) -> Unit,
    selectedClass: String,
    onSelectClass: (String) -> Unit,
    availablePeriods: List<String>,
    selectedPeriod: String,
    onSelectPeriod: (String) -> Unit,
    viewModeClassWise: Boolean,
    onToggleViewMode: (Boolean) -> Unit,
    onAddCategory: () -> Unit,
    onDeleteCategory: (String) -> Unit,
    onPublishMarks: () -> Unit
) {
    val filtered = remember(results, selectedCategory, selectedClass, selectedPeriod) {
        results.filter { res ->
            val catMatch = selectedCategory == "ALL" ||
                res.testCategoryId == selectedCategory ||
                res.testCategoryName.equals(selectedCategory, ignoreCase = true)
            val classMatch = selectedClass == "ALL" || res.classId.equals(selectedClass, ignoreCase = true)
            val periodMatch = selectedPeriod == "ALL" ||
                res.examPeriod.contains(selectedPeriod, ignoreCase = true) ||
                res.examTitle.contains(selectedPeriod, ignoreCase = true)
            catMatch && classMatch && periodMatch
        }
    }

    // Class-wise leaderboard ranking by average percentage
    val classWiseSummary = remember(filtered) {
        filtered.groupBy { it.studentId to it.studentName }
            .map { (key, list) ->
                val totalObtained = list.sumOf { it.marksObtained }
                val totalMax = list.sumOf { it.maxMarks }.coerceAtLeast(1L)
                val pct = (totalObtained * 100.0) / totalMax.toDouble()
                Triple(key.second, list.firstOrNull()?.classId.orEmpty(), Pair(pct, list))
            }
            .sortedByDescending { it.third.first }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (isStaff) {
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = onAddCategory,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("perf_add_category_btn")
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Test Category", maxLines = 1)
                    }
                    FilledTonalButton(
                        onClick = onPublishMarks,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("perf_publish_marks_btn")
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Publish Marks", maxLines = 1)
                    }
                }
            }
        }

        // Dynamic Admin-Created Test Categories (NO fixed Pre-Board section)
        item {
            SectionHeader(title = "Test Categories")
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = selectedCategory == "ALL",
                        onClick = { onSelectCategory("ALL") },
                        label = { Text("All Tests") }
                    )
                }
                items(testCategories, key = { it.id }) { cat ->
                    FilterChip(
                        selected = selectedCategory == cat.id,
                        onClick = { onSelectCategory(cat.id) },
                        label = { Text(cat.name) },
                        trailingIcon = if (isAdmin) {
                            {
                                Icon(
                                    Icons.Filled.Delete,
                                    contentDescription = "Delete category",
                                    modifier = Modifier
                                        .size(16.dp)
                                        .clickable { onDeleteCategory(cat.id) }
                                )
                            }
                        } else null
                    )
                }
            }
        }

        // Class & Period Filters + Student-wise / Class-wise toggle
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                item {
                    FilterChip(selected = selectedClass == "ALL", onClick = { onSelectClass("ALL") }, label = { Text("All Classes") })
                }
                items(ACADEMY_CLASSES_1_TO_12) { cls ->
                    FilterChip(selected = selectedClass.equals(cls, ignoreCase = true), onClick = { onSelectClass(cls) }, label = { Text(cls) })
                }
            }
            Spacer(Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(availablePeriods) { period ->
                    FilterChip(
                        selected = selectedPeriod == period,
                        onClick = { onSelectPeriod(period) },
                        label = { Text(if (period == "ALL") "All Periods" else period) }
                    )
                }
            }
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = !viewModeClassWise,
                    onClick = { onToggleViewMode(false) },
                    label = { Text("Student-wise Records") }
                )
                FilterChip(
                    selected = viewModeClassWise,
                    onClick = { onToggleViewMode(true) },
                    label = { Text("Class-wise Ranking") }
                )
            }
        }

        if (filtered.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Filled.TrendingUp,
                    title = "Academic Performance",
                    subtitle = if (isStaff) "Create a Test Category (e.g. Sunday Test, Weekly Test) and publish marks to view student ranks." else "Your test marks, grades, and class position/rank will appear here."
                )
            }
        } else if (viewModeClassWise) {
            items(classWiseSummary.withIndex().toList(), key = { (idx, item) -> "rank_${idx}_${item.first}" }) { (idx, entry) ->
                val rank = idx + 1
                val pct = entry.third.first.toInt()
                val grade = gradeFromPercent(pct)
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, if (rank <= 3) AcademicGold.copy(alpha = 0.5f) else MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.weight(1f)) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(if (rank <= 3) AcademicGold.copy(alpha = 0.2f) else MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("#$rank", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.ExtraBold, color = if (rank <= 3) AcademicGold else MaterialTheme.colorScheme.primary)
                            }
                            Column {
                                Text(entry.first, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text("${entry.second} • ${entry.third.second.size} test(s) • Avg $pct%", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        StatusPill(label = "Grade $grade", tone = if (pct >= 70) "SUCCESS" else "WARNING")
                    }
                }
            }
        } else {
            items(filtered, key = { it.id }) { res ->
                val ratio = if (res.maxMarks > 0L) (res.marksObtained.toFloat() / res.maxMarks.toFloat()).coerceIn(0f, 1f) else 0f
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${res.examTitle} • ${res.subject}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text(
                                    buildString {
                                        append("${res.studentName} (${res.classId})")
                                        if (res.testCategoryName.isNotBlank()) append(" • ${res.testCategoryName}")
                                        if (res.examPeriod.isNotBlank()) append(" • ${res.examPeriod}")
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                if (res.rankPosition > 0L) {
                                    StatusPill(label = "Rank #${res.rankPosition}", tone = "INFO")
                                }
                                StatusPill(label = "Grade ${res.grade}", tone = if (ratio >= 0.7f) "SUCCESS" else "WARNING")
                            }
                        }
                        LinearProgressIndicator(
                            progress = { ratio },
                            modifier = Modifier.fillMaxWidth().height(8.dp)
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
}

@Composable
private fun SyllabusTab(
    isStaff: Boolean,
    isAdmin: Boolean,
    syllabusItems: List<SyllabusItem>,
    selectedClass: String,
    onSelectClass: (String) -> Unit,
    onAddSyllabus: () -> Unit,
    onCycleStatus: (SyllabusItem) -> Unit,
    onDelete: (String) -> Unit
) {
    val filtered = remember(syllabusItems, selectedClass) {
        if (selectedClass == "ALL") syllabusItems
        else syllabusItems.filter { it.classId.equals(selectedClass, ignoreCase = true) }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (isStaff) {
            item {
                Button(onClick = onAddSyllabus, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Add Syllabus Unit")
                }
            }
        }
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                item { FilterChip(selected = selectedClass == "ALL", onClick = { onSelectClass("ALL") }, label = { Text("All Classes") }) }
                items(ACADEMY_CLASSES_1_TO_12) { cls ->
                    FilterChip(selected = selectedClass.equals(cls, ignoreCase = true), onClick = { onSelectClass(cls) }, label = { Text(cls) })
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                EmptyStateCard(Icons.Filled.MenuBook, "Syllabus", "Class-wise syllabus chapters published by Lakshya Academy will appear here.")
            }
        } else {
            items(filtered, key = { it.id }) { item ->
                val tone = when (item.status) {
                    "COMPLETED" -> "SUCCESS"
                    "IN_PROGRESS" -> "INFO"
                    else -> "WARNING"
                }
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(item.unitTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text(
                                    "${item.classId} • ${item.subject}${if (item.termLabel.isNotBlank()) " • ${item.termLabel}" else ""}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            StatusPill(label = item.status.replace('_', ' '), tone = tone)
                        }
                        Text(item.topics, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        if (isStaff) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(onClick = { onCycleStatus(item) }) { Text("Next Status") }
                                if (isAdmin) {
                                    TextButton(onClick = { onDelete(item.id) }) { Text("Delete", color = MaterialTheme.colorScheme.error) }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AchievementsTab(
    isStaff: Boolean,
    isAdmin: Boolean,
    achievements: List<AchievementItem>,
    onAddAchievement: () -> Unit,
    onDelete: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (isStaff) {
            item {
                Button(onClick = onAddAchievement, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Award Student Achievement")
                }
            }
        }
        if (achievements.isEmpty()) {
            item {
                EmptyStateCard(Icons.Filled.EmojiEvents, "Achievements", "Academic awards, test topper honors, and certificates will appear here.")
            }
        } else {
            items(achievements, key = { it.id }) { ach ->
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, AcademicGold.copy(alpha = 0.45f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(AcademicGold.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = AcademicGold)
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text(ach.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                StatusPill(label = ach.category.replace('_', ' '), tone = "WARNING")
                            }
                            Text("${ach.studentName} • ${ach.classId} • ${ach.awardedDate}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                            Text(ach.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        if (isAdmin) {
                            IconButton(onClick = { onDelete(ach.id) }) {
                                Icon(Icons.Filled.Delete, contentDescription = "Delete achievement", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PublishCategorizedResultDialog(
    students: List<UserProfile>,
    categories: List<TestCategory>,
    defaultPeriod: String,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String, String, Long, Long, String, String, String, String) -> Unit
) {
    val studentPool = students.filter { it.resolvedRole() == UserRole.STUDENT }.ifEmpty { students }
    var selectedStudent by remember { mutableStateOf(studentPool.firstOrNull()) }
    var selectedCategory by remember { mutableStateOf(categories.firstOrNull()) }
    var examTitle by remember { mutableStateOf(selectedCategory?.name ?: "Weekly Test") }
    var subject by remember { mutableStateOf("Mathematics") }
    var marks by remember { mutableStateOf("") }
    var maxMarks by remember { mutableStateOf("50") }
    var period by remember { mutableStateOf(defaultPeriod) }
    var remarks by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Publish Test Marks & Rank") },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Student:", style = MaterialTheme.typography.labelMedium)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(studentPool, key = { it.uid.ifBlank { it.id } }) { st ->
                        FilterChip(selected = selectedStudent?.uid == st.uid, onClick = { selectedStudent = st }, label = { Text(st.name) })
                    }
                }
                if (categories.isNotEmpty()) {
                    Text("Test Category:", style = MaterialTheme.typography.labelMedium)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(categories, key = { it.id }) { cat ->
                            FilterChip(
                                selected = selectedCategory?.id == cat.id,
                                onClick = {
                                    selectedCategory = cat
                                    examTitle = cat.name
                                },
                                label = { Text(cat.name) }
                            )
                        }
                    }
                }
                OutlinedTextField(value = examTitle, onValueChange = { examTitle = it }, label = { Text("Test Name (e.g. Sunday Test #1)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = subject, onValueChange = { subject = it }, label = { Text("Subject") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = marks, onValueChange = { marks = it.filter(Char::isDigit) }, label = { Text("Marks") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = maxMarks, onValueChange = { maxMarks = it.filter(Char::isDigit) }, label = { Text("Max Marks") }, singleLine = true, modifier = Modifier.weight(1f))
                }
                OutlinedTextField(value = period, onValueChange = { period = it }, label = { Text("Period (e.g. 2026-12 or 2027-01)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = remarks, onValueChange = { remarks = it }, label = { Text("Remarks (Optional)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(onClick = {
                val st = selectedStudent
                val m = marks.toLongOrNull() ?: return@Button
                val mx = maxMarks.toLongOrNull()?.coerceAtLeast(1L) ?: 100L
                if (st != null && examTitle.isNotBlank()) {
                    onSave(
                        st.uid.ifBlank { st.id },
                        st.name,
                        st.classId.ifBlank { "Class 10" },
                        examTitle,
                        subject,
                        m,
                        mx,
                        remarks,
                        selectedCategory?.id.orEmpty(),
                        selectedCategory?.name.orEmpty(),
                        period
                    )
                }
            }) { Text("Publish") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

private fun gradeFromPercent(pct: Int): String = when {
    pct >= 90 -> "A+"
    pct >= 80 -> "A"
    pct >= 70 -> "B+"
    pct >= 60 -> "B"
    pct >= 45 -> "C"
    else -> "D"
}
