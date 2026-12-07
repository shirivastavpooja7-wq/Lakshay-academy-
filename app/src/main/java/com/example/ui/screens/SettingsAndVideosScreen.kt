package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.OndemandVideo
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.data.AppPreferencesStore
import com.example.data.AppSettingsState
import com.example.i18n.LocalAppStrings
import com.example.model.AppLanguage
import com.example.model.GalleryAlbum
import com.example.model.GalleryItem
import com.example.model.UserProfile
import com.example.model.UserRole
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.theme.AppThemePalette
import com.example.ui.theme.ThemeMode
import com.example.util.ImageEncodeUtil
import com.example.util.PdfAndShareUtil
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private const val GITHUB_REPO_SLUG = "shirivastavpooja7-wq/Lakshay-academy"
private const val GITHUB_RELEASES_URL = "https://github.com/$GITHUB_REPO_SLUG/releases"
private const val GITHUB_LATEST_API_URL = "https://api.github.com/repos/$GITHUB_REPO_SLUG/releases/latest"

@Composable
fun LakshyaSettingsScreen(
    profile: UserProfile,
    settings: AppSettingsState,
    appPrefs: AppPreferencesStore,
    onSelectLanguage: (AppLanguage) -> Unit,
    onUpdateParentsInfo: (
        fatherName: String?,
        motherName: String?,
        fatherPhone: String?,
        motherPhone: String?,
        fatherPhotoBase64: String?,
        motherPhotoBase64: String?
    ) -> Unit,
    onOpenTuitionVideos: () -> Unit,
    onReportAppBug: () -> Unit,
    onSignOut: () -> Unit,
    onFeedback: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val strings = LocalAppStrings.current
    var checkingUpdate by remember { mutableStateOf(false) }
    var updateStatusMessage by remember { mutableStateOf<String?>(null) }
    var latestReleaseUrl by remember { mutableStateOf(GITHUB_RELEASES_URL) }

    var showLanguageDialog by remember { mutableStateOf(false) }
    var showPasswordDialog by remember { mutableStateOf(false) }
    var showEditParentsDialog by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }
    var pickingFatherPhoto by remember { mutableStateOf(true) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                val b64 = ImageEncodeUtil.encodeUriToBase64Jpeg(context, uri, maxDimensionPx = 520, maxBase64Chars = 180_000)
                if (b64 != null) {
                    if (pickingFatherPhoto) {
                        onUpdateParentsInfo(null, null, null, null, b64, null)
                        onFeedback("Father's photo updated!")
                    } else {
                        onUpdateParentsInfo(null, null, null, null, null, b64)
                        onFeedback("Mother's photo updated!")
                    }
                } else {
                    onFeedback("Unable to process selected photo.")
                }
            }
        }
    }

    val lastLoginLabel = remember(settings.lastLoginAtMillis) {
        if (settings.lastLoginAtMillis <= 0L) "Active Session"
        else SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date(settings.lastLoginAtMillis))
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Dark Mode / Light Mode & Theme Color Customization
        item {
            SectionHeader(title = "Appearance & Dashboard Theme")
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Filled.DarkMode, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text("Dark / Light Mode", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ThemeMode.entries.forEach { mode ->
                            FilterChip(
                                selected = settings.themeMode == mode,
                                onClick = { scope.launch { appPrefs.setThemeMode(mode) } },
                                label = { Text(mode.label.replace(" Mode", ""), maxLines = 1) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("theme_mode_${mode.code.lowercase()}")
                            )
                        }
                    }

                    HorizontalDivider()
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Filled.Palette, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text("Dashboard & Theme Color", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        AppThemePalette.entries.forEach { palette ->
                            val selected = settings.themePalette == palette
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(palette.swatchColor)
                                    .border(
                                        width = if (selected) 3.dp else 1.dp,
                                        color = if (selected) MaterialTheme.colorScheme.onSurface else Color.White.copy(alpha = 0.6f),
                                        shape = CircleShape
                                    )
                                    .clickable {
                                        scope.launch { appPrefs.setThemePalette(palette) }
                                        onFeedback("Theme set to ${palette.label}")
                                    }
                                    .testTag("palette_${palette.code.lowercase()}"),
                                contentAlignment = Alignment.Center
                            ) {
                                if (selected) {
                                    Icon(Icons.Filled.Check, contentDescription = palette.label, tint = Color.White, modifier = Modifier.size(20.dp))
                                }
                            }
                        }
                    }
                    Text(
                        text = "Selected: ${settings.themePalette.label}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // 2. Language Selection (~50 Languages) & Notification Toggle
        item {
            SectionHeader(title = "Language & Notifications")
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { showLanguageDialog = true }
                            .padding(vertical = 4.dp)
                            .testTag("settings_language_picker"),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Icon(Icons.Filled.Language, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Column {
                                Text("App Language (${AppLanguage.entries.size} Languages)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text(
                                    "${settings.language.englishName} (${settings.language.nativeName})",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                        TextButton(onClick = { showLanguageDialog = true }) { Text("Change") }
                    }

                    HorizontalDivider()

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Filled.Notifications, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Column {
                                Text("Notifications On / Off", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text(
                                    if (settings.notificationsEnabled) "Alerts & push notifications enabled" else "System alert banners muted",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Switch(
                            checked = settings.notificationsEnabled,
                            onCheckedChange = { enabled ->
                                scope.launch { appPrefs.setNotificationsEnabled(enabled) }
                                onFeedback(if (enabled) "Notifications turned ON" else "Notifications turned OFF")
                            },
                            modifier = Modifier.testTag("settings_notifications_switch")
                        )
                    }
                }
            }
        }

        // 3. Tuition Videos (Replaces Demo Video)
        item {
            Card(
                onClick = onOpenTuitionVideos,
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f)),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("settings_tuition_videos")
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(Icons.Filled.OndemandVideo, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(30.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(strings.tuitionVideos, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text("Watch recorded tuition lessons & academy videos", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Text("Open", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                }
            }
        }

        // 4. Father's & Mother's Names and Photos
        item {
            SectionHeader(
                title = "Father's & Mother's Names & Photos",
                actionLabel = "Edit Names",
                onActionClick = { showEditParentsDialog = true }
            )
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    ParentPhotoSettingRow(
                        role = "Father",
                        name = profile.fatherName.ifBlank { "Tap Edit Names to set" },
                        photoBase64 = profile.fatherPhotoBase64,
                        onPickPhoto = {
                            pickingFatherPhoto = true
                            photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        }
                    )
                    HorizontalDivider()
                    ParentPhotoSettingRow(
                        role = "Mother",
                        name = profile.motherName.ifBlank { "Tap Edit Names to set" },
                        photoBase64 = profile.motherPhotoBase64,
                        onPickPhoto = {
                            pickingFatherPhoto = false
                            photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        }
                    )
                }
            }
        }

        // 5. Login Details & Custom Login Password Lock
        item {
            SectionHeader(title = "Login Details & Password Security")
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(Icons.Filled.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(profile.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text("Account: ${profile.email}", style = MaterialTheme.typography.bodySmall)
                            Text("Role: ${strings.roleLabel(profile.resolvedRole())} • Last Login: $lastLoginLabel", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("App Login Password Lock", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                            Text(
                                if (settings.passwordLockEnabled) "Enabled — password required after opening app"
                                else if (settings.hasCustomPassword) "Password saved (currently paused)"
                                else "Not configured yet",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = settings.passwordLockEnabled,
                            onCheckedChange = { wantOn ->
                                if (wantOn && !settings.hasCustomPassword) {
                                    showPasswordDialog = true
                                } else {
                                    scope.launch { appPrefs.setPasswordLockEnabled(wantOn) }
                                }
                            },
                            modifier = Modifier.testTag("settings_password_lock_switch")
                        )
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilledTonalButton(
                            onClick = { showPasswordDialog = true },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("settings_set_password_btn")
                        ) {
                            Text(if (settings.hasCustomPassword) "Change Password" else "Set Login Password")
                        }
                        if (settings.hasCustomPassword) {
                            OutlinedButton(
                                onClick = {
                                    scope.launch { appPrefs.clearCustomPassword() }
                                    onFeedback("Login password removed.")
                                }
                            ) { Text("Remove") }
                        }
                    }
                }
            }
        }

        // 6. Device Management (Current Device)
        item {
            SectionHeader(title = "Device Management")
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(Icons.Filled.Devices, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(28.dp))
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            "${Build.MANUFACTURER.replaceFirstChar { it.uppercase() }} ${Build.MODEL}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT}) • Active Current Device",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    StatusPill(label = "ACTIVE", tone = "SUCCESS")
                }
            }
        }

        // 7. Technical Support & About App
        item {
            SectionHeader(title = "Technical Support & About App")
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(Icons.Filled.SupportAgent, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Lakshya Academy Technical Team", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text("App issues, login help & sync support: shirivastavpooja7@gmail.com", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilledTonalButton(
                            onClick = onReportAppBug,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("settings_report_bug_btn")
                        ) {
                            Icon(Icons.Filled.BugReport, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Report Bug")
                        }
                        OutlinedButton(
                            onClick = {
                                try {
                                    val emailIntent = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:shirivastavpooja7@gmail.com")).apply {
                                        putExtra(Intent.EXTRA_SUBJECT, "Lakshya Academy App Technical Support")
                                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                    }
                                    context.startActivity(emailIntent)
                                } catch (_: Exception) {
                                    onFeedback("Email app not available.")
                                }
                            },
                            modifier = Modifier.weight(1f)
                        ) { Text("Email Tech Team") }
                    }

                    HorizontalDivider()

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { showAboutDialog = true }
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Icon(Icons.Filled.Info, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Column {
                                Text("About ${strings.appName}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text("Version ${BuildConfig.VERSION_NAME} (Build ${BuildConfig.VERSION_CODE})", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        TextButton(onClick = { showAboutDialog = true }) { Text("Details") }
                    }

                    HorizontalDivider()

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            "App Updates & APK Download ($GITHUB_REPO_SLUG)",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                        if (!updateStatusMessage.isNullOrBlank()) {
                            Text(
                                text = updateStatusMessage.orEmpty(),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilledTonalButton(
                                onClick = {
                                    if (checkingUpdate) return@FilledTonalButton
                                    checkingUpdate = true
                                    updateStatusMessage = "Checking GitHub releases..."
                                    scope.launch {
                                        val (msg, url) = checkLatestGithubRelease()
                                        updateStatusMessage = msg
                                        latestReleaseUrl = url
                                        checkingUpdate = false
                                    }
                                },
                                enabled = !checkingUpdate,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("settings_check_updates_btn")
                            ) {
                                Icon(Icons.Filled.SystemUpdate, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(if (checkingUpdate) "Checking..." else "Check Updates", maxLines = 1)
                            }
                            OutlinedButton(
                                onClick = {
                                    PdfAndShareUtil.openWebUrl(context, latestReleaseUrl)
                                        .onFailure { onFeedback("Unable to open GitHub download page.") }
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("settings_download_apk_btn")
                            ) {
                                Text("Download APK", maxLines = 1)
                            }
                        }
                    }
                }
            }
        }

        // 8. Logout
        item {
            Button(
                onClick = onSignOut,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("settings_logout_button"),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(strings.signOut)
            }
            Spacer(Modifier.height(16.dp))
        }
    }

    if (showLanguageDialog) {
        LanguagePickerDialog(
            current = settings.language,
            onDismiss = { showLanguageDialog = false },
            onSelect = { chosen ->
                onSelectLanguage(chosen)
                showLanguageDialog = false
                onFeedback("Language switched to ${chosen.englishName} (${chosen.nativeName})")
            }
        )
    }

    if (showPasswordDialog) {
        SetPasswordDialog(
            onDismiss = { showPasswordDialog = false },
            onSave = { newPassword ->
                scope.launch { appPrefs.setCustomLoginPassword(newPassword, enableLock = true) }
                showPasswordDialog = false
                onFeedback("Custom login password saved & enabled!")
            }
        )
    }

    if (showEditParentsDialog) {
        var fName by remember { mutableStateOf(profile.fatherName) }
        var mName by remember { mutableStateOf(profile.motherName) }
        var fPhone by remember { mutableStateOf(profile.fatherPhone) }
        var mPhone by remember { mutableStateOf(profile.motherPhone) }
        AlertDialog(
            onDismissRequest = { showEditParentsDialog = false },
            title = { Text("Father's & Mother's Details") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = fName, onValueChange = { fName = it }, label = { Text("Father's Full Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = fPhone, onValueChange = { fPhone = it }, label = { Text("Father's Phone") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = mName, onValueChange = { mName = it }, label = { Text("Mother's Full Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = mPhone, onValueChange = { mPhone = it }, label = { Text("Mother's Phone") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(onClick = {
                    onUpdateParentsInfo(fName, mName, fPhone, mPhone, null, null)
                    showEditParentsDialog = false
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showEditParentsDialog = false }) { Text("Cancel") } }
        )
    }

    if (showAboutDialog) {
        AlertDialog(
            onDismissRequest = { showAboutDialog = false },
            title = { Text("About ${strings.appName}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Version ${BuildConfig.VERSION_NAME} (Code ${BuildConfig.VERSION_CODE})", fontWeight = FontWeight.Bold)
                    Text(strings.academyAddress, style = MaterialTheme.typography.bodySmall)
                    Text(
                        "Features: Role-based Portals (Admin, Teacher, Student, Parent), Live Attendance & Auto-Updating Year Calendar, Dynamic Test Categories & Ranks, Tuition Diary, Tuition Communication, Photo & Video Gallery, Tuition Videos, Emergency & Subject Teachers, Notes/PDFs, Online Tests, Fees, Push Notifications, and Gemini AI Studio (Class 1st–12th).",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            },
            confirmButton = { Button(onClick = { showAboutDialog = false }) { Text("Close") } }
        )
    }
}

@Composable
private fun ParentPhotoSettingRow(
    role: String,
    name: String,
    photoBase64: String,
    onPickPhoto: () -> Unit
) {
    val bmp = remember(photoBase64) { ImageEncodeUtil.decodeBase64ToImageBitmap(photoBase64) }
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.weight(1f)) {
            if (bmp != null) {
                Image(
                    bitmap = bmp,
                    contentDescription = "$role photo",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.Person, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                }
            }
            Column {
                Text("$role's Name", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            }
        }
        FilledTonalButton(onClick = onPickPhoto) {
            Icon(Icons.Filled.AddPhotoAlternate, contentDescription = "Pick $role photo", modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(4.dp))
            Text("Photo")
        }
    }
}

@Composable
private fun LanguagePickerDialog(
    current: AppLanguage,
    onDismiss: () -> Unit,
    onSelect: (AppLanguage) -> Unit
) {
    var query by remember { mutableStateOf("") }
    val filtered = remember(query) {
        val q = query.trim()
        if (q.isBlank()) AppLanguage.entries
        else AppLanguage.entries.filter {
            it.englishName.contains(q, ignoreCase = true) ||
                it.nativeName.contains(q, ignoreCase = true) ||
                it.code.contains(q, ignoreCase = true)
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Select Language (${AppLanguage.entries.size})") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Search Hindi, Bengali, Marathi...") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                LazyColumn(modifier = Modifier.heightIn(max = 360.dp)) {
                    items(filtered, key = { it.code }) { lang ->
                        val isSelected = lang == current
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isSelected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent)
                                .clickable { onSelect(lang) }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(lang.englishName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                                Text(lang.nativeName, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            if (isSelected) {
                                Icon(Icons.Filled.Check, contentDescription = "Selected", tint = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Close") } }
    )
}

@Composable
private fun SetPasswordDialog(
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    var pass1 by remember { mutableStateOf("") }
    var pass2 by remember { mutableStateOf("") }
    var err by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Set Custom Login Password") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Protect your Lakshya Academy dashboard with a custom login password (minimum 4 characters).", style = MaterialTheme.typography.bodySmall)
                OutlinedTextField(
                    value = pass1,
                    onValueChange = { pass1 = it; err = null },
                    label = { Text("New Password") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = pass2,
                    onValueChange = { pass2 = it; err = null },
                    label = { Text("Confirm Password") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (err != null) {
                    Text(err!!, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                when {
                    pass1.length < 4 -> err = "Password must be at least 4 characters."
                    pass1 != pass2 -> err = "Passwords do not match."
                    else -> onSave(pass1)
                }
            }) { Text("Save Password") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
fun TuitionVideosScreen(
    profile: UserProfile,
    albums: List<GalleryAlbum>,
    items: List<GalleryItem>,
    onAddTuitionVideo: (albumId: String, title: String, caption: String, videoUrl: String) -> Unit,
    onCreateTuitionAlbum: (title: String, description: String) -> Unit,
    onFeedback: (String) -> Unit
) {
    val context = LocalContext.current
    val strings = LocalAppStrings.current
    val isStaff = profile.resolvedRole() == UserRole.ADMIN || profile.resolvedRole() == UserRole.TEACHER
    var showAddVideo by remember { mutableStateOf(false) }

    val tuitionVideos = remember(items) {
        items.filter { it.mediaType == "TUITION_VIDEO" || it.mediaType == "VIDEO" }
    }
    val tuitionAlbums = remember(albums) {
        albums.filter { it.albumType == "TUITION_VIDEO" || it.albumType == "VIDEO" }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(
                title = strings.tuitionVideos,
                actionLabel = if (isStaff) "+ Add Video" else null,
                onActionClick = if (isStaff) ({ showAddVideo = true }) else null
            )
        }

        if (tuitionVideos.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Filled.OndemandVideo,
                    title = strings.tuitionVideos,
                    subtitle = if (isStaff) "Tap + Add Video above to publish recorded tuition lectures & revision videos." else "Tuition videos published by Lakshya Academy will appear here."
                )
            }
        } else {
            items(tuitionVideos, key = { it.id }) { vid ->
                Card(
                    onClick = {
                        PdfAndShareUtil.openWebUrl(context, vid.videoUrl)
                            .onFailure { onFeedback("Unable to open video link.") }
                    },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            Icons.Filled.PlayCircle,
                            contentDescription = "Play video",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(40.dp)
                        )
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(vid.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            if (vid.caption.isNotBlank()) {
                                Text(vid.caption, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Text(vid.videoUrl, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, maxLines = 1)
                        }
                    }
                }
            }
        }
    }

    if (showAddVideo) {
        var title by remember { mutableStateOf("") }
        var caption by remember { mutableStateOf("") }
        var url by remember { mutableStateOf("") }
        val defaultAlbumId = tuitionAlbums.firstOrNull()?.id ?: "tuition_videos_main"

        AlertDialog(
            onDismissRequest = { showAddVideo = false },
            title = { Text("Add Tuition Video Link") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Video Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = caption, onValueChange = { caption = it }, label = { Text("Class / Chapter Description") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = url, onValueChange = { url = it }, label = { Text("YouTube / Drive Video URL") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (title.isNotBlank() && url.isNotBlank()) {
                        if (tuitionAlbums.isEmpty()) {
                            onCreateTuitionAlbum("Lakshya Tuition Videos", "Recorded classes and revision lectures")
                        }
                        onAddTuitionVideo(defaultAlbumId, title, caption, url)
                        showAddVideo = false
                    }
                }) { Text("Save Video") }
            },
            dismissButton = { TextButton(onClick = { showAddVideo = false }) { Text("Cancel") } }
        )
    }
}

private suspend fun checkLatestGithubRelease(): Pair<String, String> = withContext(Dispatchers.IO) {
    var conn: HttpURLConnection? = null
    try {
        val url = URL(GITHUB_LATEST_API_URL)
        conn = (url.openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 8000
            readTimeout = 8000
            setRequestProperty("Accept", "application/vnd.github+json")
            setRequestProperty("User-Agent", "LakshyaAcademyAndroid")
        }
        val code = conn.responseCode
        if (code in 200..299) {
            val body = conn.inputStream.bufferedReader().use { it.readText() }
            val json = JSONObject(body)
            val tag = json.optString("tag_name", "").trim()
            val htmlUrl = json.optString("html_url", GITHUB_RELEASES_URL).ifBlank { GITHUB_RELEASES_URL }
            val normalizedTag = tag.removePrefix("v").removePrefix("V")
            val current = BuildConfig.VERSION_NAME.trim()
            if (normalizedTag.isNotBlank() && normalizedTag != current) {
                "New update available: $tag (Installed: v$current). Tap Download APK." to htmlUrl
            } else if (tag.isNotBlank()) {
                "You are on the latest version ($tag)." to htmlUrl
            } else {
                "Latest release found. Tap Download APK to view." to htmlUrl
            }
        } else if (code == 404) {
            "No public release published yet on $GITHUB_REPO_SLUG. Tap Download APK to open GitHub Releases." to GITHUB_RELEASES_URL
        } else {
            "GitHub check returned status $code. Tap Download APK to open Releases." to GITHUB_RELEASES_URL
        }
    } catch (_: Exception) {
        "Unable to reach GitHub right now. Tap Download APK to open Releases in browser." to GITHUB_RELEASES_URL
    } finally {
        conn?.disconnect()
    }
}

