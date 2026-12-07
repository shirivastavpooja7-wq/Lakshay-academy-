package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.AppPreferencesStore
import com.example.data.AppSettingsState
import com.example.firebase.configureAppCheck
import com.example.firebase.signOutFromGoogle
import com.example.i18n.LocalAppLanguage
import com.example.i18n.LocalAppStrings
import com.example.i18n.stringsFor
import com.example.model.AppLanguage
import com.example.model.UiState
import com.example.notifications.LakshyaNotificationHelper
import com.example.ui.auth.AuthScreen
import com.example.ui.auth.KvsAnimatedSplashOverlay
import com.example.ui.auth.PasswordLockScreen
import com.example.ui.auth.RoleOnboardingScreen
import com.example.ui.components.LakshyaLogoBadge
import com.example.ui.navigation.LakshyaNavShell
import com.example.ui.theme.LakshyaAcademyTheme
import com.example.ui.theme.ThemeMode
import com.example.viewmodel.AcademyViewModel
import com.example.viewmodel.AiViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // MUST run before any Firebase AI, Auth, or Firestore call
        configureAppCheck(this, intent)

        LakshyaNotificationHelper.ensureChannels(this)
        enableEdgeToEdge()

        setContent {
            LakshyaAcademyApp()
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        configureAppCheck(this, intent)
    }
}

@Composable
fun LakshyaAcademyApp() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val appPrefs = remember(context) { AppPreferencesStore(context) }
    val settings by appPrefs.settingsFlow.collectAsState(initial = AppSettingsState())
    val language = settings.language

    var firebaseUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    var showSplash by rememberSaveable { mutableStateOf(true) }
    var passwordUnlocked by rememberSaveable { mutableStateOf(false) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            val current = auth.currentUser
            if (current == null) {
                passwordUnlocked = false
            }
            firebaseUser = current
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    LaunchedEffect(firebaseUser?.uid) {
        if (firebaseUser != null) {
            appPrefs.recordLoginTimestamp()
        }
    }

    val toggleLanguage: () -> Unit = {
        val next = if (language == AppLanguage.ENGLISH) AppLanguage.HINDI else AppLanguage.ENGLISH
        scope.launch { appPrefs.setLanguage(next) }
    }

    val handleSignOut: () -> Unit = {
        passwordUnlocked = false
        signOutFromGoogle(
            credentialManager = credentialManager,
            scope = scope
        )
    }

    val isDarkTheme = when (settings.themeMode) {
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }

    CompositionLocalProvider(
        LocalAppLanguage provides language,
        LocalAppStrings provides stringsFor(language)
    ) {
        LakshyaAcademyTheme(
            darkTheme = isDarkTheme,
            palette = settings.themePalette
        ) {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = MaterialTheme.colorScheme.background
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    val user = firebaseUser
                    if (user == null) {
                        AuthScreen(
                            onToggleLanguage = toggleLanguage,
                            onAuthSuccess = {
                                scope.launch { appPrefs.recordLoginTimestamp() }
                                firebaseUser = Firebase.auth.currentUser
                            }
                        )
                    } else if (settings.passwordLockEnabled && !passwordUnlocked) {
                        PasswordLockScreen(
                            userName = user.displayName ?: "Lakshya Academy Member",
                            userEmail = user.email.orEmpty(),
                            onVerifyPassword = { candidate -> appPrefs.verifyPassword(candidate) },
                            onUnlocked = { passwordUnlocked = true },
                            onResetAndSignOut = {
                                scope.launch {
                                    appPrefs.clearCustomPassword()
                                    handleSignOut()
                                }
                            }
                        )
                    } else {
                        key(user.uid) {
                            val academyViewModel: AcademyViewModel = viewModel(
                                key = "academy_${user.uid}",
                                factory = AcademyViewModel.provideFactory(context, user.uid)
                            )
                            val aiViewModel: AiViewModel = viewModel(key = "ai_${user.uid}")
                            val profileState by academyViewModel.profileState.collectAsStateWithLifecycle()

                            val selectAndSyncLanguage: (AppLanguage) -> Unit = { chosen ->
                                scope.launch { appPrefs.setLanguage(chosen) }
                                academyViewModel.syncPreferredLanguage(chosen)
                            }

                            val toggleAndSyncLanguage: () -> Unit = {
                                val next = if (language == AppLanguage.ENGLISH) AppLanguage.HINDI else AppLanguage.ENGLISH
                                selectAndSyncLanguage(next)
                            }

                            when (val state = profileState) {
                                is UiState.Loading -> {
                                    Box(
                                        modifier = Modifier.fillMaxSize(),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(14.dp)
                                        ) {
                                            LakshyaLogoBadge(size = 86.dp)
                                            CircularProgressIndicator()
                                            Text(
                                                text = LocalAppStrings.current.appName,
                                                style = MaterialTheme.typography.titleMedium,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    }
                                }

                                is UiState.Error -> {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(24.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Card(
                                            shape = RoundedCornerShape(20.dp),
                                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(20.dp),
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.spacedBy(12.dp)
                                            ) {
                                                Text(
                                                    text = "Unable to load your profile",
                                                    style = MaterialTheme.typography.titleMedium,
                                                    color = MaterialTheme.colorScheme.onErrorContainer
                                                )
                                                Text(
                                                    text = state.message,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                                    textAlign = TextAlign.Center
                                                )
                                                Spacer(Modifier.height(4.dp))
                                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                                    Button(onClick = { academyViewModel.refreshData() }) {
                                                        Text("Refresh / Retry")
                                                    }
                                                    OutlinedButton(onClick = handleSignOut) {
                                                        Text(LocalAppStrings.current.signOut)
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }

                                is UiState.Success -> {
                                    val profile = state.data
                                    if (profile == null) {
                                        RoleOnboardingScreen(
                                            defaultName = user.displayName ?: "Lakshya Member",
                                            defaultEmail = user.email.orEmpty(),
                                            isBootstrapAdmin = academyViewModel.isBootstrapAdmin,
                                            onToggleLanguage = toggleLanguage,
                                            onSignOut = handleSignOut,
                                            onComplete = { name, phone, role, classId, roll, linkedStudentId, lang ->
                                                academyViewModel.completeOnboarding(
                                                    name = name,
                                                    phone = phone,
                                                    role = role,
                                                    classId = classId,
                                                    rollNumber = roll,
                                                    linkedStudentId = linkedStudentId,
                                                    language = lang
                                                )
                                            }
                                        )
                                    } else {
                                        LakshyaNavShell(
                                            profile = profile,
                                            academyViewModel = academyViewModel,
                                            aiViewModel = aiViewModel,
                                            appSettings = settings,
                                            appPrefs = appPrefs,
                                            onSelectLanguage = selectAndSyncLanguage,
                                            onToggleLanguage = toggleAndSyncLanguage,
                                            onSignOut = handleSignOut
                                        )
                                    }
                                }
                            }
                        }
                    }

                    KvsAnimatedSplashOverlay(
                        visible = showSplash,
                        onFinished = { showSplash = false }
                    )
                }
            }
        }
    }
}
