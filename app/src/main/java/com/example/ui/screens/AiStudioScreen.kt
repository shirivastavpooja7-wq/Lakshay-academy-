package com.example.ui.screens

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AudioFile
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.StopCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.i18n.LocalAppLanguage
import com.example.i18n.LocalAppStrings
import com.example.model.ACADEMY_SUBJECTS
import com.example.model.UserProfile
import com.example.model.UserRole
import com.example.model.normalizeGradeLabel
import com.example.ui.components.ClassGradeSelector
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.components.VoiceMicIconButton
import com.example.ui.theme.CrestCrimson
import com.example.ui.theme.LaurelEmerald
import com.example.ui.theme.RoyalBlue
import com.example.util.PdfAndShareUtil
import com.example.util.VoiceNoteRecorder
import com.example.viewmodel.AiViewModel
import com.example.viewmodel.ImageGenState
import com.example.viewmodel.StreamAiState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AiStudioScreen(
    profile: UserProfile,
    aiViewModel: AiViewModel,
    onSaveTranscriptAsNote: (title: String, subject: String, content: String) -> Unit,
    onFeedback: (String) -> Unit,
    initialTab: String = "CHAT"
) {
    val strings = LocalAppStrings.current
    var selectedMode by remember { mutableStateOf(initialTab) }
    var selectedClass by remember(profile.classId) {
        mutableStateOf(normalizeGradeLabel(profile.classId))
    }

    LaunchedEffect(initialTab) {
        selectedMode = initialTab
    }

    Column(modifier = Modifier.fillMaxSize()) {
        FlowRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            FilterChip(
                selected = selectedMode == "CHAT",
                onClick = { selectedMode = "CHAT" },
                leadingIcon = { Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp)) },
                label = { Text(strings.aiAssistant) },
                modifier = Modifier.testTag("ai_tab_chat")
            )
            FilterChip(
                selected = selectedMode == "STUDY",
                onClick = { selectedMode = "STUDY" },
                leadingIcon = { Icon(Icons.Filled.School, contentDescription = null, modifier = Modifier.size(16.dp)) },
                label = { Text(strings.aiStudyHelper) },
                modifier = Modifier.testTag("ai_tab_study")
            )
            FilterChip(
                selected = selectedMode == "AUDIO",
                onClick = { selectedMode = "AUDIO" },
                leadingIcon = { Icon(Icons.Filled.GraphicEq, contentDescription = null, modifier = Modifier.size(16.dp)) },
                label = { Text(strings.audioTranscriber) },
                modifier = Modifier.testTag("ai_tab_audio")
            )
            FilterChip(
                selected = selectedMode == "IMAGE",
                onClick = { selectedMode = "IMAGE" },
                leadingIcon = { Icon(Icons.Filled.Image, contentDescription = null, modifier = Modifier.size(16.dp)) },
                label = { Text(strings.aiImageStudio) },
                modifier = Modifier.testTag("ai_tab_image")
            )
        }

        Box(modifier = Modifier.weight(1f)) {
            when (selectedMode) {
                "CHAT" -> AiAssistantTab(
                    selectedClass = selectedClass,
                    onSelectClass = { selectedClass = it },
                    aiViewModel = aiViewModel,
                    onFeedback = onFeedback
                )
                "STUDY" -> AiStudyHelperTab(
                    selectedClass = selectedClass,
                    onSelectClass = { selectedClass = it },
                    aiViewModel = aiViewModel,
                    onFeedback = onFeedback
                )
                "AUDIO" -> SpeechAndAudioTab(
                    profile = profile,
                    aiViewModel = aiViewModel,
                    onSaveTranscriptAsNote = onSaveTranscriptAsNote,
                    onFeedback = onFeedback
                )
                else -> AiImageStudioTab(
                    selectedClass = selectedClass,
                    onSelectClass = { selectedClass = it },
                    aiViewModel = aiViewModel,
                    onFeedback = onFeedback
                )
            }
        }
    }
}

@Composable
private fun AiAssistantTab(
    selectedClass: String,
    onSelectClass: (String) -> Unit,
    aiViewModel: AiViewModel,
    onFeedback: (String) -> Unit
) {
    val language = LocalAppLanguage.current
    val strings = LocalAppStrings.current
    val messages by aiViewModel.chatMessages.collectAsStateWithLifecycle()
    val chatState by aiViewModel.chatState.collectAsStateWithLifecycle()
    val listState = rememberLazyListState()
    var input by remember { mutableStateOf("") }
    var lastSentPrompt by remember { mutableStateOf("") }
    val isBusy = chatState is StreamAiState.Loading || chatState is StreamAiState.Streaming

    LaunchedEffect(messages.size, chatState) {
        val total = messages.size + if (chatState !is StreamAiState.Idle) 1 else 0
        if (total > 0) {
            listState.animateScrollToItem(total)
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = strings.aiAssistant,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                StatusPill(label = selectedClass, tone = "INFO")
            }
            if (messages.isNotEmpty()) {
                IconButton(
                    onClick = { aiViewModel.clearChat() },
                    modifier = Modifier.testTag("ai_clear_chat_button")
                ) {
                    Icon(Icons.Filled.DeleteSweep, contentDescription = "Clear chat")
                }
            }
        }

        ClassGradeSelector(
            selectedClass = selectedClass,
            onSelectClass = onSelectClass,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
            testTagPrefix = "ai_chat_grade"
        )

        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (messages.isEmpty() && chatState is StreamAiState.Idle) {
                item {
                    EmptyStateCard(
                        icon = Icons.Filled.AutoAwesome,
                        title = "Ask Lakshya AI Tutor ($selectedClass)",
                        subtitle = "Ask doubts for Class 1st to 12th in Hindi or English for Science, Maths, SST, Physics, Chemistry, or exam prep. Tap the mic to speak!"
                    )
                }
            }

            items(messages, key = { it.id }) { msg ->
                val bg = if (msg.fromUser) RoyalBlue else MaterialTheme.colorScheme.surface
                val fg = if (msg.fromUser) Color.White else MaterialTheme.colorScheme.onSurface
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (msg.fromUser) Arrangement.End else Arrangement.Start
                ) {
                    Card(
                        modifier = Modifier.fillMaxWidth(0.88f),
                        shape = RoundedCornerShape(
                            topStart = 18.dp,
                            topEnd = 18.dp,
                            bottomStart = if (msg.fromUser) 18.dp else 4.dp,
                            bottomEnd = if (msg.fromUser) 4.dp else 18.dp
                        ),
                        colors = CardDefaults.cardColors(containerColor = bg),
                        border = if (msg.fromUser) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Text(
                            text = msg.text,
                            style = MaterialTheme.typography.bodyMedium,
                            color = fg,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                }
            }

            when (val st = chatState) {
                is StreamAiState.Loading -> {
                    item {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.padding(8.dp)
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                            Text("Thinking for $selectedClass...", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
                is StreamAiState.Streaming -> {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(0.9f),
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f))
                        ) {
                            Text(
                                text = st.text,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                    }
                }
                is StreamAiState.Error -> {
                    item {
                        AiErrorCard(
                            message = st.message,
                            onRetry = if (lastSentPrompt.isNotBlank()) {
                                { aiViewModel.sendChatMessage(lastSentPrompt, selectedClass, language) }
                            } else null
                        )
                    }
                }
                else -> Unit
            }
        }

        Surface(
            tonalElevation = 2.dp,
            color = MaterialTheme.colorScheme.surface
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                OutlinedTextField(
                    value = input,
                    onValueChange = { input = it },
                    placeholder = { Text("Ask any $selectedClass doubt...") },
                    maxLines = 3,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("ai_chat_input")
                )
                VoiceMicIconButton(
                    onTranscribed = { spoken ->
                        input = if (input.isBlank()) spoken else "$input $spoken"
                    },
                    onError = onFeedback,
                    testTag = "ai_chat_mic_button"
                )
                IconButton(
                    onClick = {
                        if (input.isNotBlank() && !isBusy) {
                            lastSentPrompt = input.trim()
                            aiViewModel.sendChatMessage(lastSentPrompt, selectedClass, language)
                            input = ""
                        }
                    },
                    enabled = input.isNotBlank() && !isBusy,
                    modifier = Modifier.testTag("ai_chat_send_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = "Send",
                        tint = if (input.isNotBlank() && !isBusy) RoyalBlue else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AiStudyHelperTab(
    selectedClass: String,
    onSelectClass: (String) -> Unit,
    aiViewModel: AiViewModel,
    onFeedback: (String) -> Unit
) {
    val language = LocalAppLanguage.current
    val studyState by aiViewModel.studyState.collectAsStateWithLifecycle()

    var mode by remember { mutableStateOf("EXPLAIN") }
    var subject by remember { mutableStateOf("Science") }
    var topic by remember { mutableStateOf("") }
    val isBusy = studyState is StreamAiState.Loading || studyState is StreamAiState.Streaming

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(title = "AI Study Helper ($selectedClass)")
            ClassGradeSelector(
                selectedClass = selectedClass,
                onSelectClass = onSelectClass,
                testTagPrefix = "ai_study_grade"
            )
        }

        item {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                listOf(
                    "EXPLAIN" to "Explain Concept",
                    "SOLVE" to "Step-by-Step Solve",
                    "QUIZ" to "5-Q Practice Quiz",
                    "SUMMARY" to "Revision Notes"
                ).forEach { (code, label) ->
                    FilterChip(
                        selected = mode == code,
                        onClick = { mode = code },
                        label = { Text(label) }
                    )
                }
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Select Subject",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(ACADEMY_SUBJECTS) { sub ->
                        FilterChip(
                            selected = subject.equals(sub, ignoreCase = true),
                            onClick = { subject = sub },
                            label = { Text(sub) }
                        )
                    }
                }
                OutlinedTextField(
                    value = subject,
                    onValueChange = { subject = it },
                    label = { Text("Subject (Maths, Science, Physics, Hindi...)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        item {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedTextField(
                    value = topic,
                    onValueChange = { topic = it },
                    label = { Text("Topic or Question for $selectedClass") },
                    minLines = 3,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("ai_study_topic_input")
                )
                VoiceMicIconButton(
                    onTranscribed = { spoken ->
                        topic = if (topic.isBlank()) spoken else "$topic $spoken"
                    },
                    onError = onFeedback
                )
            }
        }

        item {
            Button(
                onClick = { aiViewModel.runStudyHelper(mode, selectedClass, subject, topic, language) },
                enabled = topic.isNotBlank() && !isBusy,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("ai_study_generate_button"),
                shape = RoundedCornerShape(14.dp)
            ) {
                if (isBusy) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp)
                    Spacer(Modifier.width(8.dp))
                    Text("Generating for $selectedClass...")
                } else {
                    Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Generate $selectedClass Study Help")
                }
            }
        }

        when (val st = studyState) {
            is StreamAiState.Loading -> {
                item {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.5.dp)
                            Text(
                                text = "Preparing $selectedClass $subject explanation with Gemini...",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            }
            is StreamAiState.Streaming -> {
                item {
                    AiOutputCard(
                        title = "$selectedClass • $subject (Streaming...)",
                        text = st.text,
                        onFeedback = onFeedback
                    )
                }
            }
            is StreamAiState.Success -> {
                item {
                    AiOutputCard(
                        title = "$selectedClass • $subject ($mode)",
                        text = st.text,
                        onFeedback = onFeedback
                    )
                }
            }
            is StreamAiState.Error -> {
                item {
                    AiErrorCard(
                        message = st.message,
                        onRetry = if (topic.isNotBlank()) {
                            { aiViewModel.runStudyHelper(mode, selectedClass, subject, topic, language) }
                        } else null
                    )
                }
            }
            else -> Unit
        }
    }
}

@Composable
private fun SpeechAndAudioTab(
    profile: UserProfile,
    aiViewModel: AiViewModel,
    onSaveTranscriptAsNote: (title: String, subject: String, content: String) -> Unit,
    onFeedback: (String) -> Unit
) {
    val context = LocalContext.current
    val language = LocalAppLanguage.current
    val strings = LocalAppStrings.current
    val scope = rememberCoroutineScope()
    val transcribeState by aiViewModel.transcribeState.collectAsStateWithLifecycle()
    val isStaff = profile.resolvedRole() == UserRole.ADMIN || profile.resolvedRole() == UserRole.TEACHER

    var liveDictationText by remember { mutableStateOf("") }
    var isRecording by remember { mutableStateOf(false) }
    var recordedBytes by remember { mutableStateOf<ByteArray?>(null) }
    var recordedMime by remember { mutableStateOf("audio/mp4") }
    var selectedAudioLabel by remember { mutableStateOf("") }

    val recorder = remember(context) { VoiceNoteRecorder(context) }
    DisposableEffect(Unit) {
        onDispose { recorder.cleanup() }
    }

    val recordPermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            recorder.startRecording().fold(
                onSuccess = {
                    isRecording = true
                    selectedAudioLabel = "Recording live voice note..."
                },
                onFailure = { err ->
                    onFeedback(err.localizedMessage ?: "Failed to start recording.")
                }
            )
        } else {
            onFeedback("Microphone permission is required to record audio.")
        }
    }

    val audioFilePicker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val result = withContext(Dispatchers.IO) {
                    runCatching {
                        val mime = context.contentResolver.getType(uri) ?: "audio/mpeg"
                        val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                            ?: error("Unable to read selected audio file.")
                        bytes to mime
                    }
                }
                result.fold(
                    onSuccess = { (bytes, mime) ->
                        recordedBytes = bytes
                        recordedMime = mime
                        selectedAudioLabel = "Audio file ready (${bytes.size / 1024} KB • $mime)"
                        aiViewModel.transcribeAudioBytes(bytes, mime, language)
                    },
                    onFailure = { err ->
                        onFeedback(err.localizedMessage ?: "Could not load audio file.")
                    }
                )
            }
        }
    }

    val isBusy = transcribeState is StreamAiState.Loading || transcribeState is StreamAiState.Streaming

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Section 1: Instant Live Speech-to-Text Dictation
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Live Speech-to-Text (${language.label})", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "Tap the microphone to convert live Hindi or English speech into text immediately.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        VoiceMicIconButton(
                            onTranscribed = { spoken ->
                                liveDictationText = if (liveDictationText.isBlank()) spoken else "$liveDictationText\n$spoken"
                            },
                            onError = onFeedback,
                            testTag = "speech_live_mic_button"
                        )
                    }
                    OutlinedTextField(
                        value = liveDictationText,
                        onValueChange = { liveDictationText = it },
                        label = { Text("Dictated Text") },
                        minLines = 3,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("live_dictation_textfield")
                    )
                    if (liveDictationText.isNotBlank()) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = {
                                copyTextToClipboard(context, "Dictation", liveDictationText)
                                onFeedback("Copied to clipboard!")
                            }) {
                                Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Copy")
                            }
                            if (isStaff) {
                                FilledTonalButton(onClick = {
                                    onSaveTranscriptAsNote("Voice Dictation Notes", "Class Notes", liveDictationText)
                                }) {
                                    Icon(Icons.Filled.BookmarkAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(strings.saveAsStudyNote)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Section 2: Audio File & Voice Note Transcription with Gemini AI
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Audio-to-Text Transcriber (Gemini)", style = MaterialTheme.typography.titleMedium)
                        if (isRecording) {
                            StatusPill(label = "REC", tone = "URGENT")
                        }
                    }
                    Text(
                        "Record a classroom lecture or pick an audio file (MP3, WAV, M4A, AAC) to transcribe and summarize automatically.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                if (isRecording) {
                                    isRecording = false
                                    val file = recorder.stopRecording()
                                    if (file != null) {
                                        scope.launch {
                                            val bytes = withContext(Dispatchers.IO) { file.readBytes() }
                                            recordedBytes = bytes
                                            recordedMime = "audio/mp4"
                                            selectedAudioLabel = "Recorded clip (${bytes.size / 1024} KB)"
                                            aiViewModel.transcribeAudioBytes(bytes, "audio/mp4", language)
                                        }
                                    } else {
                                        onFeedback("Recording was too short or empty.")
                                    }
                                } else {
                                    val granted = ContextCompat.checkSelfPermission(
                                        context,
                                        Manifest.permission.RECORD_AUDIO
                                    ) == PackageManager.PERMISSION_GRANTED
                                    if (granted) {
                                        recorder.startRecording().fold(
                                            onSuccess = {
                                                isRecording = true
                                                selectedAudioLabel = "Recording live voice note..."
                                            },
                                            onFailure = { err -> onFeedback(err.localizedMessage ?: "Recording error") }
                                        )
                                    } else {
                                        recordPermLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                    }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isRecording) CrestCrimson else RoyalBlue
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("audio_record_toggle_button")
                        ) {
                            Icon(
                                imageVector = if (isRecording) Icons.Filled.StopCircle else Icons.Filled.Mic,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(if (isRecording) strings.stopRecording else strings.recordAudio, maxLines = 1)
                        }

                        OutlinedButton(
                            onClick = { audioFilePicker.launch(arrayOf("audio/*")) },
                            enabled = !isRecording && !isBusy,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("audio_pick_file_button")
                        ) {
                            Icon(Icons.Filled.AudioFile, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(strings.pickAudioFile, maxLines = 1)
                        }
                    }

                    if (selectedAudioLabel.isNotBlank()) {
                        Text(
                            text = selectedAudioLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = LaurelEmerald
                        )
                    }

                    if (recordedBytes != null && !isBusy && !isRecording) {
                        FilledTonalButton(
                            onClick = {
                                recordedBytes?.let { aiViewModel.transcribeAudioBytes(it, recordedMime, language) }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(strings.transcribeWithAi)
                        }
                    }
                }
            }
        }

        when (val st = transcribeState) {
            is StreamAiState.Loading -> {
                item {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(8.dp)
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.5.dp)
                        Text("Transcribing audio with Gemini...", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
            is StreamAiState.Streaming -> {
                item {
                    AiOutputCard(title = "Live Audio Transcript...", text = st.text, onFeedback = onFeedback)
                }
            }
            is StreamAiState.Success -> {
                item {
                    AiOutputCard(
                        title = "Audio Transcript & Summary",
                        text = st.text,
                        onFeedback = onFeedback,
                        onSaveAsNote = if (isStaff) {
                            { onSaveTranscriptAsNote("Lecture Audio Transcript", "General", st.text) }
                        } else null
                    )
                }
            }
            is StreamAiState.Error -> {
                item {
                    AiErrorCard(
                        message = st.message,
                        onRetry = recordedBytes?.let { bytes ->
                            { aiViewModel.transcribeAudioBytes(bytes, recordedMime, language) }
                        }
                    )
                }
            }
            else -> Unit
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AiImageStudioTab(
    selectedClass: String,
    onSelectClass: (String) -> Unit,
    aiViewModel: AiViewModel,
    onFeedback: (String) -> Unit
) {
    val context = LocalContext.current
    val imageState by aiViewModel.imageState.collectAsStateWithLifecycle()
    var prompt by remember { mutableStateOf("") }

    val presets = listOf(
        "Parts of a Plant (Primary)",
        "Water Cycle Flowchart",
        "Labeled Plant Cell Diagram",
        "Human Heart & Blood Flow",
        "Convex Lens Ray Diagram",
        "Solar System Planetary Orbits"
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(title = "AI Educational Visuals ($selectedClass)")
            Text(
                text = "Generate NCERT-style textbook diagrams and visual concept charts for Class 1st to 12th using Gemini.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(8.dp))
            ClassGradeSelector(
                selectedClass = selectedClass,
                onSelectClass = onSelectClass,
                testTagPrefix = "ai_image_grade"
            )
            Spacer(Modifier.height(8.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                presets.forEach { preset ->
                    FilterChip(
                        selected = prompt == preset,
                        onClick = { prompt = preset },
                        label = { Text(preset) }
                    )
                }
            }
        }

        item {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedTextField(
                    value = prompt,
                    onValueChange = { prompt = it },
                    label = { Text("Describe the $selectedClass diagram or chart") },
                    minLines = 2,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("ai_image_prompt_input")
                )
                VoiceMicIconButton(
                    onTranscribed = { spoken -> prompt = if (prompt.isBlank()) spoken else "$prompt $spoken" },
                    onError = onFeedback
                )
            }
        }

        item {
            Button(
                onClick = { aiViewModel.generateStudyImage(prompt, selectedClass) },
                enabled = prompt.isNotBlank() && imageState !is ImageGenState.Loading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("ai_image_generate_button"),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Filled.Image, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Generate $selectedClass Study Visual")
            }
        }

        when (val st = imageState) {
            is ImageGenState.Loading -> {
                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CircularProgressIndicator(color = RoyalBlue)
                            Text(
                                text = "Generating $selectedClass study visual with Gemini...",
                                style = MaterialTheme.typography.titleSmall
                            )
                        }
                    }
                }
            }
            is ImageGenState.Success -> {
                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Image(
                                bitmap = st.bitmap.asImageBitmap(),
                                contentDescription = st.prompt,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 240.dp, max = 380.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Color.White),
                                contentScale = ContentScale.Fit
                            )
                            Text(st.prompt, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            FilledTonalButton(
                                onClick = {
                                    PdfAndShareUtil.shareGeneratedBitmap(context, st.bitmap, st.prompt)
                                        .onFailure { onFeedback("Could not share visual.") }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("ai_image_share_button")
                            ) {
                                Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Share Study Visual")
                            }
                        }
                    }
                }
            }
            is ImageGenState.Error -> {
                item {
                    AiErrorCard(
                        message = st.message,
                        onRetry = if (prompt.isNotBlank()) {
                            { aiViewModel.generateStudyImage(prompt, selectedClass) }
                        } else null
                    )
                }
            }
            else -> Unit
        }
    }
}

@Composable
private fun AiOutputCard(
    title: String,
    text: String,
    onFeedback: (String) -> Unit,
    onSaveAsNote: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val strings = LocalAppStrings.current
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, RoyalBlue.copy(alpha = 0.25f))
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = RoyalBlue, fontWeight = FontWeight.Bold)
            Text(text, style = MaterialTheme.typography.bodyMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = {
                    copyTextToClipboard(context, title, text)
                    onFeedback("Copied to clipboard!")
                }) {
                    Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Copy")
                }
                if (onSaveAsNote != null) {
                    FilledTonalButton(onClick = onSaveAsNote) {
                        Icon(Icons.Filled.BookmarkAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(strings.saveAsStudyNote)
                    }
                }
            }
        }
    }
}

@Composable
private fun AiErrorCard(
    message: String,
    onRetry: (() -> Unit)? = null
) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onErrorContainer
            )
            if (onRetry != null) {
                FilledTonalButton(
                    onClick = onRetry,
                    modifier = Modifier.testTag("ai_retry_button")
                ) {
                    Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Retry")
                }
            }
        }
    }
}

private fun copyTextToClipboard(context: Context, label: String, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    clipboard.setPrimaryClip(ClipData.newPlainText(label, text))
}
