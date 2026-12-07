package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.EventNote
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.i18n.LocalAppStrings
import com.example.model.AssignmentSubmission
import com.example.model.AttendanceRecord
import com.example.model.DiaryActivity
import com.example.model.HomeworkItem
import com.example.model.UserProfile
import com.example.model.UserRole
import com.example.ui.components.ClassGradeSelector
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.theme.CrestCrimson
import com.example.ui.theme.LaurelEmerald
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun TuitionDiaryScreen(
    profile: UserProfile,
    homework: List<HomeworkItem>,
    submissions: List<AssignmentSubmission>,
    diaryActivities: List<DiaryActivity>,
    attendance: List<AttendanceRecord>,
    students: List<UserProfile>,
    onAddHomework: (classId: String, subject: String, title: String, desc: String, dueDate: String) -> Unit,
    onSubmitAssignment: (hwId: String, answer: String, attachmentUrl: String) -> Unit,
    onAddDiaryActivity: (
        classId: String,
        title: String,
        description: String,
        activityDate: String,
        category: String,
        targetStudentId: String
    ) -> Unit,
    onDeleteDiaryActivity: (String) -> Unit
) {
    val strings = LocalAppStrings.current
    val isStaff = profile.resolvedRole() == UserRole.ADMIN || profile.resolvedRole() == UserRole.TEACHER
    val isAdmin = profile.resolvedRole() == UserRole.ADMIN
    val isStudent = profile.resolvedRole() == UserRole.STUDENT

    var selectedTab by remember { mutableStateOf("HOMEWORK") }
    var showAddActivity by remember { mutableStateOf(false) }
    var showAddHomework by remember { mutableStateOf(false) }
    var submittingHw by remember { mutableStateOf<HomeworkItem?>(null) }

    val submittedIds = remember(submissions) { submissions.map { it.homeworkId }.toSet() }
    val attendancePct = calculateAttendancePercent(attendance)
    val lowAttendanceActivities = remember(diaryActivities) {
        diaryActivities.filter { it.category == "LOW_ATTENDANCE_ALERT" }
    }
    val regularActivities = remember(diaryActivities) {
        diaryActivities.filter { it.category != "LOW_ATTENDANCE_ALERT" }
    }

    // For Staff/Admin: compute students below 75% attendance from real live attendance records
    val lowAttendanceStudents = remember(attendance, students, isStaff) {
        if (!isStaff) emptyList()
        else {
            attendance.groupBy { it.studentId }.mapNotNull { (stId, recs) ->
                val pct = calculateAttendancePercent(recs)
                if (pct < 75) {
                    Triple(stId, recs.firstOrNull()?.studentName ?: stId, pct)
                } else null
            }.sortedBy { it.third }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(title = strings.tuitionDiary)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = selectedTab == "HOMEWORK",
                    onClick = { selectedTab = "HOMEWORK" },
                    label = { Text(strings.homework) },
                    modifier = Modifier.testTag("diary_tab_homework")
                )
                FilterChip(
                    selected = selectedTab == "ACTIVITIES",
                    onClick = { selectedTab = "ACTIVITIES" },
                    label = { Text("Activities") },
                    modifier = Modifier.testTag("diary_tab_activities")
                )
                FilterChip(
                    selected = selectedTab == "ALERTS",
                    onClick = { selectedTab = "ALERTS" },
                    label = { Text("Low Attendance") },
                    modifier = Modifier.testTag("diary_tab_alerts")
                )
            }
        }

        when (selectedTab) {
            "HOMEWORK" -> {
                if (isStaff) {
                    item {
                        Button(onClick = { showAddHomework = true }, modifier = Modifier.fillMaxWidth()) {
                            Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Add Tuition Homework")
                        }
                    }
                }
                if (homework.isEmpty()) {
                    item { EmptyStateCard(Icons.Filled.Assignment, strings.homework, "No tuition homework posted yet.") }
                } else {
                    items(homework, key = { it.id }) { hw ->
                        val done = hw.id in submittedIds
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(hw.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                    StatusPill(label = if (done) "SUBMITTED" else "Due ${hw.dueDate}", tone = if (done) "SUCCESS" else "WARNING")
                                }
                                Text("${hw.subject} • ${hw.classId} • ${hw.teacherName}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                                Text(hw.description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                if (isStudent && !done) {
                                    FilledTonalButton(onClick = { submittingHw = hw }) {
                                        Text(strings.submitAssignment)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            "ACTIVITIES" -> {
                if (isStaff) {
                    item {
                        Button(
                            onClick = { showAddActivity = true },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("diary_add_activity_btn")
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Add Tuition Activity / Diary Note")
                        }
                    }
                }
                if (regularActivities.isEmpty()) {
                    item {
                        EmptyStateCard(
                            icon = Icons.Filled.EventNote,
                            title = "Tuition Activities",
                            subtitle = if (isStaff) "Log daily classroom activities, revision drills, or parent notes." else "Daily tuition activities and notes from your teachers will appear here."
                        )
                    }
                } else {
                    items(regularActivities, key = { it.id }) { act ->
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(act.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                    StatusPill(label = act.activityDate, tone = "INFO")
                                    if (isAdmin) {
                                        IconButton(onClick = { onDeleteDiaryActivity(act.id) }) {
                                            Icon(Icons.Filled.Delete, contentDescription = "Delete activity", tint = MaterialTheme.colorScheme.error)
                                        }
                                    }
                                }
                                Text("${act.classId} • ${act.category.replace('_', ' ')} • By ${act.createdByName}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                                Text(act.description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }

            else -> {
                // Automatic Low Attendance Status Banner
                item {
                    val isLow = attendance.isNotEmpty() && attendancePct < 75
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isLow) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                        ),
                        border = BorderStroke(1.dp, if (isLow) CrestCrimson.copy(alpha = 0.4f) else LaurelEmerald.copy(alpha = 0.4f))
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = if (isLow) Icons.Filled.Warning else Icons.Filled.CheckCircle,
                                contentDescription = null,
                                tint = if (isLow) CrestCrimson else LaurelEmerald,
                                modifier = Modifier.size(30.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (attendance.isEmpty()) "No Attendance Recorded Yet"
                                    else if (isLow) "Low Attendance Alert: $attendancePct%"
                                    else "Good Attendance Standing: $attendancePct%",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                val presentCount = attendance.count { it.status == "PRESENT" }
                                val absentCount = attendance.count { it.status == "ABSENT" }
                                val lateCount = attendance.count { it.status == "LATE" }
                                Text(
                                    text = "Present: $presentCount • Absent: $absentCount • Late: $lateCount (Minimum target: 75%)",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }
                }

                if (isStaff && lowAttendanceStudents.isNotEmpty()) {
                    item { SectionHeader(title = "Students Below 75% Attendance") }
                    items(lowAttendanceStudents, key = { it.first }) { (stId, stName, pct) ->
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, CrestCrimson.copy(alpha = 0.35f))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(stName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text("Current Attendance: $pct%", style = MaterialTheme.typography.bodySmall, color = CrestCrimson)
                                }
                                FilledTonalButton(
                                    onClick = {
                                        val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
                                        onAddDiaryActivity(
                                            profile.classId.ifBlank { "All Classes" },
                                            "Low Attendance Warning — $stName",
                                            "Attendance has dropped to $pct%. Please attend tuition classes regularly to stay above 75%.",
                                            today,
                                            "LOW_ATTENDANCE_ALERT",
                                            stId
                                        )
                                    }
                                ) {
                                    Icon(Icons.Filled.NotificationsActive, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Send Alert")
                                }
                            }
                        }
                    }
                }

                if (lowAttendanceActivities.isNotEmpty()) {
                    item { SectionHeader(title = "Teacher Attendance Alerts") }
                    items(lowAttendanceActivities, key = { it.id }) { alert ->
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.55f))
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(alert.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text(alert.activityDate, style = MaterialTheme.typography.labelSmall)
                                }
                                Text(alert.description, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddActivity) {
        val today = remember { SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date()) }
        var classId by remember { mutableStateOf(profile.classId.ifBlank { "Class 10" }) }
        var title by remember { mutableStateOf("") }
        var desc by remember { mutableStateOf("") }
        var date by remember { mutableStateOf(today) }
        var category by remember { mutableStateOf("CLASS_ACTIVITY") }

        AlertDialog(
            onDismissRequest = { showAddActivity = false },
            title = { Text("Add Tuition Diary Activity") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ClassGradeSelector(selectedClass = classId, onSelectClass = { classId = it }, testTagPrefix = "diary_grade")
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("CLASS_ACTIVITY", "REVISION", "PRACTICAL", "LOW_ATTENDANCE_ALERT").forEach { cat ->
                            FilterChip(
                                selected = category == cat,
                                onClick = { category = cat },
                                label = { Text(cat.replace('_', ' ').take(10), maxLines = 1) }
                            )
                        }
                    }
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Activity / Alert Details") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = date, onValueChange = { date = it }, label = { Text("Date (YYYY-MM-DD)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (title.isNotBlank() && desc.isNotBlank()) {
                        onAddDiaryActivity(classId, title, desc, date, category, "")
                        showAddActivity = false
                    }
                }) { Text("Save Entry") }
            },
            dismissButton = { TextButton(onClick = { showAddActivity = false }) { Text("Cancel") } }
        )
    }

    if (showAddHomework) {
        var classId by remember { mutableStateOf(profile.classId.ifBlank { "Class 10" }) }
        var subject by remember { mutableStateOf("Mathematics") }
        var title by remember { mutableStateOf("") }
        var desc by remember { mutableStateOf("") }
        var dueDate by remember { mutableStateOf("Tomorrow") }
        AlertDialog(
            onDismissRequest = { showAddHomework = false },
            title = { Text("Post Tuition Homework") },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    ClassGradeSelector(selectedClass = classId, onSelectClass = { classId = it }, testTagPrefix = "diary_hw_grade")
                    OutlinedTextField(value = subject, onValueChange = { subject = it }, label = { Text("Subject") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Homework Instructions") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = dueDate, onValueChange = { dueDate = it }, label = { Text("Due Date") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (title.isNotBlank() && desc.isNotBlank()) {
                        onAddHomework(classId, subject, title, desc, dueDate)
                        showAddHomework = false
                    }
                }) { Text("Publish") }
            },
            dismissButton = { TextButton(onClick = { showAddHomework = false }) { Text("Cancel") } }
        )
    }

    submittingHw?.let { hw ->
        var answer by remember { mutableStateOf("") }
        var link by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { submittingHw = null },
            title = { Text("Submit: ${hw.title}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = answer, onValueChange = { answer = it }, label = { Text("Your Answer / Completion Note") }, minLines = 3, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = link, onValueChange = { link = it }, label = { Text("Attachment Link (Optional)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (answer.isNotBlank()) {
                        onSubmitAssignment(hw.id, answer, link)
                        submittingHw = null
                    }
                }) { Text("Submit") }
            },
            dismissButton = { TextButton(onClick = { submittingHw = null }) { Text("Cancel") } }
        )
    }
}
