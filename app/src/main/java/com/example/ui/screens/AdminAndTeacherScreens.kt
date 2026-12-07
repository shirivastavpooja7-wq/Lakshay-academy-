package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Class
import androidx.compose.material.icons.filled.CurrencyRupee
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.EditCalendar
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import com.example.model.AcademyClass
import com.example.model.AttendanceRecord
import com.example.model.ExamResult
import com.example.model.FeeRecord
import com.example.model.FormSubmission
import com.example.model.HomeworkItem
import com.example.model.NoticeItem
import com.example.model.StudyMaterial
import com.example.model.UserProfile
import com.example.model.UserRole
import com.example.ui.components.ClassGradeSelector
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.KpiMetricCard
import com.example.ui.components.LakshyaHeroBanner
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.theme.AcademicGold
import com.example.ui.theme.CeruleanSky
import com.example.ui.theme.CrestCrimson
import com.example.ui.theme.LaurelEmerald
import com.example.ui.theme.RoyalBlue
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun AdminDashboardScreen(
    profile: UserProfile,
    directory: List<UserProfile>,
    classes: List<AcademyClass>,
    fees: List<FeeRecord>,
    formSubmissions: List<FormSubmission>,
    notices: List<NoticeItem>,
    onOpenNotifications: () -> Unit,
    onNavigateDirectory: () -> Unit,
    onNavigateAcademics: () -> Unit,
    onNavigateFormsAi: () -> Unit,
    onApproveUser: (UserProfile, UserRole) -> Unit,
    activeComplaintsCount: Int = 0,
    onNavigateGallery: () -> Unit = {},
    onNavigateAcademicsHub: () -> Unit = {},
    onNavigateCommunication: () -> Unit = {},
    onNavigateTuitionDiary: () -> Unit = {},
    onNavigateTeachers: () -> Unit = {},
    onNavigateSettings: () -> Unit = {}
) {
    val strings = LocalAppStrings.current
    val studentCount = directory.count { it.resolvedRole() == UserRole.STUDENT }
    val teacherCount = directory.count { it.resolvedRole() == UserRole.TEACHER }
    val pendingFees = fees.count { it.status != "PAID" }
    val pendingForms = formSubmissions.count { it.status == "PENDING" }
    val pendingApprovals = directory.filter { !it.approved }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            LakshyaHeroBanner(
                greeting = "Namaste, ${profile.name}",
                subtitle = strings.academyAddress,
                roleBadge = strings.roleAdmin,
                actionLabel = strings.sendPushNotification,
                onActionClick = onOpenNotifications
            )
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                KpiMetricCard(
                    title = "Students",
                    value = "$studentCount",
                    icon = Icons.Filled.School,
                    accentColor = RoyalBlue,
                    modifier = Modifier.weight(1f),
                    onClick = onNavigateDirectory
                )
                KpiMetricCard(
                    title = "Teachers",
                    value = "$teacherCount",
                    icon = Icons.Filled.Groups,
                    accentColor = CeruleanSky,
                    modifier = Modifier.weight(1f),
                    onClick = onNavigateDirectory
                )
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                KpiMetricCard(
                    title = "Classes",
                    value = "${classes.size}",
                    icon = Icons.Filled.Class,
                    accentColor = LaurelEmerald,
                    modifier = Modifier.weight(1f),
                    onClick = onNavigateDirectory
                )
                KpiMetricCard(
                    title = "Pending Fees",
                    value = "$pendingFees",
                    icon = Icons.Filled.CurrencyRupee,
                    accentColor = CrestCrimson,
                    modifier = Modifier.weight(1f),
                    onClick = onNavigateAcademics
                )
            }
        }

        item {
            SectionHeader(title = "Admin Control Shortcuts")
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                FilledTonalButton(
                    onClick = onNavigateDirectory,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("admin_shortcut_directory")
                ) {
                    Icon(Icons.Filled.PersonAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Users & Classes", maxLines = 1)
                }
                FilledTonalButton(
                    onClick = onNavigateAcademics,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("admin_shortcut_academics")
                ) {
                    Icon(Icons.Filled.FactCheck, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Fees & Exams", maxLines = 1)
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                FilledTonalButton(
                    onClick = onNavigateGallery,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("admin_shortcut_gallery")
                ) {
                    Icon(Icons.Filled.MenuBook, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Gallery Albums", maxLines = 1)
                }
                FilledTonalButton(
                    onClick = onNavigateAcademicsHub,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("admin_shortcut_test_categories")
                ) {
                    Icon(Icons.Filled.Quiz, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Tests & Syllabus", maxLines = 1)
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = onNavigateCommunication,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("admin_shortcut_communication")
                ) {
                    Text(
                        if (activeComplaintsCount > 0) "Requests ($activeComplaintsCount)" else "Requests",
                        maxLines = 1
                    )
                }
                OutlinedButton(
                    onClick = onNavigateTuitionDiary,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("admin_shortcut_diary")
                ) {
                    Text("Tuition Diary", maxLines = 1)
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = onNavigateTeachers,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("admin_shortcut_teachers")
                ) {
                    Text("Subject Teachers", maxLines = 1)
                }
                OutlinedButton(
                    onClick = onNavigateSettings,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("admin_shortcut_settings")
                ) {
                    Text("App Settings", maxLines = 1)
                }
            }
            Spacer(Modifier.height(8.dp))
            OutlinedButton(
                onClick = onNavigateFormsAi,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("admin_shortcut_forms")
            ) {
                Icon(Icons.Filled.Description, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("${strings.googleFormsHub} ($pendingForms pending) & AI Studio")
            }
        }

        if (pendingApprovals.isNotEmpty()) {
            item { SectionHeader(title = "Pending Role Approvals (${pendingApprovals.size})") }
            items(pendingApprovals, key = { it.uid }) { user ->
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, AcademicGold.copy(alpha = 0.5f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(user.name, style = MaterialTheme.typography.titleMedium)
                            Text(
                                "Requested: ${user.requestedRole} • ${user.email}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Button(onClick = { onApproveUser(user, user.resolvedRequestedRole()) }) {
                            Text("Approve")
                        }
                    }
                }
            }
        }

        item { SectionHeader(title = "Recent Academy Notices") }
        if (notices.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Filled.Campaign,
                    title = strings.notices,
                    subtitle = "Publish your first academy-wide notice from the Academics tab."
                )
            }
        } else {
            items(notices.take(3), key = { it.id }) { notice ->
                NoticePreviewCard(notice)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminDirectoryScreen(
    directory: List<UserProfile>,
    classes: List<AcademyClass>,
    onAddMember: (name: String, email: String, phone: String, role: UserRole, classId: String, roll: String, linkedStudentId: String) -> Unit,
    onUpdateRole: (targetUid: String, role: UserRole, approved: Boolean, classId: String?, linkedStudentId: String?) -> Unit,
    onAddClass: (name: String, teacherName: String, scheduleSummary: String, timetableSummary: String) -> Unit,
    currentAdminUid: String = "",
    onDeleteMember: (UserProfile) -> Unit = {}
) {
    var selectedTab by remember { mutableStateOf("USERS") }
    var roleFilter by remember { mutableStateOf("ALL") }
    var showAddMember by remember { mutableStateOf(false) }
    var showAddClass by remember { mutableStateOf(false) }
    var editingUser by remember { mutableStateOf<UserProfile?>(null) }
    var deletingUser by remember { mutableStateOf<UserProfile?>(null) }

    val filteredUsers = remember(directory, roleFilter) {
        if (roleFilter == "ALL") directory else directory.filter { it.role.equals(roleFilter, true) }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = selectedTab == "USERS",
                    onClick = { selectedTab = "USERS" },
                    label = { Text("Members (${directory.size})") }
                )
                FilterChip(
                    selected = selectedTab == "CLASSES",
                    onClick = { selectedTab = "CLASSES" },
                    label = { Text("Classes (${classes.size})") }
                )
                Spacer(Modifier.weight(1f))
                Button(
                    onClick = {
                        if (selectedTab == "USERS") showAddMember = true else showAddClass = true
                    },
                    modifier = Modifier.testTag("directory_add_button")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(if (selectedTab == "USERS") "Member" else "Class")
                }
            }
        }

        if (selectedTab == "USERS") {
            item {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("ALL", "STUDENT", "TEACHER", "PARENT", "ADMIN").forEach { filter ->
                        FilterChip(
                            selected = roleFilter == filter,
                            onClick = { roleFilter = filter },
                            label = { Text(filter) }
                        )
                    }
                }
            }

            if (filteredUsers.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Filled.Groups,
                        title = "No members found",
                        subtitle = "Tap + Member to add Students, Teachers, or Parents."
                    )
                }
            } else {
                items(filteredUsers, key = { it.uid }) { user ->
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
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(user.name, style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        "${user.email} ${if (user.phone.isNotBlank()) "• ${user.phone}" else ""}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                StatusPill(label = user.role, tone = if (user.approved) "SUCCESS" else "WARNING")
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = buildString {
                                        if (user.classId.isNotBlank()) append("Class: ${user.classId}  ")
                                        if (user.rollNumber.isNotBlank()) append("Roll: ${user.rollNumber}  ")
                                        if (user.linkedStudentId.isNotBlank()) append("Child UID: ${user.linkedStudentId.take(10)}")
                                    }.ifBlank { "ID: ${user.uid.take(12)}" },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.weight(1f)
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    TextButton(onClick = { editingUser = user }) {
                                        Text("Manage Role")
                                    }
                                    if (user.uid != currentAdminUid) {
                                        TextButton(
                                            onClick = { deletingUser = user },
                                            colors = ButtonDefaults.textButtonColors(contentColor = CrestCrimson),
                                            modifier = Modifier.testTag("delete_member_${user.uid}")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Delete,
                                                contentDescription = "Delete ${user.name}",
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(Modifier.width(4.dp))
                                            Text("Delete")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } else {
            if (classes.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Filled.Class,
                        title = "No classes created yet",
                        subtitle = "Add coaching batches and weekly class timetables here."
                    )
                }
            } else {
                items(classes, key = { it.id }) { cls ->
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(cls.name, style = MaterialTheme.typography.titleMedium, color = RoyalBlue)
                            Text("Teacher: ${cls.teacherName}", style = MaterialTheme.typography.bodySmall)
                            Text("Schedule: ${cls.scheduleSummary}", style = MaterialTheme.typography.bodySmall)
                            if (cls.timetableSummary.isNotBlank()) {
                                Text(
                                    cls.timetableSummary,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddMember) {
        AddMemberDialog(
            students = directory.filter { it.resolvedRole() == UserRole.STUDENT },
            onDismiss = { showAddMember = false },
            onSave = { name, email, phone, role, cls, roll, childId ->
                onAddMember(name, email, phone, role, cls, roll, childId)
                showAddMember = false
            }
        )
    }

    if (showAddClass) {
        AddClassDialog(
            onDismiss = { showAddClass = false },
            onSave = { name, teacher, schedule, timetable ->
                onAddClass(name, teacher, schedule, timetable)
                showAddClass = false
            }
        )
    }

    editingUser?.let { target ->
        ManageUserRoleDialog(
            user = target,
            students = directory.filter { it.resolvedRole() == UserRole.STUDENT },
            onDismiss = { editingUser = null },
            onSave = { role, approved, cls, linkedChild ->
                onUpdateRole(target.uid, role, approved, cls, linkedChild)
                editingUser = null
            }
        )
    }

    deletingUser?.let { target ->
        AlertDialog(
            onDismissRequest = { deletingUser = null },
            title = { Text("Delete ${target.role.lowercase().replaceFirstChar { it.uppercase() }}?") },
            text = {
                Text(
                    buildString {
                        append("Are you sure you want to permanently remove ")
                        append(target.name)
                        if (target.classId.isNotBlank()) append(" (${target.classId})")
                        if (target.rollNumber.isNotBlank()) append(", Roll ${target.rollNumber}")
                        append(" from Lakshya Academy?")
                    }
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteMember(target)
                        deletingUser = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CrestCrimson),
                    modifier = Modifier.testTag("confirm_delete_member_button")
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingUser = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun TeacherDashboardScreen(
    profile: UserProfile,
    students: List<UserProfile>,
    homework: List<HomeworkItem>,
    materials: List<StudyMaterial>,
    results: List<ExamResult>,
    notices: List<NoticeItem>,
    onOpenNotifications: () -> Unit,
    onNavigateAttendance: () -> Unit,
    onNavigateAcademics: () -> Unit,
    onNavigateAi: () -> Unit
) {
    val strings = LocalAppStrings.current

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            LakshyaHeroBanner(
                greeting = "Welcome, ${profile.name}",
                subtitle = "Batch: ${profile.classId.ifBlank { "All Assigned Classes" }} • Lakshya Academy",
                roleBadge = strings.roleTeacher,
                actionLabel = strings.sendPushNotification,
                onActionClick = onOpenNotifications
            )
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                KpiMetricCard(
                    title = "Students",
                    value = "${students.size}",
                    icon = Icons.Filled.School,
                    accentColor = RoyalBlue,
                    modifier = Modifier.weight(1f),
                    onClick = onNavigateAttendance
                )
                KpiMetricCard(
                    title = strings.homework,
                    value = "${homework.size}",
                    icon = Icons.Filled.Assignment,
                    accentColor = CeruleanSky,
                    modifier = Modifier.weight(1f),
                    onClick = onNavigateAcademics
                )
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                KpiMetricCard(
                    title = strings.studyNotesPdf,
                    value = "${materials.size}",
                    icon = Icons.Filled.MenuBook,
                    accentColor = LaurelEmerald,
                    modifier = Modifier.weight(1f),
                    onClick = onNavigateAcademics
                )
                KpiMetricCard(
                    title = "Marks Logged",
                    value = "${results.size}",
                    icon = Icons.Filled.Quiz,
                    accentColor = AcademicGold,
                    modifier = Modifier.weight(1f),
                    onClick = onNavigateAcademics
                )
            }
        }

        item {
            SectionHeader(title = "Teacher Quick Actions")
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = onNavigateAttendance,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("teacher_mark_attendance_cta")
                ) {
                    Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Mark Attendance", maxLines = 1)
                }
                FilledTonalButton(
                    onClick = onNavigateAcademics,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Filled.EditCalendar, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Homework / Notes", maxLines = 1)
                }
            }
            Spacer(Modifier.height(8.dp))
            OutlinedButton(
                onClick = onNavigateAi,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Filled.NotificationsActive, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("AI Lesson Helper, Speech Transcriber & Diagrams")
            }
        }

        item { SectionHeader(title = "Class & Academy Notices") }
        if (notices.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Filled.Campaign,
                    title = strings.notices,
                    subtitle = "No class notices published yet."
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
fun StaffAttendanceScreen(
    students: List<UserProfile>,
    attendance: List<AttendanceRecord>,
    onMarkAttendance: (studentId: String, studentName: String, classId: String, date: String, status: String) -> Unit
) {
    val strings = LocalAppStrings.current
    val today = remember { SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date()) }
    var selectedDate by remember { mutableStateOf(today) }
    var classFilter by remember { mutableStateOf("") }

    val recordsByStudentToday = remember(attendance, selectedDate) {
        attendance.filter { it.date == selectedDate }.associateBy { it.studentId }
    }
    val visibleStudents = remember(students, classFilter) {
        if (classFilter.isBlank()) students
        else students.filter { it.classId.contains(classFilter, ignoreCase = true) }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(title = strings.attendance)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = selectedDate,
                    onValueChange = { selectedDate = it },
                    label = { Text("Date (YYYY-MM-DD)") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = classFilter,
                    onValueChange = { classFilter = it },
                    label = { Text("Filter Class") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        if (visibleStudents.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Filled.FactCheck,
                    title = "No students listed yet",
                    subtitle = "Students who sign up or are added by Admin appear here for daily attendance."
                )
            }
        } else {
            items(visibleStudents, key = { it.uid }) { student ->
                val currentStatus = recordsByStudentToday[student.uid]?.status
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(student.name, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    "${student.classId.ifBlank { "General" }} ${if (student.rollNumber.isNotBlank()) "• Roll ${student.rollNumber}" else ""}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (currentStatus != null) {
                                StatusPill(label = currentStatus, tone = currentStatus)
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf("PRESENT" to strings.present, "ABSENT" to strings.absent, "LATE" to strings.late).forEach { (code, label) ->
                                FilterChip(
                                    selected = currentStatus == code,
                                    onClick = {
                                        onMarkAttendance(
                                            student.uid,
                                            student.name,
                                            student.classId.ifBlank { "General" },
                                            selectedDate,
                                            code
                                        )
                                    },
                                    label = { Text(label) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun NoticePreviewCard(notice: NoticeItem) {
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
                Text(notice.title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                StatusPill(
                    label = notice.priority,
                    tone = if (notice.priority == "URGENT") "URGENT" else "INFO"
                )
            }
            Text(
                notice.body,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                "By ${notice.authorName} • Audience: ${notice.targetRole}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AddMemberDialog(
    students: List<UserProfile>,
    onDismiss: () -> Unit,
    onSave: (String, String, String, UserRole, String, String, String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var role by remember { mutableStateOf(UserRole.STUDENT) }
    var classId by remember { mutableStateOf("Class 10") }
    var roll by remember { mutableStateOf("") }
    var linkedChild by remember { mutableStateOf(students.firstOrNull()?.uid.orEmpty()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Academy Member") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    UserRole.entries.forEach { r ->
                        FilterChip(selected = role == r, onClick = { role = r }, label = { Text(r.code) })
                    }
                }
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Full Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email (Optional)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Phone") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                ClassGradeSelector(
                    selectedClass = classId,
                    onSelectClass = { classId = it },
                    testTagPrefix = "add_member_grade"
                )
                OutlinedTextField(value = classId, onValueChange = { classId = it }, label = { Text("Class / Batch (1st–12th)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                if (role == UserRole.STUDENT) {
                    OutlinedTextField(value = roll, onValueChange = { roll = it }, label = { Text("Roll Number") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                }
                if (role == UserRole.PARENT) {
                    OutlinedTextField(value = linkedChild, onValueChange = { linkedChild = it }, label = { Text("Linked Student UID") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                }
            }
        },
        confirmButton = {
            Button(onClick = { if (name.isNotBlank()) onSave(name, email, phone, role, classId, roll, linkedChild) }) {
                Text("Add")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun AddClassDialog(
    onDismiss: () -> Unit,
    onSave: (String, String, String, String) -> Unit
) {
    var name by remember { mutableStateOf("Class 10") }
    var teacher by remember { mutableStateOf("") }
    var schedule by remember { mutableStateOf("Mon-Sat • 4:00 PM - 6:00 PM") }
    var timetable by remember { mutableStateOf("Mon/Wed/Fri: Science | Tue/Thu/Sat: Mathematics") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Create Class & Timetable (1st–12th)") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ClassGradeSelector(
                    selectedClass = name,
                    onSelectClass = { name = it },
                    testTagPrefix = "add_class_grade"
                )
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Class Name (e.g. Class 10 Batch A)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = teacher, onValueChange = { teacher = it }, label = { Text("Lead Teacher Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = schedule, onValueChange = { schedule = it }, label = { Text("Schedule Summary") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = timetable, onValueChange = { timetable = it }, label = { Text("Weekly Timetable Details") }, minLines = 2, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(onClick = { if (name.isNotBlank() && schedule.isNotBlank()) onSave(name, teacher, schedule, timetable) }) {
                Text("Create")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ManageUserRoleDialog(
    user: UserProfile,
    students: List<UserProfile>,
    onDismiss: () -> Unit,
    onSave: (UserRole, Boolean, String?, String?) -> Unit
) {
    var role by remember { mutableStateOf(user.resolvedRole()) }
    var approved by remember { mutableStateOf(user.approved) }
    var classId by remember { mutableStateOf(user.classId) }
    var linkedStudentId by remember { mutableStateOf(user.linkedStudentId) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Manage ${user.name}") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Assign Role", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    UserRole.entries.forEach { r ->
                        FilterChip(selected = role == r, onClick = { role = r }, label = { Text(r.code) })
                    }
                }
                FilterChip(
                    selected = approved,
                    onClick = { approved = !approved },
                    label = { Text(if (approved) "Approved" else "Pending Approval") }
                )
                ClassGradeSelector(
                    selectedClass = classId,
                    onSelectClass = { classId = it },
                    testTagPrefix = "manage_role_grade"
                )
                OutlinedTextField(value = classId, onValueChange = { classId = it }, label = { Text("Class / Batch (1st–12th)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                if (role == UserRole.PARENT) {
                    OutlinedTextField(value = linkedStudentId, onValueChange = { linkedStudentId = it }, label = { Text("Linked Student UID") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    if (students.isNotEmpty()) {
                        Text("Quick Pick Student:", style = MaterialTheme.typography.labelSmall)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            students.take(4).forEach { st ->
                                FilterChip(
                                    selected = linkedStudentId == st.uid,
                                    onClick = { linkedStudentId = st.uid },
                                    label = { Text(st.name) }
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = { onSave(role, approved, classId, linkedStudentId) }) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
