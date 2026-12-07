package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Reply
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import com.example.model.ComplaintItem
import com.example.model.UserProfile
import com.example.model.UserRole
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill

private val COMPLAINT_CATEGORIES = listOf(
    "ATTENDANCE_PROBLEM" to "Attendance Problem",
    "APP_BUG" to "App Bug",
    "FEE_QUERY" to "Fee Query",
    "CLASS_TIMING" to "Class Timing / Shift",
    "STUDY_MATERIAL" to "Study Material / Notes",
    "GENERAL_REQUEST" to "Other Request"
)

@Composable
fun TuitionCommunicationScreen(
    profile: UserProfile,
    complaints: List<ComplaintItem>,
    initialBugCategory: Boolean = false,
    onSubmitComplaint: (category: String, subject: String, description: String) -> Unit,
    onReplyAndUpdateStatus: (complaintId: String, status: String, reply: String) -> Unit,
    onCloseOwnComplaint: (String) -> Unit
) {
    val strings = LocalAppStrings.current
    val isStaff = profile.resolvedRole() == UserRole.ADMIN || profile.resolvedRole() == UserRole.TEACHER

    var statusFilter by remember { mutableStateOf("ALL") }
    var showCreateDialog by remember { mutableStateOf(false) }
    var preselectedCategory by remember { mutableStateOf("ATTENDANCE_PROBLEM") }
    var replyingTicket by remember { mutableStateOf<ComplaintItem?>(null) }

    LaunchedEffect(initialBugCategory) {
        if (initialBugCategory) {
            preselectedCategory = "APP_BUG"
            showCreateDialog = true
        }
    }

    val activeCount = remember(complaints) { complaints.count { it.status == "ACTIVE" } }
    val resolvedCount = remember(complaints) { complaints.count { it.status == "RESOLVED" } }
    val closedCount = remember(complaints) { complaints.count { it.status == "CLOSED" } }

    val filtered = remember(complaints, statusFilter) {
        if (statusFilter == "ALL") complaints else complaints.filter { it.status == statusFilter }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 88.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                SectionHeader(
                    title = strings.tuitionCommunication,
                    actionLabel = "+ New Request",
                    onActionClick = { showCreateDialog = true }
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item { FilterChip(selected = statusFilter == "ALL", onClick = { statusFilter = "ALL" }, label = { Text("All (${complaints.size})") }) }
                    item { FilterChip(selected = statusFilter == "ACTIVE", onClick = { statusFilter = "ACTIVE" }, label = { Text("Active ($activeCount)") }) }
                    item { FilterChip(selected = statusFilter == "RESOLVED", onClick = { statusFilter = "RESOLVED" }, label = { Text("Resolved ($resolvedCount)") }) }
                    item { FilterChip(selected = statusFilter == "CLOSED", onClick = { statusFilter = "CLOSED" }, label = { Text("Closed ($closedCount)") }) }
                }
            }

            if (filtered.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Filled.Forum,
                        title = strings.tuitionCommunication,
                        subtitle = "Tap the + button below to submit an Attendance Problem, App Bug, or Tuition Request."
                    )
                }
            } else {
                items(filtered, key = { it.id }) { ticket ->
                    val statusTone = when (ticket.status) {
                        "RESOLVED" -> "SUCCESS"
                        "CLOSED" -> "INFO"
                        else -> "WARNING"
                    }
                    val categoryLabel = COMPLAINT_CATEGORIES.firstOrNull { it.first == ticket.category }?.second ?: ticket.category
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(ticket.subject, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                StatusPill(label = ticket.status, tone = statusTone)
                            }
                            Text(
                                "$categoryLabel • ${ticket.studentName}${if (ticket.classId.isNotBlank()) " (${ticket.classId})" else ""}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(ticket.description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)

                            if (ticket.adminReply.isNotBlank()) {
                                Surface(
                                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(
                                            "Reply from ${ticket.repliedByName.ifBlank { "Lakshya Academy" }}",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Text(ticket.adminReply, style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                if (isStaff) {
                                    FilledTonalButton(
                                        onClick = { replyingTicket = ticket },
                                        modifier = Modifier.testTag("reply_complaint_${ticket.id}")
                                    ) {
                                        Icon(Icons.Filled.Reply, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Reply / Status")
                                    }
                                } else if (ticket.status != "CLOSED" && ticket.studentId == profile.uid) {
                                    OutlinedButton(onClick = { onCloseOwnComplaint(ticket.id) }) {
                                        Text("Mark Closed")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Compulsory Plus (+) FAB to submit complaint or request
        FloatingActionButton(
            onClick = { showCreateDialog = true },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(18.dp)
                .testTag("communication_plus_fab")
        ) {
            Icon(Icons.Filled.Add, contentDescription = "Submit Complaint or Request")
        }
    }

    if (showCreateDialog) {
        var category by remember { mutableStateOf(preselectedCategory) }
        var subject by remember { mutableStateOf("") }
        var description by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            title = { Text("Submit Complaint / Request") },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Select Issue Type:", style = MaterialTheme.typography.labelMedium)
                    COMPLAINT_CATEGORIES.chunked(2).forEach { pair ->
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            pair.forEach { (code, label) ->
                                FilterChip(
                                    selected = category == code,
                                    onClick = { category = code },
                                    label = { Text(label, maxLines = 1) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                    OutlinedTextField(
                        value = subject,
                        onValueChange = { subject = it },
                        label = { Text("Subject / Short Title") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("complaint_subject_input")
                    )
                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("Describe your problem or request") },
                        minLines = 3,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("complaint_desc_input")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (subject.isNotBlank() && description.isNotBlank()) {
                            onSubmitComplaint(category, subject, description)
                            showCreateDialog = false
                        }
                    },
                    modifier = Modifier.testTag("complaint_submit_button")
                ) { Text("Submit") }
            },
            dismissButton = { TextButton(onClick = { showCreateDialog = false }) { Text("Cancel") } }
        )
    }

    replyingTicket?.let { ticket ->
        var status by remember { mutableStateOf(ticket.status) }
        var reply by remember { mutableStateOf(ticket.adminReply) }

        AlertDialog(
            onDismissRequest = { replyingTicket = null },
            title = { Text("Update Request Status") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(ticket.subject, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("ACTIVE", "RESOLVED", "CLOSED").forEach { st ->
                            FilterChip(selected = status == st, onClick = { status = st }, label = { Text(st) })
                        }
                    }
                    OutlinedTextField(
                        value = reply,
                        onValueChange = { reply = it },
                        label = { Text("Admin / Teacher Reply") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    onReplyAndUpdateStatus(ticket.id, status, reply)
                    replyingTicket = null
                }) { Text("Save Update") }
            },
            dismissButton = { TextButton(onClick = { replyingTicket = null }) { Text("Cancel") } }
        )
    }
}
