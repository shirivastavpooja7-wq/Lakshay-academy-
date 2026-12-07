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
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CurrencyRupee
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.OpenInNew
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.i18n.LocalAppLanguage
import com.example.i18n.LocalAppStrings
import com.example.model.AcademyFormType
import com.example.model.AppLanguage
import com.example.model.FeeRecord
import com.example.model.FormConfig
import com.example.model.FormSubmission
import com.example.model.NoticeItem
import com.example.model.UserProfile
import com.example.model.UserRole
import com.example.ui.components.AcademyContactCard
import com.example.ui.components.ClassGradeSelector
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.LanguageToggleChip
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.components.VoiceMicIconButton
import com.example.ui.theme.CrestCrimson
import com.example.ui.theme.RoyalBlue
import com.example.util.PdfAndShareUtil

@Composable
fun FeesScreen(
    profile: UserProfile,
    fees: List<FeeRecord>,
    students: List<UserProfile>,
    onAddFee: (studentId: String, studentName: String, classId: String, month: String, amount: Long, dueDate: String, status: String, note: String) -> Unit,
    onUpdateFeeStatus: (feeId: String, status: String, note: String) -> Unit,
    onOpenFeeSubmissionForm: () -> Unit
) {
    val strings = LocalAppStrings.current
    val isAdmin = profile.resolvedRole() == UserRole.ADMIN
    var showAddFee by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(title = strings.feeManagement)
            if (isAdmin) {
                Button(
                    onClick = { showAddFee = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_add_fee_button")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Create Fee Invoice")
                }
            } else {
                FilledTonalButton(
                    onClick = onOpenFeeSubmissionForm,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Filled.Description, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Submit Fee Receipt / Confirmation Form")
                }
            }
        }

        if (fees.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Filled.CurrencyRupee,
                    title = strings.feeManagement,
                    subtitle = "No fee invoices recorded yet."
                )
            }
        } else {
            items(fees, key = { it.id }) { fee ->
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column {
                                Text("${fee.monthLabel} — ₹${fee.amountInr}", style = MaterialTheme.typography.titleMedium, color = RoyalBlue)
                                Text("${fee.studentName} • ${fee.classId}", style = MaterialTheme.typography.bodySmall)
                            }
                            StatusPill(label = fee.status, tone = fee.status)
                        }
                        Text("Due Date: ${fee.dueDate} ${if (fee.paymentNote.isNotBlank()) "• ${fee.paymentNote}" else ""}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        if (isAdmin && fee.status != "PAID") {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(onClick = { onUpdateFeeStatus(fee.id, "PAID", "Verified by Admin") }) {
                                    Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Mark Paid")
                                }
                                OutlinedButton(onClick = { onUpdateFeeStatus(fee.id, "OVERDUE", "Reminder sent") }) {
                                    Text("Mark Overdue")
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddFee) {
        AddFeeDialog(
            students = students,
            onDismiss = { showAddFee = false },
            onSave = { stId, stName, cls, month, amt, due, status, note ->
                onAddFee(stId, stName, cls, month, amt, due, status, note)
                showAddFee = false
            }
        )
    }
}

@Composable
fun NoticeBoardScreen(
    profile: UserProfile,
    notices: List<NoticeItem>,
    onPublishNotice: (title: String, body: String, targetRole: String, classId: String, priority: String) -> Unit,
    onFeedback: (String) -> Unit
) {
    val strings = LocalAppStrings.current
    val isStaff = profile.resolvedRole() == UserRole.ADMIN || profile.resolvedRole() == UserRole.TEACHER
    var showPublish by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(title = strings.notices)
            if (isStaff) {
                Button(
                    onClick = { showPublish = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("publish_notice_button")
                ) {
                    Icon(Icons.Filled.Campaign, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Publish Notice")
                }
            }
        }

        if (notices.isEmpty()) {
            item {
                EmptyStateCard(Icons.Filled.Campaign, strings.notices, "No notices published yet.")
            }
        } else {
            items(notices, key = { it.id }) { notice ->
                NoticePreviewCard(notice)
            }
        }
    }

    if (showPublish) {
        PublishNoticeDialog(
            onDismiss = { showPublish = false },
            onPublish = { t, b, role, cls, pri ->
                onPublishNotice(t, b, role, cls, pri)
                showPublish = false
            },
            onFeedback = onFeedback
        )
    }
}

@Composable
fun GoogleFormsHubScreen(
    profile: UserProfile,
    formConfigs: List<FormConfig>,
    formSubmissions: List<FormSubmission>,
    onSaveFormConfig: (AcademyFormType, String, String) -> Unit,
    onSubmitForm: (AcademyFormType, applicantName: String, phone: String, className: String, details: String, amountOrScore: String) -> Unit,
    onUpdateSubmissionStatus: (submissionId: String, status: String) -> Unit,
    onFeedback: (String) -> Unit
) {
    val context = LocalContext.current
    val strings = LocalAppStrings.current
    val isHindi = LocalAppLanguage.current == AppLanguage.HINDI
    val isAdmin = profile.resolvedRole() == UserRole.ADMIN
    val configMap = remember(formConfigs) { formConfigs.associateBy { it.formType } }

    var activeFormToFill by remember { mutableStateOf<AcademyFormType?>(null) }
    var activeFormToConfig by remember { mutableStateOf<AcademyFormType?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(title = strings.googleFormsHub)
            Text(
                text = "Submit forms natively into Lakshya Academy cloud or open Admin-configured Google Form URLs.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        items(AcademyFormType.entries) { formType ->
            val title = strings.formTitle(formType, isHindi)
            val config = configMap[formType.code]
            val hasExternalUrl = !config?.googleFormUrl.isNullOrBlank()

            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                        if (hasExternalUrl) {
                            StatusPill(label = "Google Form Linked", tone = "SUCCESS")
                        }
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { activeFormToFill = formType },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("fill_form_${formType.code.lowercase()}")
                        ) {
                            Text("Fill In-App", maxLines = 1)
                        }
                        if (hasExternalUrl) {
                            OutlinedButton(
                                onClick = {
                                    PdfAndShareUtil.openWebUrl(context, config!!.googleFormUrl)
                                        .onFailure { onFeedback("Could not open Google Form URL.") }
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Google Form", maxLines = 1)
                            }
                        }
                    }
                    if (isAdmin) {
                        TextButton(onClick = { activeFormToConfig = formType }) {
                            Icon(Icons.Filled.Link, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(if (hasExternalUrl) "Edit Google Form URL" else "Attach Google Form URL")
                        }
                    }
                }
            }
        }

        item {
            Spacer(Modifier.height(6.dp))
            SectionHeader(title = if (isAdmin) "All Form Submissions (${formSubmissions.size})" else "My Submissions (${formSubmissions.size})")
        }

        if (formSubmissions.isEmpty()) {
            item {
                EmptyStateCard(Icons.Filled.Description, "No Submissions Yet", "Submitted admission, fee, and feedback forms appear here.")
            }
        } else {
            items(formSubmissions, key = { it.id }) { sub ->
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("${sub.applicantName} • ${sub.formType}", style = MaterialTheme.typography.titleSmall)
                            StatusPill(label = sub.status, tone = sub.status)
                        }
                        Text(sub.details, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        if (sub.phone.isNotBlank() || sub.className.isNotBlank()) {
                            Text("Phone: ${sub.phone}  Class: ${sub.className}", style = MaterialTheme.typography.labelSmall)
                        }
                        if (isAdmin && sub.status == "PENDING") {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                FilledTonalButton(onClick = { onUpdateSubmissionStatus(sub.id, "APPROVED") }) {
                                    Text("Approve")
                                }
                                TextButton(onClick = { onUpdateSubmissionStatus(sub.id, "REVIEWED") }) {
                                    Text("Mark Reviewed")
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    activeFormToFill?.let { ft ->
        FillAcademyFormDialog(
            formType = ft,
            formTitle = strings.formTitle(ft, isHindi),
            defaultName = profile.name,
            defaultPhone = profile.phone,
            defaultClass = profile.classId,
            onDismiss = { activeFormToFill = null },
            onSubmit = { applicant, phone, cls, details, extra ->
                onSubmitForm(ft, applicant, phone, cls, details, extra)
                activeFormToFill = null
            },
            onFeedback = onFeedback
        )
    }

    activeFormToConfig?.let { ft ->
        ConfigureGoogleFormUrlDialog(
            formTitle = strings.formTitle(ft, isHindi),
            initialUrl = configMap[ft.code]?.googleFormUrl.orEmpty(),
            onDismiss = { activeFormToConfig = null },
            onSave = { url ->
                onSaveFormConfig(ft, strings.formTitle(ft, false), url)
                activeFormToConfig = null
            }
        )
    }
}

@Composable
fun AcademyProfileAndContactScreen(
    profile: UserProfile,
    onToggleLanguage: () -> Unit,
    onSignOut: () -> Unit,
    onFeedback: (String) -> Unit
) {
    val strings = LocalAppStrings.current
    val language = LocalAppLanguage.current

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(profile.name, style = MaterialTheme.typography.titleLarge)
                            Text(profile.email, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        StatusPill(label = strings.roleLabel(profile.resolvedRole()), tone = "INFO")
                    }
                    Text(
                        text = "UID: ${profile.uid}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (profile.classId.isNotBlank()) {
                        Text("Class / Batch: ${profile.classId}", style = MaterialTheme.typography.bodySmall)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("${strings.languageLabel}: ${language.label}", style = MaterialTheme.typography.titleSmall)
                        LanguageToggleChip(language = language, onToggle = onToggleLanguage)
                    }
                }
            }
        }

        item {
            SectionHeader(title = strings.contactAcademy)
            AcademyContactCard(onFeedbackMessage = onFeedback)
        }

        item {
            Button(
                onClick = onSignOut,
                colors = ButtonDefaults.buttonColors(containerColor = CrestCrimson),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("sign_out_button"),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(strings.signOut)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AddFeeDialog(
    students: List<UserProfile>,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String, Long, String, String, String) -> Unit
) {
    var selectedStudent by remember { mutableStateOf(students.firstOrNull()) }
    var name by remember { mutableStateOf(selectedStudent?.name.orEmpty()) }
    var month by remember { mutableStateOf("December 2026") }
    var amount by remember { mutableStateOf("2500") }
    var dueDate by remember { mutableStateOf("2026-12-10") }
    var status by remember { mutableStateOf("PENDING") }
    var note by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Create Fee Invoice") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (students.isNotEmpty()) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        students.take(5).forEach { st ->
                            FilterChip(
                                selected = selectedStudent?.uid == st.uid,
                                onClick = { selectedStudent = st; name = st.name },
                                label = { Text(st.name) }
                            )
                        }
                    }
                }
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Student Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = month, onValueChange = { month = it }, label = { Text("Month / Term") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(value = amount, onValueChange = { amount = it }, label = { Text("Amount (₹)") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = dueDate, onValueChange = { dueDate = it }, label = { Text("Due Date") }, singleLine = true, modifier = Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("PENDING", "PAID", "OVERDUE").forEach { s ->
                        FilterChip(selected = status == s, onClick = { status = s }, label = { Text(s) })
                    }
                }
                OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("Payment Note (Optional)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(onClick = {
                val stId = selectedStudent?.uid ?: "student_${name.lowercase().replace(Regex("[^a-z0-9]"), "_")}"
                if (name.isNotBlank() && month.isNotBlank()) {
                    onSave(stId, name, selectedStudent?.classId.orEmpty().ifBlank { "General" }, month, amount.toLongOrNull() ?: 0L, dueDate, status, note)
                }
            }) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PublishNoticeDialog(
    onDismiss: () -> Unit,
    onPublish: (String, String, String, String, String) -> Unit,
    onFeedback: (String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }
    var targetRole by remember { mutableStateOf("ALL") }
    var classId by remember { mutableStateOf("") }
    var priority by remember { mutableStateOf("NORMAL") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Publish Academy Notice") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(value = body, onValueChange = { body = it }, label = { Text("Notice Details") }, minLines = 3, modifier = Modifier.weight(1f))
                    VoiceMicIconButton(
                        onTranscribed = { spoken -> body = if (body.isBlank()) spoken else "$body $spoken" },
                        onError = onFeedback
                    )
                }
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("ALL", "STUDENT", "PARENT", "TEACHER").forEach { r ->
                        FilterChip(selected = targetRole == r, onClick = { targetRole = r }, label = { Text(r) })
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("NORMAL", "URGENT").forEach { p ->
                        FilterChip(selected = priority == p, onClick = { priority = p }, label = { Text(p) })
                    }
                }
                OutlinedTextField(value = classId, onValueChange = { classId = it }, label = { Text("Class (Optional)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            }
        },
        confirmButton = {
            Button(onClick = { if (title.isNotBlank() && body.isNotBlank()) onPublish(title, body, targetRole, classId, priority) }) {
                Text("Publish")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun FillAcademyFormDialog(
    formType: AcademyFormType,
    formTitle: String,
    defaultName: String,
    defaultPhone: String,
    defaultClass: String,
    onDismiss: () -> Unit,
    onSubmit: (String, String, String, String, String) -> Unit,
    onFeedback: (String) -> Unit
) {
    var applicant by remember { mutableStateOf(defaultName) }
    var phone by remember { mutableStateOf(defaultPhone) }
    var className by remember { mutableStateOf(defaultClass.ifBlank { "Class 10" }) }
    var details by remember { mutableStateOf("") }
    var extra by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(formTitle) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(value = applicant, onValueChange = { applicant = it }, label = { Text("Student / Applicant Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Phone Number") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                ClassGradeSelector(
                    selectedClass = className,
                    onSelectClass = { className = it },
                    testTagPrefix = "form_grade"
                )
                OutlinedTextField(value = className, onValueChange = { className = it }, label = { Text("Class / Batch (1st–12th)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                if (formType == AcademyFormType.FEE_SUBMISSION || formType == AcademyFormType.ONLINE_TEST) {
                    OutlinedTextField(
                        value = extra,
                        onValueChange = { extra = it },
                        label = { Text(if (formType == AcademyFormType.FEE_SUBMISSION) "Amount / UPI Ref No." else "Test Name / Score") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(value = details, onValueChange = { details = it }, label = { Text("Details / Remarks") }, minLines = 3, modifier = Modifier.weight(1f))
                    VoiceMicIconButton(
                        onTranscribed = { spoken -> details = if (details.isBlank()) spoken else "$details $spoken" },
                        onError = onFeedback
                    )
                }
            }
        },
        confirmButton = {
            Button(onClick = { if (applicant.isNotBlank() && details.isNotBlank()) onSubmit(applicant, phone, className, details, extra) }) {
                Text("Submit")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun ConfigureGoogleFormUrlDialog(
    formTitle: String,
    initialUrl: String,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    var url by remember { mutableStateOf(initialUrl) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Google Form Link: $formTitle") },
        text = {
            OutlinedTextField(
                value = url,
                onValueChange = { url = it },
                label = { Text("https://docs.google.com/forms/...") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            Button(onClick = { onSave(url) }) { Text("Save URL") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
