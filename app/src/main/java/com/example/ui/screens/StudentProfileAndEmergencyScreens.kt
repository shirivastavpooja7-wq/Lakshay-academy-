package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.i18n.LocalAppStrings
import com.example.model.AcademyClass
import com.example.model.SubjectTeacher
import com.example.model.UserProfile
import com.example.model.UserRole
import com.example.ui.components.ClassGradeSelector
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.theme.CrestCrimson
import com.example.ui.theme.LaurelEmerald
import com.example.util.ImageEncodeUtil
import com.example.util.PdfAndShareUtil

private const val TUITION_CONTACT_PHONE = "+91 98110 00164"
private const val TUITION_CONTACT_EMAIL = "shirivastavpooja7@gmail.com"

@Composable
fun StudentProfileScreen(
    profile: UserProfile,
    classes: List<AcademyClass>,
    subjectTeachers: List<SubjectTeacher>,
    onUpdateProfile: (
        name: String,
        phone: String,
        classId: String,
        rollNumber: String,
        shiftTiming: String,
        fatherName: String,
        motherName: String,
        fatherPhone: String,
        motherPhone: String,
        permanentAddress: String,
        correspondenceAddress: String,
        tuitionTeacherName: String,
        tuitionTeacherPhone: String
    ) -> Unit,
    onFeedback: (String) -> Unit
) {
    val context = LocalContext.current
    val strings = LocalAppStrings.current
    var showEditDialog by remember { mutableStateOf(false) }

    val matchedClass = remember(classes, profile.classId) {
        classes.firstOrNull { it.name.contains(profile.classId, ignoreCase = true) }
    }
    val primaryTeacher = remember(subjectTeachers, profile.classId) {
        subjectTeachers.firstOrNull {
            it.isPrimaryTuitionTeacher && (it.classId.equals(profile.classId, ignoreCase = true) || it.classId.equals("All Classes", ignoreCase = true))
        } ?: subjectTeachers.firstOrNull { it.isPrimaryTuitionTeacher }
    }

    val effectiveTuitionTeacher = profile.tuitionTeacherName.ifBlank {
        primaryTeacher?.name ?: matchedClass?.teacherName ?: "Assigned by Lakshya Academy"
    }
    val effectiveTeacherPhone = profile.tuitionTeacherPhone.ifBlank { primaryTeacher?.phone.orEmpty() }
    val effectiveShift = profile.shiftTiming.ifBlank { matchedClass?.scheduleSummary ?: "Not set yet" }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Essential Student Header Card (No UBI ID, No Gender, No Blood Group, No Child Selection)
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = profile.name.take(1).uppercase(),
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Column {
                                Text(profile.name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                                Text(
                                    text = buildString {
                                        append(profile.classId.ifBlank { "Class Not Assigned" })
                                        if (profile.rollNumber.isNotBlank()) append(" • Roll ${profile.rollNumber}")
                                    },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(profile.email, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        FilledTonalButton(
                            onClick = { showEditDialog = true },
                            modifier = Modifier.testTag("profile_edit_button")
                        ) {
                            Icon(Icons.Filled.Edit, contentDescription = "Edit profile", modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Edit")
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StatusPill(label = strings.roleLabel(profile.resolvedRole()), tone = "INFO")
                        if (profile.phone.isNotBlank()) {
                            StatusPill(label = profile.phone, tone = "SUCCESS")
                        }
                    }
                }
            }
        }

        // Parents Information
        item {
            SectionHeader(title = "Parents Information")
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    ParentMiniRow(
                        roleLabel = "Father's Full Name",
                        name = profile.fatherName.ifBlank { "Tap Edit to add Father's full name" },
                        phone = profile.fatherPhone,
                        photoBase64 = profile.fatherPhotoBase64
                    )
                    ParentMiniRow(
                        roleLabel = "Mother's Full Name",
                        name = profile.motherName.ifBlank { "Tap Edit to add Mother's full name" },
                        phone = profile.motherPhone,
                        photoBase64 = profile.motherPhotoBase64
                    )
                }
            }
        }

        // Permanent & Correspondence Addresses
        item {
            SectionHeader(title = "Address Details")
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    ProfileDetailRow(
                        icon = Icons.Filled.Home,
                        label = "Permanent Address",
                        value = profile.permanentAddress.ifBlank { "Not added yet" }
                    )
                    ProfileDetailRow(
                        icon = Icons.Filled.LocationOn,
                        label = "Correspondence Address",
                        value = profile.correspondenceAddress.ifBlank { "Not added yet" }
                    )
                }
            }
        }

        // Tuition Details (Replaces School Details & School Class Teacher)
        item {
            SectionHeader(title = strings.tuitionDetails)
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    ProfileDetailRow(icon = Icons.Filled.School, label = "Tuition / Institute", value = strings.appName)
                    ProfileDetailRow(icon = Icons.Filled.Person, label = strings.tuitionTeacher, value = effectiveTuitionTeacher)
                    if (effectiveTeacherPhone.isNotBlank()) {
                        ProfileDetailRow(icon = Icons.Filled.Call, label = "Tuition Teacher Phone", value = effectiveTeacherPhone)
                    }
                    ProfileDetailRow(icon = Icons.Filled.VerifiedUser, label = strings.shiftTimingLabel, value = effectiveShift)
                }
            }
        }

        // Tuition Contact (Replaces School Contact)
        item {
            SectionHeader(title = strings.tuitionContact)
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(strings.appName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Text(strings.academyAddress, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    ProfileDetailRow(icon = Icons.Filled.Call, label = "Contact Number", value = TUITION_CONTACT_PHONE)
                    ProfileDetailRow(icon = Icons.Filled.Email, label = "Email", value = TUITION_CONTACT_EMAIL)

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { dialNumber(context, TUITION_CONTACT_PHONE, onFeedback) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Filled.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Call")
                        }
                        OutlinedButton(
                            onClick = {
                                PdfAndShareUtil.openAcademyLocationInMaps(context)
                                    .onFailure { onFeedback("Unable to open Maps.") }
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Filled.LocationOn, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Maps")
                        }
                    }
                }
            }
        }
    }

    if (showEditDialog) {
        EditStudentProfileDialog(
            profile = profile,
            onDismiss = { showEditDialog = false },
            onSave = { name, phone, cls, roll, shift, fName, mName, fPhone, mPhone, permAddr, corrAddr, tName, tPhone ->
                onUpdateProfile(name, phone, cls, roll, shift, fName, mName, fPhone, mPhone, permAddr, corrAddr, tName, tPhone)
                showEditDialog = false
            }
        )
    }
}

@Composable
fun EmergencyAndTeachersScreen(
    profile: UserProfile,
    subjectTeachers: List<SubjectTeacher>,
    onAddSubjectTeacher: (
        name: String,
        subject: String,
        classId: String,
        phone: String,
        email: String,
        isPrimaryTuitionTeacher: Boolean,
        shiftTiming: String
    ) -> Unit,
    onDeleteSubjectTeacher: (String) -> Unit,
    onFeedback: (String) -> Unit
) {
    val context = LocalContext.current
    val strings = LocalAppStrings.current
    val isStaff = profile.resolvedRole() == UserRole.ADMIN || profile.resolvedRole() == UserRole.TEACHER
    val isAdmin = profile.resolvedRole() == UserRole.ADMIN
    var showAddDialog by remember { mutableStateOf(false) }

    val primaryTeachers = remember(subjectTeachers) { subjectTeachers.filter { it.isPrimaryTuitionTeacher } }
    val otherSubjectTeachers = remember(subjectTeachers) { subjectTeachers.filterNot { it.isPrimaryTuitionTeacher } }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.7f)),
                border = BorderStroke(1.dp, CrestCrimson.copy(alpha = 0.35f))
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Emergency & Tuition Contacts",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                    Text(
                        text = "${strings.appName} Helpdesk • ${strings.academyAddress}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                    Button(
                        onClick = { dialNumber(context, TUITION_CONTACT_PHONE, onFeedback) },
                        modifier = Modifier.testTag("emergency_call_academy")
                    ) {
                        Icon(Icons.Filled.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Call Tuition Office ($TUITION_CONTACT_PHONE)")
                    }
                }
            }
        }

        // Father's & Mother's Emergency Contacts
        item {
            SectionHeader(title = "Father's & Mother's Details")
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    EmergencyParentRow(
                        label = "Father",
                        name = profile.fatherName.ifBlank { "Update in Student Profile / Settings" },
                        phone = profile.fatherPhone,
                        photoBase64 = profile.fatherPhotoBase64,
                        onCall = { if (profile.fatherPhone.isNotBlank()) dialNumber(context, profile.fatherPhone, onFeedback) }
                    )
                    EmergencyParentRow(
                        label = "Mother",
                        name = profile.motherName.ifBlank { "Update in Student Profile / Settings" },
                        phone = profile.motherPhone,
                        photoBase64 = profile.motherPhotoBase64,
                        onCall = { if (profile.motherPhone.isNotBlank()) dialNumber(context, profile.motherPhone, onFeedback) }
                    )
                }
            }
        }

        // Tuition Teacher Section
        item {
            SectionHeader(
                title = strings.tuitionTeacher,
                actionLabel = if (isStaff) "+ Add Teacher" else null,
                onActionClick = if (isStaff) ({ showAddDialog = true }) else null
            )
            if (primaryTeachers.isEmpty() && profile.tuitionTeacherName.isNotBlank()) {
                TeacherDetailCard(
                    name = profile.tuitionTeacherName,
                    subject = "Primary Tuition Teacher",
                    classId = profile.classId.ifBlank { "Tuition Batch" },
                    phone = profile.tuitionTeacherPhone,
                    email = TUITION_CONTACT_EMAIL,
                    shiftTiming = profile.shiftTiming,
                    isPrimary = true,
                    canDelete = false,
                    onCall = { dialNumber(context, profile.tuitionTeacherPhone.ifBlank { TUITION_CONTACT_PHONE }, onFeedback) },
                    onDelete = {}
                )
            }
        }

        items(primaryTeachers, key = { it.id }) { teacher ->
            TeacherDetailCard(
                name = teacher.name,
                subject = teacher.subject,
                classId = teacher.classId,
                phone = teacher.phone,
                email = teacher.email,
                shiftTiming = teacher.shiftTiming,
                isPrimary = true,
                canDelete = isAdmin,
                onCall = { dialNumber(context, teacher.phone.ifBlank { TUITION_CONTACT_PHONE }, onFeedback) },
                onDelete = { onDeleteSubjectTeacher(teacher.id) }
            )
        }

        // Subject Teachers Section
        item { SectionHeader(title = "Subject Teachers") }
        if (otherSubjectTeachers.isEmpty() && primaryTeachers.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Filled.School,
                    title = "Subject Teachers",
                    subtitle = if (isStaff) "Tap + Add Teacher above to publish subject teachers and tuition teachers." else "Subject teacher details added by Lakshya Academy will appear here."
                )
            }
        } else {
            items(otherSubjectTeachers, key = { it.id }) { teacher ->
                TeacherDetailCard(
                    name = teacher.name,
                    subject = teacher.subject,
                    classId = teacher.classId,
                    phone = teacher.phone,
                    email = teacher.email,
                    shiftTiming = teacher.shiftTiming,
                    isPrimary = false,
                    canDelete = isAdmin,
                    onCall = { dialNumber(context, teacher.phone.ifBlank { TUITION_CONTACT_PHONE }, onFeedback) },
                    onDelete = { onDeleteSubjectTeacher(teacher.id) }
                )
            }
        }
    }

    if (showAddDialog) {
        AddSubjectTeacherDialog(
            onDismiss = { showAddDialog = false },
            onSave = { name, subject, cls, phone, email, primary, shift ->
                onAddSubjectTeacher(name, subject, cls, phone, email, primary, shift)
                showAddDialog = false
            }
        )
    }
}

@Composable
private fun ParentMiniRow(
    roleLabel: String,
    name: String,
    phone: String,
    photoBase64: String
) {
    val bmp = remember(photoBase64) { ImageEncodeUtil.decodeBase64ToImageBitmap(photoBase64) }
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        if (bmp != null) {
            Image(
                bitmap = bmp,
                contentDescription = roleLabel,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
            )
        } else {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.secondaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.Person, contentDescription = roleLabel, tint = MaterialTheme.colorScheme.onSecondaryContainer)
            }
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(roleLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            if (phone.isNotBlank()) {
                Text(phone, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
            }
        }
    }
}

@Composable
private fun EmergencyParentRow(
    label: String,
    name: String,
    phone: String,
    photoBase64: String,
    onCall: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Box(modifier = Modifier.weight(1f)) {
            ParentMiniRow(roleLabel = "$label's Name", name = name, phone = phone, photoBase64 = photoBase64)
        }
        if (phone.isNotBlank()) {
            IconButton(onClick = onCall) {
                Icon(Icons.Filled.Call, contentDescription = "Call $label", tint = LaurelEmerald)
            }
        }
    }
}

@Composable
private fun ProfileDetailRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String
) {
    Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
        Column {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
private fun TeacherDetailCard(
    name: String,
    subject: String,
    classId: String,
    phone: String,
    email: String,
    shiftTiming: String,
    isPrimary: Boolean,
    canDelete: Boolean,
    onCall: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, if (isPrimary) MaterialTheme.colorScheme.primary.copy(alpha = 0.4f) else MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    if (isPrimary) StatusPill(label = "Tuition Teacher", tone = "INFO")
                }
                Text("$subject • $classId", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                if (shiftTiming.isNotBlank()) {
                    Text("Shift: $shiftTiming", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                if (phone.isNotBlank()) {
                    Text("Phone: $phone", style = MaterialTheme.typography.bodySmall)
                }
                if (email.isNotBlank()) {
                    Text(email, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Row {
                if (phone.isNotBlank()) {
                    IconButton(onClick = onCall) {
                        Icon(Icons.Filled.Call, contentDescription = "Call $name", tint = LaurelEmerald)
                    }
                }
                if (canDelete) {
                    IconButton(onClick = onDelete) {
                        Icon(Icons.Filled.Delete, contentDescription = "Delete teacher", tint = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    }
}

@Composable
private fun EditStudentProfileDialog(
    profile: UserProfile,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String, String, String, String, String, String, String, String, String, String) -> Unit
) {
    var name by remember { mutableStateOf(profile.name) }
    var phone by remember { mutableStateOf(profile.phone) }
    var classId by remember { mutableStateOf(profile.classId.ifBlank { "Class 10" }) }
    var rollNumber by remember { mutableStateOf(profile.rollNumber) }
    var shiftTiming by remember { mutableStateOf(profile.shiftTiming) }
    var fatherName by remember { mutableStateOf(profile.fatherName) }
    var motherName by remember { mutableStateOf(profile.motherName) }
    var fatherPhone by remember { mutableStateOf(profile.fatherPhone) }
    var motherPhone by remember { mutableStateOf(profile.motherPhone) }
    var permAddr by remember { mutableStateOf(profile.permanentAddress) }
    var corrAddr by remember { mutableStateOf(profile.correspondenceAddress) }
    var teacherName by remember { mutableStateOf(profile.tuitionTeacherName) }
    var teacherPhone by remember { mutableStateOf(profile.tuitionTeacherPhone) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Update Student Profile") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Student Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                ClassGradeSelector(selectedClass = classId, onSelectClass = { classId = it }, testTagPrefix = "profile_grade")
                OutlinedTextField(value = rollNumber, onValueChange = { rollNumber = it }, label = { Text("Roll Number") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = shiftTiming, onValueChange = { shiftTiming = it }, label = { Text("Shift / Timing (e.g., 4:00 PM - 6:00 PM)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Student Contact Phone") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = fatherName, onValueChange = { fatherName = it }, label = { Text("Father's Full Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = fatherPhone, onValueChange = { fatherPhone = it }, label = { Text("Father's Phone") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = motherName, onValueChange = { motherName = it }, label = { Text("Mother's Full Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = motherPhone, onValueChange = { motherPhone = it }, label = { Text("Mother's Phone") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = permAddr, onValueChange = { permAddr = it }, label = { Text("Permanent Address") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = corrAddr, onValueChange = { corrAddr = it }, label = { Text("Correspondence Address") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = teacherName, onValueChange = { teacherName = it }, label = { Text("Tuition Teacher Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = teacherPhone, onValueChange = { teacherPhone = it }, label = { Text("Tuition Teacher Phone") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        onSave(name, phone, classId, rollNumber, shiftTiming, fatherName, motherName, fatherPhone, motherPhone, permAddr, corrAddr, teacherName, teacherPhone)
                    }
                },
                modifier = Modifier.testTag("profile_save_button")
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun AddSubjectTeacherDialog(
    onDismiss: () -> Unit,
    onSave: (String, String, String, String, String, Boolean, String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var subject by remember { mutableStateOf("Mathematics") }
    var classId by remember { mutableStateOf("Class 10") }
    var phone by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var shift by remember { mutableStateOf("Evening 4:00 PM - 6:00 PM") }
    var isPrimary by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Subject / Tuition Teacher") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Teacher Full Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = subject, onValueChange = { subject = it }, label = { Text("Subject") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                ClassGradeSelector(selectedClass = classId, onSelectClass = { classId = it }, testTagPrefix = "teacher_grade")
                OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Phone Number") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email (Optional)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = shift, onValueChange = { shift = it }, label = { Text("Shift / Timing") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = isPrimary, onCheckedChange = { isPrimary = it })
                    Text("Primary Tuition Teacher", style = MaterialTheme.typography.bodyMedium)
                }
            }
        },
        confirmButton = {
            Button(onClick = { if (name.isNotBlank() && subject.isNotBlank()) onSave(name, subject, classId, phone, email, isPrimary, shift) }) {
                Text("Save Teacher")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

private fun dialNumber(context: android.content.Context, rawPhone: String, onFeedback: (String) -> Unit) {
    val cleaned = rawPhone.trim()
    if (cleaned.isBlank()) {
        onFeedback("Phone number not available.")
        return
    }
    try {
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$cleaned"))
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
    } catch (_: Exception) {
        onFeedback("Unable to open phone dialer.")
    }
}
