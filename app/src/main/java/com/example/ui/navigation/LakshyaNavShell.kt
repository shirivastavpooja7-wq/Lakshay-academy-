package com.example.ui.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.ContactEmergency
import androidx.compose.material.icons.filled.CurrencyRupee
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.OndemandVideo
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.AppPreferencesStore
import com.example.data.AppSettingsState
import com.example.i18n.AppStrings
import com.example.i18n.LocalAppLanguage
import com.example.i18n.LocalAppStrings
import com.example.model.AppLanguage
import com.example.model.UiState
import com.example.model.UserProfile
import com.example.model.UserRole
import com.example.ui.components.LakshyaLogoBadge
import com.example.ui.components.LanguageToggleChip
import com.example.ui.notifications.NotificationCenterDialog
import com.example.ui.screens.AcademyProfileAndContactScreen
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.AdminDirectoryScreen
import com.example.ui.screens.AiStudioScreen
import com.example.ui.screens.EmergencyAndTeachersScreen
import com.example.ui.screens.FeesScreen
import com.example.ui.screens.GalleryHubScreen
import com.example.ui.screens.GoogleFormsHubScreen
import com.example.ui.screens.LakshyaSettingsScreen
import com.example.ui.screens.LearningHubScreen
import com.example.ui.screens.NoticeBoardScreen
import com.example.ui.screens.ParentDashboardScreen
import com.example.ui.screens.ScheduleAndProgressScreen
import com.example.ui.screens.StaffAttendanceScreen
import com.example.ui.screens.StudentAcademicsHubScreen
import com.example.ui.screens.StudentDashboardScreen
import com.example.ui.screens.StudentProfileScreen
import com.example.ui.screens.TeacherDashboardScreen
import com.example.ui.screens.TuitionCommunicationScreen
import com.example.ui.screens.TuitionDiaryScreen
import com.example.ui.screens.TuitionVideosScreen
import com.example.ui.theme.CrestCrimson
import com.example.viewmodel.AcademyViewModel
import com.example.viewmodel.AiViewModel
import kotlinx.coroutines.launch

object LakshyaRoutes {
    const val ADMIN_HOME = "admin_home"
    const val ADMIN_DIRECTORY = "admin_directory"
    const val ADMIN_ACADEMICS = "admin_academics"
    const val ADMIN_FORMS_AI = "admin_forms_ai"

    const val TEACHER_HOME = "teacher_home"
    const val TEACHER_ATTENDANCE = "teacher_attendance"
    const val TEACHER_ACADEMICS = "teacher_academics"
    const val TEACHER_AI = "teacher_ai"
    const val TEACHER_MORE = "teacher_more"

    const val STUDENT_HOME = "student_home"
    const val STUDENT_LEARN = "student_learn"
    const val STUDENT_AI = "student_ai"
    const val STUDENT_SCHEDULE = "student_schedule"
    const val STUDENT_MORE = "student_more"

    const val PARENT_HOME = "parent_home"
    const val PARENT_PROGRESS = "parent_progress"
    const val PARENT_FEES = "parent_fees"
    const val PARENT_NOTICES_FORMS = "parent_notices_forms"

    const val ACADEMY_PROFILE = "academy_profile"

    // Shared Tuition / KVS-inspired destinations (preserved across all roles)
    const val STUDENT_PROFILE = "student_profile"
    const val ACADEMICS_HUB = "academics_hub"
    const val TUITION_DIARY = "tuition_diary"
    const val GALLERY = "gallery"
    const val COMMUNICATION = "communication"
    const val COMMUNICATION_BUG = "communication_bug"
    const val EMERGENCY_TEACHERS = "emergency_teachers"
    const val TUITION_VIDEOS = "tuition_videos"
    const val SETTINGS = "settings"

    val SHARED_ROUTES = setOf(
        ACADEMY_PROFILE,
        STUDENT_PROFILE,
        ACADEMICS_HUB,
        TUITION_DIARY,
        GALLERY,
        COMMUNICATION,
        COMMUNICATION_BUG,
        EMERGENCY_TEACHERS,
        TUITION_VIDEOS,
        SETTINGS
    )
}

data class NavDestinationItem(
    val route: String,
    val label: String,
    val icon: ImageVector
)

private data class DrawerMenuAction(
    val label: String,
    val icon: ImageVector,
    val tag: String,
    val selected: Boolean = false,
    val onClick: () -> Unit
)

fun landingRouteForRole(role: UserRole): String = when (role) {
    UserRole.ADMIN -> LakshyaRoutes.ADMIN_HOME
    UserRole.TEACHER -> LakshyaRoutes.TEACHER_HOME
    UserRole.STUDENT -> LakshyaRoutes.STUDENT_HOME
    UserRole.PARENT -> LakshyaRoutes.PARENT_HOME
}

private fun navItemsForRole(role: UserRole, strings: AppStrings): List<NavDestinationItem> = when (role) {
    UserRole.ADMIN -> listOf(
        NavDestinationItem(LakshyaRoutes.ADMIN_HOME, strings.navDashboard, Icons.Filled.Dashboard),
        NavDestinationItem(LakshyaRoutes.ADMIN_DIRECTORY, strings.navDirectory, Icons.Filled.Groups),
        NavDestinationItem(LakshyaRoutes.ADMIN_ACADEMICS, strings.navAcademics, Icons.Filled.School),
        NavDestinationItem(LakshyaRoutes.ADMIN_FORMS_AI, strings.navFormsAi, Icons.Filled.AutoAwesome),
        NavDestinationItem(LakshyaRoutes.ACADEMY_PROFILE, strings.navAcademy, Icons.Filled.Campaign)
    )
    UserRole.TEACHER -> listOf(
        NavDestinationItem(LakshyaRoutes.TEACHER_HOME, strings.navDashboard, Icons.Filled.Dashboard),
        NavDestinationItem(LakshyaRoutes.TEACHER_ATTENDANCE, strings.navAttendance, Icons.Filled.FactCheck),
        NavDestinationItem(LakshyaRoutes.TEACHER_ACADEMICS, strings.navAcademics, Icons.Filled.MenuBook),
        NavDestinationItem(LakshyaRoutes.TEACHER_AI, strings.navAiTutor, Icons.Filled.AutoAwesome),
        NavDestinationItem(LakshyaRoutes.TEACHER_MORE, strings.navAcademy, Icons.Filled.Description)
    )
    UserRole.STUDENT -> listOf(
        NavDestinationItem(LakshyaRoutes.STUDENT_HOME, strings.navDashboard, Icons.Filled.Dashboard),
        NavDestinationItem(LakshyaRoutes.STUDENT_LEARN, strings.navLearn, Icons.Filled.MenuBook),
        NavDestinationItem(LakshyaRoutes.STUDENT_AI, strings.navAiTutor, Icons.Filled.AutoAwesome),
        NavDestinationItem(LakshyaRoutes.STUDENT_SCHEDULE, strings.navSchedule, Icons.Filled.CalendarMonth),
        NavDestinationItem(LakshyaRoutes.STUDENT_MORE, strings.navAcademy, Icons.Filled.Description)
    )
    UserRole.PARENT -> listOf(
        NavDestinationItem(LakshyaRoutes.PARENT_HOME, strings.navDashboard, Icons.Filled.Dashboard),
        NavDestinationItem(LakshyaRoutes.PARENT_PROGRESS, strings.navProgress, Icons.Filled.TrendingUp),
        NavDestinationItem(LakshyaRoutes.PARENT_FEES, strings.navFees, Icons.Filled.CurrencyRupee),
        NavDestinationItem(LakshyaRoutes.PARENT_NOTICES_FORMS, strings.navNotices, Icons.Filled.Campaign),
        NavDestinationItem(LakshyaRoutes.ACADEMY_PROFILE, strings.navAcademy, Icons.Filled.AccountBalanceWallet)
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LakshyaNavShell(
    profile: UserProfile,
    academyViewModel: AcademyViewModel,
    aiViewModel: AiViewModel,
    appSettings: AppSettingsState,
    appPrefs: AppPreferencesStore,
    onSelectLanguage: (AppLanguage) -> Unit,
    onToggleLanguage: () -> Unit,
    onSignOut: () -> Unit
) {
    val strings = LocalAppStrings.current
    val language = LocalAppLanguage.current
    val role = profile.resolvedRole()
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    var showNotificationCenter by remember { mutableStateOf(false) }

    // Hoisted sub-tab states so Logo Menu Drawer can jump directly to any section
    var adminAcademicsSubTab by remember { mutableStateOf("FEES") }
    var adminFormsAiSubTab by remember { mutableStateOf("FORMS") }
    var teacherAcademicsSubTab by remember { mutableStateOf("LEARN") }
    var teacherMoreSubTab by remember { mutableStateOf("FORMS") }
    var studentMoreSubTab by remember { mutableStateOf("NOTICES") }
    var parentProgressSubTab by remember { mutableStateOf("PROGRESS") }
    var parentMoreSubTab by remember { mutableStateOf("NOTICES") }
    var aiInitialTab by remember { mutableStateOf("CHAT") }

    // Collect live Firestore flows & refresh status
    val isRefreshing by academyViewModel.isRefreshing.collectAsStateWithLifecycle()
    val directoryState by academyViewModel.directoryState.collectAsStateWithLifecycle()
    val classesState by academyViewModel.classesState.collectAsStateWithLifecycle()
    val attendanceState by academyViewModel.attendanceState.collectAsStateWithLifecycle()
    val homeworkState by academyViewModel.homeworkState.collectAsStateWithLifecycle()
    val submissionsState by academyViewModel.submissionsState.collectAsStateWithLifecycle()
    val materialsState by academyViewModel.studyMaterialsState.collectAsStateWithLifecycle()
    val noticesState by academyViewModel.noticesState.collectAsStateWithLifecycle()
    val notificationsState by academyViewModel.notificationsState.collectAsStateWithLifecycle()
    val examsState by academyViewModel.examsState.collectAsStateWithLifecycle()
    val resultsState by academyViewModel.resultsState.collectAsStateWithLifecycle()
    val onlineTestsState by academyViewModel.onlineTestsState.collectAsStateWithLifecycle()
    val attemptsState by academyViewModel.testAttemptsState.collectAsStateWithLifecycle()
    val feesState by academyViewModel.feesState.collectAsStateWithLifecycle()
    val formConfigsState by academyViewModel.formConfigsState.collectAsStateWithLifecycle()
    val formSubmissionsState by academyViewModel.formSubmissionsState.collectAsStateWithLifecycle()

    // New Tuition Extension live Firestore flows
    val testCategoriesState by academyViewModel.testCategoriesState.collectAsStateWithLifecycle()
    val achievementsState by academyViewModel.achievementsState.collectAsStateWithLifecycle()
    val syllabusState by academyViewModel.syllabusState.collectAsStateWithLifecycle()
    val complaintsState by academyViewModel.complaintsState.collectAsStateWithLifecycle()
    val galleryAlbumsState by academyViewModel.galleryAlbumsState.collectAsStateWithLifecycle()
    val galleryItemsState by academyViewModel.galleryItemsState.collectAsStateWithLifecycle()
    val diaryActivitiesState by academyViewModel.diaryActivitiesState.collectAsStateWithLifecycle()
    val subjectTeachersState by academyViewModel.subjectTeachersState.collectAsStateWithLifecycle()

    val directory = (directoryState as? UiState.Success)?.data.orEmpty()
    val students = remember(directory) { directory.filter { it.resolvedRole() == UserRole.STUDENT } }
    val classes = (classesState as? UiState.Success)?.data.orEmpty()
    val attendance = (attendanceState as? UiState.Success)?.data.orEmpty()
    val homework = (homeworkState as? UiState.Success)?.data.orEmpty()
    val submissions = (submissionsState as? UiState.Success)?.data.orEmpty()
    val materials = (materialsState as? UiState.Success)?.data.orEmpty()
    val notices = (noticesState as? UiState.Success)?.data.orEmpty()
    val notifications = (notificationsState as? UiState.Success)?.data.orEmpty()
    val exams = (examsState as? UiState.Success)?.data.orEmpty()
    val results = (resultsState as? UiState.Success)?.data.orEmpty()
    val onlineTests = (onlineTestsState as? UiState.Success)?.data.orEmpty()
    val attempts = (attemptsState as? UiState.Success)?.data.orEmpty()
    val fees = (feesState as? UiState.Success)?.data.orEmpty()
    val formConfigs = (formConfigsState as? UiState.Success)?.data.orEmpty()
    val formSubmissions = (formSubmissionsState as? UiState.Success)?.data.orEmpty()

    val testCategories = (testCategoriesState as? UiState.Success)?.data.orEmpty()
    val achievements = (achievementsState as? UiState.Success)?.data.orEmpty()
    val syllabusItems = (syllabusState as? UiState.Success)?.data.orEmpty()
    val complaints = (complaintsState as? UiState.Success)?.data.orEmpty()
    val galleryAlbums = (galleryAlbumsState as? UiState.Success)?.data.orEmpty()
    val galleryItems = (galleryItemsState as? UiState.Success)?.data.orEmpty()
    val diaryActivities = (diaryActivitiesState as? UiState.Success)?.data.orEmpty()
    val subjectTeachers = (subjectTeachersState as? UiState.Success)?.data.orEmpty()

    val activeComplaintsCount = remember(complaints) { complaints.count { it.status == "ACTIVE" } }
    val defaultShiftSummary = remember(classes, profile.classId) {
        classes.firstOrNull { it.name.contains(profile.classId, ignoreCase = true) }?.scheduleSummary.orEmpty()
    }

    val unreadCount = remember(notifications, profile.uid) {
        notifications.count { profile.uid !in it.readByUids }
    }

    val firstError = listOf(
        directoryState, classesState, attendanceState, homeworkState,
        noticesState, notificationsState, examsState, resultsState, feesState,
        testCategoriesState, achievementsState, syllabusState, complaintsState,
        galleryAlbumsState, galleryItemsState, diaryActivitiesState, subjectTeachersState
    ).filterIsInstance<UiState.Error>().firstOrNull()?.message

    // Show toast/snackbar events from ViewModel
    LaunchedEffect(academyViewModel) {
        academyViewModel.events.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    var pendingToast by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(pendingToast) {
        val msg = pendingToast
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            pendingToast = null
        }
    }
    val emitFeedback: (String) -> Unit = { msg -> pendingToast = msg }

    // Role-based landing redirection: automatically redirect immediately when role changes
    val roleLandingRoute = landingRouteForRole(role)
    val navItems = remember(role, strings) { navItemsForRole(role, strings) }
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    LaunchedEffect(role) {
        val validRoutes = navItemsForRole(role, strings).map { it.route }.toSet() + LakshyaRoutes.SHARED_ROUTES
        val current = navController.currentBackStackEntry?.destination?.route
        if (current != null && current !in validRoutes) {
            navController.navigate(roleLandingRoute) {
                popUpTo(0) { inclusive = true }
                launchSingleTop = true
            }
        }
    }

    fun navigateTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    fun navigateSubRoute(route: String) {
        navController.navigate(route) {
            launchSingleTop = true
        }
    }

    fun openAiTab(tab: String) {
        aiInitialTab = tab
        when (role) {
            UserRole.ADMIN -> {
                adminFormsAiSubTab = "AI"
                navigateTab(LakshyaRoutes.ADMIN_FORMS_AI)
            }
            UserRole.TEACHER -> navigateTab(LakshyaRoutes.TEACHER_AI)
            UserRole.STUDENT -> navigateTab(LakshyaRoutes.STUDENT_AI)
            UserRole.PARENT -> {
                parentMoreSubTab = "AI"
                navigateTab(LakshyaRoutes.PARENT_NOTICES_FORMS)
            }
        }
    }

    fun closeDrawerAnd(action: () -> Unit) {
        action()
        scope.launch { drawerState.close() }
    }

    val drawerMenuItems: List<DrawerMenuAction> = when (role) {
        UserRole.ADMIN -> listOf(
            DrawerMenuAction(strings.navDashboard, Icons.Filled.Dashboard, "drawer_dashboard", currentRoute == LakshyaRoutes.ADMIN_HOME) {
                closeDrawerAnd { navigateTab(LakshyaRoutes.ADMIN_HOME) }
            },
            DrawerMenuAction("Users & Classes (1st–12th)", Icons.Filled.Groups, "drawer_directory", currentRoute == LakshyaRoutes.ADMIN_DIRECTORY) {
                closeDrawerAnd { navigateTab(LakshyaRoutes.ADMIN_DIRECTORY) }
            },
            DrawerMenuAction("Fee Management", Icons.Filled.CurrencyRupee, "drawer_fees", currentRoute == LakshyaRoutes.ADMIN_ACADEMICS && adminAcademicsSubTab == "FEES") {
                closeDrawerAnd { adminAcademicsSubTab = "FEES"; navigateTab(LakshyaRoutes.ADMIN_ACADEMICS) }
            },
            DrawerMenuAction("Exam Schedules & Results", Icons.Filled.CalendarMonth, "drawer_exams", currentRoute == LakshyaRoutes.ADMIN_ACADEMICS && adminAcademicsSubTab == "EXAMS") {
                closeDrawerAnd { adminAcademicsSubTab = "EXAMS"; navigateTab(LakshyaRoutes.ADMIN_ACADEMICS) }
            },
            DrawerMenuAction("Daily Attendance", Icons.Filled.FactCheck, "drawer_attendance", currentRoute == LakshyaRoutes.ADMIN_ACADEMICS && adminAcademicsSubTab == "ATTEND") {
                closeDrawerAnd { adminAcademicsSubTab = "ATTEND"; navigateTab(LakshyaRoutes.ADMIN_ACADEMICS) }
            },
            DrawerMenuAction("Homework, Notes & Tests", Icons.Filled.MenuBook, "drawer_notes", currentRoute == LakshyaRoutes.ADMIN_ACADEMICS && adminAcademicsSubTab == "LEARN") {
                closeDrawerAnd { adminAcademicsSubTab = "LEARN"; navigateTab(LakshyaRoutes.ADMIN_ACADEMICS) }
            },
            DrawerMenuAction("Notice Board", Icons.Filled.Campaign, "drawer_notices", currentRoute == LakshyaRoutes.ADMIN_ACADEMICS && adminAcademicsSubTab == "NOTICES") {
                closeDrawerAnd { adminAcademicsSubTab = "NOTICES"; navigateTab(LakshyaRoutes.ADMIN_ACADEMICS) }
            },
            DrawerMenuAction(strings.googleFormsHub, Icons.Filled.Description, "drawer_forms", currentRoute == LakshyaRoutes.ADMIN_FORMS_AI && adminFormsAiSubTab == "FORMS") {
                closeDrawerAnd { adminFormsAiSubTab = "FORMS"; navigateTab(LakshyaRoutes.ADMIN_FORMS_AI) }
            }
        )
        UserRole.TEACHER -> listOf(
            DrawerMenuAction(strings.navDashboard, Icons.Filled.Dashboard, "drawer_dashboard", currentRoute == LakshyaRoutes.TEACHER_HOME) {
                closeDrawerAnd { navigateTab(LakshyaRoutes.TEACHER_HOME) }
            },
            DrawerMenuAction("Mark Attendance", Icons.Filled.FactCheck, "drawer_attendance", currentRoute == LakshyaRoutes.TEACHER_ATTENDANCE) {
                closeDrawerAnd { navigateTab(LakshyaRoutes.TEACHER_ATTENDANCE) }
            },
            DrawerMenuAction("Homework & Notes PDF", Icons.Filled.MenuBook, "drawer_notes", currentRoute == LakshyaRoutes.TEACHER_ACADEMICS && teacherAcademicsSubTab == "LEARN") {
                closeDrawerAnd { teacherAcademicsSubTab = "LEARN"; navigateTab(LakshyaRoutes.TEACHER_ACADEMICS) }
            },
            DrawerMenuAction("Exam Schedules & Marks", Icons.Filled.CalendarMonth, "drawer_exams", currentRoute == LakshyaRoutes.TEACHER_ACADEMICS && teacherAcademicsSubTab == "EXAMS") {
                closeDrawerAnd { teacherAcademicsSubTab = "EXAMS"; navigateTab(LakshyaRoutes.TEACHER_ACADEMICS) }
            },
            DrawerMenuAction("Notice Board", Icons.Filled.Campaign, "drawer_notices", currentRoute == LakshyaRoutes.TEACHER_ACADEMICS && teacherAcademicsSubTab == "NOTICES") {
                closeDrawerAnd { teacherAcademicsSubTab = "NOTICES"; navigateTab(LakshyaRoutes.TEACHER_ACADEMICS) }
            },
            DrawerMenuAction(strings.googleFormsHub, Icons.Filled.Description, "drawer_forms", currentRoute == LakshyaRoutes.TEACHER_MORE && teacherMoreSubTab == "FORMS") {
                closeDrawerAnd { teacherMoreSubTab = "FORMS"; navigateTab(LakshyaRoutes.TEACHER_MORE) }
            }
        )
        UserRole.STUDENT -> listOf(
            DrawerMenuAction(strings.navDashboard, Icons.Filled.Dashboard, "drawer_dashboard", currentRoute == LakshyaRoutes.STUDENT_HOME) {
                closeDrawerAnd { navigateTab(LakshyaRoutes.STUDENT_HOME) }
            },
            DrawerMenuAction("Homework, Notes & Tests", Icons.Filled.MenuBook, "drawer_notes", currentRoute == LakshyaRoutes.STUDENT_LEARN) {
                closeDrawerAnd { navigateTab(LakshyaRoutes.STUDENT_LEARN) }
            },
            DrawerMenuAction("Exam Schedule, Timetable & Results", Icons.Filled.CalendarMonth, "drawer_exams", currentRoute == LakshyaRoutes.STUDENT_SCHEDULE) {
                closeDrawerAnd { navigateTab(LakshyaRoutes.STUDENT_SCHEDULE) }
            },
            DrawerMenuAction("Notice Board", Icons.Filled.Campaign, "drawer_notices", currentRoute == LakshyaRoutes.STUDENT_MORE && studentMoreSubTab == "NOTICES") {
                closeDrawerAnd { studentMoreSubTab = "NOTICES"; navigateTab(LakshyaRoutes.STUDENT_MORE) }
            },
            DrawerMenuAction(strings.googleFormsHub, Icons.Filled.Description, "drawer_forms", currentRoute == LakshyaRoutes.STUDENT_MORE && studentMoreSubTab == "FORMS") {
                closeDrawerAnd { studentMoreSubTab = "FORMS"; navigateTab(LakshyaRoutes.STUDENT_MORE) }
            },
            DrawerMenuAction("Fee Details", Icons.Filled.CurrencyRupee, "drawer_fees", currentRoute == LakshyaRoutes.STUDENT_MORE && studentMoreSubTab == "FEES") {
                closeDrawerAnd { studentMoreSubTab = "FEES"; navigateTab(LakshyaRoutes.STUDENT_MORE) }
            }
        )
        UserRole.PARENT -> listOf(
            DrawerMenuAction(strings.navDashboard, Icons.Filled.Dashboard, "drawer_dashboard", currentRoute == LakshyaRoutes.PARENT_HOME) {
                closeDrawerAnd { navigateTab(LakshyaRoutes.PARENT_HOME) }
            },
            DrawerMenuAction("Child Attendance & Results", Icons.Filled.TrendingUp, "drawer_progress", currentRoute == LakshyaRoutes.PARENT_PROGRESS && parentProgressSubTab == "PROGRESS") {
                closeDrawerAnd { parentProgressSubTab = "PROGRESS"; navigateTab(LakshyaRoutes.PARENT_PROGRESS) }
            },
            DrawerMenuAction("Child Homework & Notes", Icons.Filled.MenuBook, "drawer_homework", currentRoute == LakshyaRoutes.PARENT_PROGRESS && parentProgressSubTab == "HOMEWORK") {
                closeDrawerAnd { parentProgressSubTab = "HOMEWORK"; navigateTab(LakshyaRoutes.PARENT_PROGRESS) }
            },
            DrawerMenuAction("Fee Details & Receipts", Icons.Filled.CurrencyRupee, "drawer_fees", currentRoute == LakshyaRoutes.PARENT_FEES) {
                closeDrawerAnd { navigateTab(LakshyaRoutes.PARENT_FEES) }
            },
            DrawerMenuAction("Notice Board", Icons.Filled.Campaign, "drawer_notices", currentRoute == LakshyaRoutes.PARENT_NOTICES_FORMS && parentMoreSubTab == "NOTICES") {
                closeDrawerAnd { parentMoreSubTab = "NOTICES"; navigateTab(LakshyaRoutes.PARENT_NOTICES_FORMS) }
            },
            DrawerMenuAction(strings.googleFormsHub, Icons.Filled.Description, "drawer_forms", currentRoute == LakshyaRoutes.PARENT_NOTICES_FORMS && parentMoreSubTab == "FORMS") {
                closeDrawerAnd { parentMoreSubTab = "FORMS"; navigateTab(LakshyaRoutes.PARENT_NOTICES_FORMS) }
            }
        )
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                modifier = Modifier.testTag("lakshya_logo_menu_drawer")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                ) {
                    // Branded Lakshya Academy Drawer Header (respects chosen Theme Palette)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        MaterialTheme.colorScheme.primary,
                                        MaterialTheme.colorScheme.secondary
                                    )
                                )
                            )
                            .padding(horizontal = 18.dp, vertical = 22.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                LakshyaLogoBadge(size = 56.dp)
                                Column {
                                    Text(
                                        text = strings.appName,
                                        style = MaterialTheme.typography.titleLarge,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "${strings.roleLabel(role)} Portal • Class 1st–12th",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color.White.copy(alpha = 0.88f)
                                    )
                                }
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.LocationOn,
                                    contentDescription = null,
                                    tint = Color(0xFFFDE68A),
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = strings.academyAddress,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.9f)
                                )
                            }
                            Surface(
                                color = Color.White.copy(alpha = 0.16f),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text(
                                    text = "${profile.name} (${profile.email})",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(8.dp))

                    Text(
                        text = "ACADEMY MENU",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 6.dp)
                    )
                    drawerMenuItems.forEach { item ->
                        NavigationDrawerItem(
                            label = { Text(item.label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                            selected = item.selected,
                            onClick = item.onClick,
                            icon = { Icon(item.icon, contentDescription = item.label) },
                            modifier = Modifier
                                .padding(horizontal = 12.dp, vertical = 2.dp)
                                .testTag(item.tag)
                        )
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp, horizontal = 16.dp))

                    Text(
                        text = "TUITION & STUDENT PORTAL",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 6.dp)
                    )
                    NavigationDrawerItem(
                        label = { Text(strings.studentProfile) },
                        selected = currentRoute == LakshyaRoutes.STUDENT_PROFILE,
                        onClick = { closeDrawerAnd { navigateSubRoute(LakshyaRoutes.STUDENT_PROFILE) } },
                        icon = { Icon(Icons.Filled.Person, contentDescription = strings.studentProfile) },
                        modifier = Modifier
                            .padding(horizontal = 12.dp, vertical = 2.dp)
                            .testTag("drawer_student_profile")
                    )
                    NavigationDrawerItem(
                        label = { Text("Academics, Tests & Calendar") },
                        selected = currentRoute == LakshyaRoutes.ACADEMICS_HUB,
                        onClick = { closeDrawerAnd { navigateSubRoute(LakshyaRoutes.ACADEMICS_HUB) } },
                        icon = { Icon(Icons.Filled.EmojiEvents, contentDescription = strings.academicPerformance) },
                        modifier = Modifier
                            .padding(horizontal = 12.dp, vertical = 2.dp)
                            .testTag("drawer_academics_hub")
                    )
                    NavigationDrawerItem(
                        label = { Text(strings.tuitionDiary) },
                        selected = currentRoute == LakshyaRoutes.TUITION_DIARY,
                        onClick = { closeDrawerAnd { navigateSubRoute(LakshyaRoutes.TUITION_DIARY) } },
                        icon = { Icon(Icons.Filled.Book, contentDescription = strings.tuitionDiary) },
                        modifier = Modifier
                            .padding(horizontal = 12.dp, vertical = 2.dp)
                            .testTag("drawer_tuition_diary")
                    )
                    NavigationDrawerItem(
                        label = { Text("${strings.photoGallery} & ${strings.videoGallery}") },
                        selected = currentRoute == LakshyaRoutes.GALLERY,
                        onClick = { closeDrawerAnd { navigateSubRoute(LakshyaRoutes.GALLERY) } },
                        icon = { Icon(Icons.Filled.PhotoLibrary, contentDescription = strings.photoGallery) },
                        modifier = Modifier
                            .padding(horizontal = 12.dp, vertical = 2.dp)
                            .testTag("drawer_gallery")
                    )
                    NavigationDrawerItem(
                        label = { Text(strings.tuitionVideos) },
                        selected = currentRoute == LakshyaRoutes.TUITION_VIDEOS,
                        onClick = { closeDrawerAnd { navigateSubRoute(LakshyaRoutes.TUITION_VIDEOS) } },
                        icon = { Icon(Icons.Filled.OndemandVideo, contentDescription = strings.tuitionVideos) },
                        modifier = Modifier
                            .padding(horizontal = 12.dp, vertical = 2.dp)
                            .testTag("drawer_tuition_videos")
                    )
                    NavigationDrawerItem(
                        label = {
                            Text(
                                if (activeComplaintsCount > 0) "${strings.tuitionCommunication} ($activeComplaintsCount)"
                                else strings.tuitionCommunication
                            )
                        },
                        selected = currentRoute == LakshyaRoutes.COMMUNICATION || currentRoute == LakshyaRoutes.COMMUNICATION_BUG,
                        onClick = { closeDrawerAnd { navigateSubRoute(LakshyaRoutes.COMMUNICATION) } },
                        icon = { Icon(Icons.Filled.Forum, contentDescription = strings.tuitionCommunication) },
                        modifier = Modifier
                            .padding(horizontal = 12.dp, vertical = 2.dp)
                            .testTag("drawer_communication")
                    )
                    NavigationDrawerItem(
                        label = { Text(strings.emergencyAndTeachers) },
                        selected = currentRoute == LakshyaRoutes.EMERGENCY_TEACHERS,
                        onClick = { closeDrawerAnd { navigateSubRoute(LakshyaRoutes.EMERGENCY_TEACHERS) } },
                        icon = { Icon(Icons.Filled.ContactEmergency, contentDescription = strings.emergencyAndTeachers) },
                        modifier = Modifier
                            .padding(horizontal = 12.dp, vertical = 2.dp)
                            .testTag("drawer_emergency")
                    )

                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp, horizontal = 16.dp))

                    Text(
                        text = "GEMINI AI STUDIO (CLASS 1ST – 12TH)",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 6.dp)
                    )
                    NavigationDrawerItem(
                        label = { Text(strings.aiAssistant) },
                        selected = false,
                        onClick = { closeDrawerAnd { openAiTab("CHAT") } },
                        icon = { Icon(Icons.Filled.AutoAwesome, contentDescription = strings.aiAssistant) },
                        modifier = Modifier
                            .padding(horizontal = 12.dp, vertical = 2.dp)
                            .testTag("drawer_ai_chat")
                    )
                    NavigationDrawerItem(
                        label = { Text("${strings.aiStudyHelper} (1st–12th)") },
                        selected = false,
                        onClick = { closeDrawerAnd { openAiTab("STUDY") } },
                        icon = { Icon(Icons.Filled.School, contentDescription = strings.aiStudyHelper) },
                        modifier = Modifier
                            .padding(horizontal = 12.dp, vertical = 2.dp)
                            .testTag("drawer_ai_study")
                    )
                    NavigationDrawerItem(
                        label = { Text(strings.aiImageStudio) },
                        selected = false,
                        onClick = { closeDrawerAnd { openAiTab("IMAGE") } },
                        icon = { Icon(Icons.Filled.Image, contentDescription = strings.aiImageStudio) },
                        modifier = Modifier
                            .padding(horizontal = 12.dp, vertical = 2.dp)
                            .testTag("drawer_ai_visuals")
                    )
                    NavigationDrawerItem(
                        label = { Text(strings.audioTranscriber) },
                        selected = false,
                        onClick = { closeDrawerAnd { openAiTab("AUDIO") } },
                        icon = { Icon(Icons.Filled.GraphicEq, contentDescription = strings.audioTranscriber) },
                        modifier = Modifier
                            .padding(horizontal = 12.dp, vertical = 2.dp)
                            .testTag("drawer_ai_audio")
                    )

                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp, horizontal = 16.dp))

                    Text(
                        text = "TOOLS & ACCOUNT",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 6.dp)
                    )
                    NavigationDrawerItem(
                        label = { Text(strings.settingsTitle) },
                        selected = currentRoute == LakshyaRoutes.SETTINGS,
                        onClick = { closeDrawerAnd { navigateSubRoute(LakshyaRoutes.SETTINGS) } },
                        icon = { Icon(Icons.Filled.Settings, contentDescription = strings.settingsTitle) },
                        modifier = Modifier
                            .padding(horizontal = 12.dp, vertical = 2.dp)
                            .testTag("drawer_settings")
                    )
                    NavigationDrawerItem(
                        label = { Text("${strings.notificationCenter}${if (unreadCount > 0) " ($unreadCount)" else ""}") },
                        selected = false,
                        onClick = { closeDrawerAnd { showNotificationCenter = true } },
                        icon = { Icon(Icons.Filled.Notifications, contentDescription = strings.notificationCenter) },
                        modifier = Modifier
                            .padding(horizontal = 12.dp, vertical = 2.dp)
                            .testTag("drawer_notifications")
                    )
                    NavigationDrawerItem(
                        label = { Text("Refresh & Sync Data") },
                        selected = false,
                        onClick = { closeDrawerAnd { academyViewModel.refreshData() } },
                        icon = { Icon(Icons.Filled.Refresh, contentDescription = "Refresh") },
                        modifier = Modifier
                            .padding(horizontal = 12.dp, vertical = 2.dp)
                            .testTag("drawer_refresh_data")
                    )
                    NavigationDrawerItem(
                        label = { Text("Switch Language (${language.label})") },
                        selected = false,
                        onClick = { closeDrawerAnd { onToggleLanguage() } },
                        icon = { Icon(Icons.Filled.Translate, contentDescription = "Language") },
                        modifier = Modifier
                            .padding(horizontal = 12.dp, vertical = 2.dp)
                            .testTag("drawer_language")
                    )
                    NavigationDrawerItem(
                        label = { Text(strings.contactAcademy) },
                        selected = currentRoute == LakshyaRoutes.ACADEMY_PROFILE,
                        onClick = {
                            closeDrawerAnd {
                                when (role) {
                                    UserRole.ADMIN, UserRole.PARENT -> navigateTab(LakshyaRoutes.ACADEMY_PROFILE)
                                    UserRole.TEACHER -> {
                                        teacherMoreSubTab = "ACADEMY"
                                        navigateTab(LakshyaRoutes.TEACHER_MORE)
                                    }
                                    UserRole.STUDENT -> {
                                        studentMoreSubTab = "ACADEMY"
                                        navigateTab(LakshyaRoutes.STUDENT_MORE)
                                    }
                                }
                            }
                        },
                        icon = { Icon(Icons.Filled.LocationOn, contentDescription = strings.contactAcademy) },
                        modifier = Modifier
                            .padding(horizontal = 12.dp, vertical = 2.dp)
                            .testTag("drawer_contact")
                    )
                    NavigationDrawerItem(
                        label = { Text(strings.signOut, color = CrestCrimson) },
                        selected = false,
                        onClick = { closeDrawerAnd { onSignOut() } },
                        icon = { Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = strings.signOut, tint = CrestCrimson) },
                        modifier = Modifier
                            .padding(horizontal = 12.dp, vertical = 2.dp)
                            .testTag("drawer_sign_out")
                    )
                    Spacer(Modifier.height(16.dp))
                }
            }
        }
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 840.dp

            Scaffold(
                snackbarHost = { SnackbarHost(snackbarHostState) },
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                topBar = {
                    TopAppBar(
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.surface,
                            titleContentColor = MaterialTheme.colorScheme.onSurface
                        ),
                        title = {
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { scope.launch { drawerState.open() } }
                                    .padding(end = 8.dp, top = 4.dp, bottom = 4.dp)
                                    .testTag("logo_menu_button"),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(contentAlignment = Alignment.BottomEnd) {
                                    LakshyaLogoBadge(size = 40.dp)
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(16.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Menu,
                                            contentDescription = "Open Academy Menu",
                                            tint = Color.White,
                                            modifier = Modifier.padding(2.dp)
                                        )
                                    }
                                }
                                Column {
                                    Text(
                                        text = strings.appName,
                                        style = MaterialTheme.typography.titleMedium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${strings.roleLabel(role)} • Menu",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        },
                        actions = {
                            IconButton(
                                onClick = { academyViewModel.refreshData() },
                                enabled = !isRefreshing,
                                modifier = Modifier.testTag("refresh_app_button")
                            ) {
                                if (isRefreshing) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(20.dp),
                                        strokeWidth = 2.dp,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Filled.Refresh,
                                        contentDescription = "Refresh App Data",
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                            IconButton(
                                onClick = { showNotificationCenter = true },
                                modifier = Modifier.testTag("notification_bell_button")
                            ) {
                                BadgedBox(
                                    badge = {
                                        if (unreadCount > 0) {
                                            Badge { Text(if (unreadCount > 9) "9+" else "$unreadCount") }
                                        }
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Notifications,
                                        contentDescription = strings.notificationCenter,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                            IconButton(
                                onClick = { navigateSubRoute(LakshyaRoutes.SETTINGS) },
                                modifier = Modifier.testTag("topbar_settings_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Settings,
                                    contentDescription = strings.settingsTitle,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                            LanguageToggleChip(
                                language = language,
                                onToggle = onToggleLanguage,
                                modifier = Modifier.padding(end = 6.dp)
                            )
                        }
                    )
                },
                bottomBar = {
                    if (!useRail) {
                        NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                            navItems.forEach { item ->
                                NavigationBarItem(
                                    selected = currentRoute == item.route,
                                    onClick = { navigateTab(item.route) },
                                    icon = { Icon(item.icon, contentDescription = item.label) },
                                    label = {
                                        Text(
                                            text = item.label,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    },
                                    modifier = Modifier.testTag("nav_${item.route}")
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (useRail) {
                        NavigationRail(containerColor = MaterialTheme.colorScheme.surface) {
                            navItems.forEach { item ->
                                NavigationRailItem(
                                    selected = currentRoute == item.route,
                                    onClick = { navigateTab(item.route) },
                                    icon = { Icon(item.icon, contentDescription = item.label) },
                                    label = { Text(item.label, maxLines = 1) },
                                    modifier = Modifier.testTag("rail_${item.route}")
                                )
                            }
                        }
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        if (!firstError.isNullOrBlank()) {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 6.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = firstError,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onErrorContainer,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    TextButton(
                                        onClick = { academyViewModel.refreshData() },
                                        modifier = Modifier.testTag("error_banner_refresh_button")
                                    ) {
                                        Text("Refresh")
                                    }
                                }
                            }
                        }

                        PullToRefreshBox(
                            isRefreshing = isRefreshing,
                            onRefresh = { academyViewModel.refreshData() },
                            modifier = Modifier.fillMaxSize()
                        ) {
                            NavHost(
                                navController = navController,
                                startDestination = roleLandingRoute,
                                modifier = Modifier.fillMaxSize(),
                                enterTransition = {
                                    fadeIn(animationSpec = tween(240)) + slideInHorizontally(
                                        initialOffsetX = { it / 14 },
                                        animationSpec = tween(240)
                                    )
                                },
                                exitTransition = { fadeOut(animationSpec = tween(180)) },
                                popEnterTransition = {
                                    fadeIn(animationSpec = tween(220)) + slideInHorizontally(
                                        initialOffsetX = { -it / 14 },
                                        animationSpec = tween(220)
                                    )
                                },
                                popExitTransition = {
                                    fadeOut(animationSpec = tween(180)) + slideOutHorizontally(
                                        targetOffsetX = { it / 14 },
                                        animationSpec = tween(180)
                                    )
                                }
                            ) {
                                // ==================== ADMIN DESTINATIONS ====================
                                composable(LakshyaRoutes.ADMIN_HOME) {
                                    AdminDashboardScreen(
                                        profile = profile,
                                        directory = directory,
                                        classes = classes,
                                        fees = fees,
                                        formSubmissions = formSubmissions,
                                        notices = notices,
                                        onOpenNotifications = { showNotificationCenter = true },
                                        onNavigateDirectory = { navigateTab(LakshyaRoutes.ADMIN_DIRECTORY) },
                                        onNavigateAcademics = { navigateTab(LakshyaRoutes.ADMIN_ACADEMICS) },
                                        onNavigateFormsAi = { navigateTab(LakshyaRoutes.ADMIN_FORMS_AI) },
                                        onApproveUser = { user, requestedRole ->
                                            academyViewModel.adminUpdateUserRole(user.uid, requestedRole, true)
                                        },
                                        activeComplaintsCount = activeComplaintsCount,
                                        onNavigateGallery = { navigateSubRoute(LakshyaRoutes.GALLERY) },
                                        onNavigateAcademicsHub = { navigateSubRoute(LakshyaRoutes.ACADEMICS_HUB) },
                                        onNavigateCommunication = { navigateSubRoute(LakshyaRoutes.COMMUNICATION) },
                                        onNavigateTuitionDiary = { navigateSubRoute(LakshyaRoutes.TUITION_DIARY) },
                                        onNavigateTeachers = { navigateSubRoute(LakshyaRoutes.EMERGENCY_TEACHERS) },
                                        onNavigateSettings = { navigateSubRoute(LakshyaRoutes.SETTINGS) }
                                    )
                                }

                                composable(LakshyaRoutes.ADMIN_DIRECTORY) {
                                    AdminDirectoryScreen(
                                        directory = directory,
                                        classes = classes,
                                        onAddMember = { n, e, p, r, c, roll, child ->
                                            academyViewModel.adminAddMember(n, e, p, r, c, roll, child)
                                        },
                                        onUpdateRole = { uid, newRole, approved, cls, child ->
                                            academyViewModel.adminUpdateUserRole(uid, newRole, approved, cls, child)
                                        },
                                        onAddClass = { n, t, sched, tt ->
                                            academyViewModel.addClass(n, t, sched, tt)
                                        },
                                        currentAdminUid = profile.uid,
                                        onDeleteMember = { target ->
                                            academyViewModel.adminDeleteMember(target.uid)
                                        }
                                    )
                                }

                                composable(LakshyaRoutes.ADMIN_ACADEMICS) {
                                    Column(modifier = Modifier.fillMaxSize()) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 16.dp, vertical = 8.dp),
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            FilterChip(selected = adminAcademicsSubTab == "FEES", onClick = { adminAcademicsSubTab = "FEES" }, label = { Text("Fees") })
                                            FilterChip(selected = adminAcademicsSubTab == "EXAMS", onClick = { adminAcademicsSubTab = "EXAMS" }, label = { Text("Exams") })
                                            FilterChip(selected = adminAcademicsSubTab == "ATTEND", onClick = { adminAcademicsSubTab = "ATTEND" }, label = { Text("Attend.") })
                                            FilterChip(selected = adminAcademicsSubTab == "LEARN", onClick = { adminAcademicsSubTab = "LEARN" }, label = { Text("Notes") })
                                            FilterChip(selected = adminAcademicsSubTab == "NOTICES", onClick = { adminAcademicsSubTab = "NOTICES" }, label = { Text("Notices") })
                                        }
                                        Box(modifier = Modifier.weight(1f)) {
                                            when (adminAcademicsSubTab) {
                                                "FEES" -> FeesScreen(
                                                    profile = profile,
                                                    fees = fees,
                                                    students = students,
                                                    onAddFee = { sId, sName, cls, m, amt, due, st, note ->
                                                        academyViewModel.addFeeRecord(sId, sName, cls, m, amt, due, st, note)
                                                    },
                                                    onUpdateFeeStatus = { id, st, note ->
                                                        academyViewModel.updateFeeStatus(id, st, note)
                                                    },
                                                    onOpenFeeSubmissionForm = {
                                                        adminFormsAiSubTab = "FORMS"
                                                        navigateTab(LakshyaRoutes.ADMIN_FORMS_AI)
                                                    }
                                                )
                                                "EXAMS" -> ScheduleAndProgressScreen(
                                                    profile = profile,
                                                    classes = classes,
                                                    exams = exams,
                                                    results = results,
                                                    attendance = attendance,
                                                    students = students,
                                                    onAddExam = { t, c, s, d, slot, max, syl ->
                                                        academyViewModel.addExam(t, c, s, d, slot, max, syl)
                                                    },
                                                    onPublishResult = { sId, sName, cls, ex, sub, m, max, rem ->
                                                        academyViewModel.publishResult(sId, sName, cls, ex, sub, m, max, rem)
                                                    },
                                                    onFeedback = emitFeedback
                                                )
                                                "ATTEND" -> StaffAttendanceScreen(
                                                    students = students,
                                                    attendance = attendance,
                                                    onMarkAttendance = { sId, sName, cls, dt, st ->
                                                        academyViewModel.markAttendance(sId, sName, cls, dt, st)
                                                    }
                                                )
                                                "LEARN" -> LearningHubScreen(
                                                    profile = profile,
                                                    homework = homework,
                                                    submissions = submissions,
                                                    materials = materials,
                                                    onlineTests = onlineTests,
                                                    attempts = attempts,
                                                    onAddHomework = { c, s, t, d, due ->
                                                        academyViewModel.addHomework(c, s, t, d, due, profile.name)
                                                    },
                                                    onSubmitAssignment = { hwId, ans, url ->
                                                        academyViewModel.submitAssignment(hwId, profile.name, profile.classId, ans, url)
                                                    },
                                                    onAddMaterial = { c, s, t, content, pdf ->
                                                        academyViewModel.addStudyMaterial(c, s, t, content, pdf, profile.name)
                                                    },
                                                    onCreateOnlineTest = { t, c, s, dur, qs ->
                                                        academyViewModel.createOnlineTest(t, c, s, dur, qs)
                                                    },
                                                    onSubmitTestAttempt = { tId, tTitle, sc, tot ->
                                                        academyViewModel.submitTestAttempt(tId, tTitle, profile.name, sc, tot)
                                                    },
                                                    onFeedback = emitFeedback
                                                )
                                                else -> NoticeBoardScreen(
                                                    profile = profile,
                                                    notices = notices,
                                                    onPublishNotice = { t, b, r, c, p ->
                                                        academyViewModel.publishNotice(t, b, r, c, p, profile.name)
                                                    },
                                                    onFeedback = emitFeedback
                                                )
                                            }
                                        }
                                    }
                                }

                                composable(LakshyaRoutes.ADMIN_FORMS_AI) {
                                    Column(modifier = Modifier.fillMaxSize()) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 16.dp, vertical = 8.dp),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            FilterChip(
                                                selected = adminFormsAiSubTab == "FORMS",
                                                onClick = { adminFormsAiSubTab = "FORMS" },
                                                label = { Text(strings.googleFormsHub) }
                                            )
                                            FilterChip(
                                                selected = adminFormsAiSubTab == "AI",
                                                onClick = { adminFormsAiSubTab = "AI" },
                                                label = { Text(strings.navAiTutor) }
                                            )
                                        }
                                        Box(modifier = Modifier.weight(1f)) {
                                            if (adminFormsAiSubTab == "FORMS") {
                                                GoogleFormsHubScreen(
                                                    profile = profile,
                                                    formConfigs = formConfigs,
                                                    formSubmissions = formSubmissions,
                                                    onSaveFormConfig = { ft, t, url ->
                                                        academyViewModel.saveFormConfig(ft, t, url)
                                                    },
                                                    onSubmitForm = { ft, app, ph, cls, det, extra ->
                                                        academyViewModel.submitForm(ft, profile.name, app, ph, cls, det, extra)
                                                    },
                                                    onUpdateSubmissionStatus = { id, st ->
                                                        academyViewModel.updateFormStatus(id, st)
                                                    },
                                                    onFeedback = emitFeedback
                                                )
                                            } else {
                                                AiStudioScreen(
                                                    profile = profile,
                                                    aiViewModel = aiViewModel,
                                                    onSaveTranscriptAsNote = { title, subject, content ->
                                                        academyViewModel.addStudyMaterial(
                                                            profile.classId.ifBlank { "Class 10" },
                                                            subject,
                                                            title,
                                                            content,
                                                            "",
                                                            profile.name
                                                        )
                                                    },
                                                    onFeedback = emitFeedback,
                                                    initialTab = aiInitialTab
                                                )
                                            }
                                        }
                                    }
                                }

                                // ==================== TEACHER DESTINATIONS ====================
                                composable(LakshyaRoutes.TEACHER_HOME) {
                                    TeacherDashboardScreen(
                                        profile = profile,
                                        students = students,
                                        homework = homework,
                                        materials = materials,
                                        results = results,
                                        notices = notices,
                                        onOpenNotifications = { showNotificationCenter = true },
                                        onNavigateAttendance = { navigateTab(LakshyaRoutes.TEACHER_ATTENDANCE) },
                                        onNavigateAcademics = { navigateTab(LakshyaRoutes.TEACHER_ACADEMICS) },
                                        onNavigateAi = { navigateTab(LakshyaRoutes.TEACHER_AI) }
                                    )
                                }

                                composable(LakshyaRoutes.TEACHER_ATTENDANCE) {
                                    StaffAttendanceScreen(
                                        students = students,
                                        attendance = attendance,
                                        onMarkAttendance = { sId, sName, cls, dt, st ->
                                            academyViewModel.markAttendance(sId, sName, cls, dt, st)
                                        }
                                    )
                                }

                                composable(LakshyaRoutes.TEACHER_ACADEMICS) {
                                    Column(modifier = Modifier.fillMaxSize()) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 16.dp, vertical = 8.dp),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            FilterChip(selected = teacherAcademicsSubTab == "LEARN", onClick = { teacherAcademicsSubTab = "LEARN" }, label = { Text("HW & Notes") })
                                            FilterChip(selected = teacherAcademicsSubTab == "EXAMS", onClick = { teacherAcademicsSubTab = "EXAMS" }, label = { Text("Exams & Marks") })
                                            FilterChip(selected = teacherAcademicsSubTab == "NOTICES", onClick = { teacherAcademicsSubTab = "NOTICES" }, label = { Text("Notices") })
                                        }
                                        Box(modifier = Modifier.weight(1f)) {
                                            when (teacherAcademicsSubTab) {
                                                "LEARN" -> LearningHubScreen(
                                                    profile = profile,
                                                    homework = homework,
                                                    submissions = submissions,
                                                    materials = materials,
                                                    onlineTests = onlineTests,
                                                    attempts = attempts,
                                                    onAddHomework = { c, s, t, d, due ->
                                                        academyViewModel.addHomework(c, s, t, d, due, profile.name)
                                                    },
                                                    onSubmitAssignment = { hwId, ans, url ->
                                                        academyViewModel.submitAssignment(hwId, profile.name, profile.classId, ans, url)
                                                    },
                                                    onAddMaterial = { c, s, t, content, pdf ->
                                                        academyViewModel.addStudyMaterial(c, s, t, content, pdf, profile.name)
                                                    },
                                                    onCreateOnlineTest = { t, c, s, dur, qs ->
                                                        academyViewModel.createOnlineTest(t, c, s, dur, qs)
                                                    },
                                                    onSubmitTestAttempt = { tId, tTitle, sc, tot ->
                                                        academyViewModel.submitTestAttempt(tId, tTitle, profile.name, sc, tot)
                                                    },
                                                    onFeedback = emitFeedback
                                                )
                                                "EXAMS" -> ScheduleAndProgressScreen(
                                                    profile = profile,
                                                    classes = classes,
                                                    exams = exams,
                                                    results = results,
                                                    attendance = attendance,
                                                    students = students,
                                                    onAddExam = { t, c, s, d, slot, max, syl ->
                                                        academyViewModel.addExam(t, c, s, d, slot, max, syl)
                                                    },
                                                    onPublishResult = { sId, sName, cls, ex, sub, m, max, rem ->
                                                        academyViewModel.publishResult(sId, sName, cls, ex, sub, m, max, rem)
                                                    },
                                                    onFeedback = emitFeedback
                                                )
                                                else -> NoticeBoardScreen(
                                                    profile = profile,
                                                    notices = notices,
                                                    onPublishNotice = { t, b, r, c, p ->
                                                        academyViewModel.publishNotice(t, b, r, c, p, profile.name)
                                                    },
                                                    onFeedback = emitFeedback
                                                )
                                            }
                                        }
                                    }
                                }

                                composable(LakshyaRoutes.TEACHER_AI) {
                                    AiStudioScreen(
                                        profile = profile,
                                        aiViewModel = aiViewModel,
                                        onSaveTranscriptAsNote = { title, subject, content ->
                                            academyViewModel.addStudyMaterial(
                                                profile.classId.ifBlank { "Class 10" },
                                                subject,
                                                title,
                                                content,
                                                "",
                                                profile.name
                                            )
                                        },
                                        onFeedback = emitFeedback,
                                        initialTab = aiInitialTab
                                    )
                                }

                                composable(LakshyaRoutes.TEACHER_MORE) {
                                    Column(modifier = Modifier.fillMaxSize()) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 16.dp, vertical = 8.dp),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            FilterChip(selected = teacherMoreSubTab == "FORMS", onClick = { teacherMoreSubTab = "FORMS" }, label = { Text(strings.googleFormsHub) })
                                            FilterChip(selected = teacherMoreSubTab == "ACADEMY", onClick = { teacherMoreSubTab = "ACADEMY" }, label = { Text(strings.contactAcademy) })
                                        }
                                        Box(modifier = Modifier.weight(1f)) {
                                            if (teacherMoreSubTab == "FORMS") {
                                                GoogleFormsHubScreen(
                                                    profile = profile,
                                                    formConfigs = formConfigs,
                                                    formSubmissions = formSubmissions,
                                                    onSaveFormConfig = { ft, t, url -> academyViewModel.saveFormConfig(ft, t, url) },
                                                    onSubmitForm = { ft, app, ph, cls, det, extra ->
                                                        academyViewModel.submitForm(ft, profile.name, app, ph, cls, det, extra)
                                                    },
                                                    onUpdateSubmissionStatus = { id, st -> academyViewModel.updateFormStatus(id, st) },
                                                    onFeedback = emitFeedback
                                                )
                                            } else {
                                                AcademyProfileAndContactScreen(
                                                    profile = profile,
                                                    onToggleLanguage = onToggleLanguage,
                                                    onSignOut = onSignOut,
                                                    onFeedback = emitFeedback
                                                )
                                            }
                                        }
                                    }
                                }

                                // ==================== STUDENT DESTINATIONS ====================
                                composable(LakshyaRoutes.STUDENT_HOME) {
                                    StudentDashboardScreen(
                                        profile = profile,
                                        attendance = attendance,
                                        homework = homework,
                                        exams = exams,
                                        results = results,
                                        notices = notices,
                                        onNavigateLearn = { navigateTab(LakshyaRoutes.STUDENT_LEARN) },
                                        onNavigateAi = { navigateTab(LakshyaRoutes.STUDENT_AI) },
                                        onNavigateSchedule = { navigateTab(LakshyaRoutes.STUDENT_SCHEDULE) },
                                        onNavigateProfile = { navigateSubRoute(LakshyaRoutes.STUDENT_PROFILE) },
                                        onNavigateAcademicsHub = { navigateSubRoute(LakshyaRoutes.ACADEMICS_HUB) },
                                        onNavigateTuitionDiary = { navigateSubRoute(LakshyaRoutes.TUITION_DIARY) },
                                        onNavigateGallery = { navigateSubRoute(LakshyaRoutes.GALLERY) },
                                        onNavigateCommunication = { navigateSubRoute(LakshyaRoutes.COMMUNICATION) },
                                        onNavigateEmergency = { navigateSubRoute(LakshyaRoutes.EMERGENCY_TEACHERS) },
                                        onNavigateTuitionVideos = { navigateSubRoute(LakshyaRoutes.TUITION_VIDEOS) },
                                        onNavigateSettings = { navigateSubRoute(LakshyaRoutes.SETTINGS) },
                                        defaultShiftSummary = defaultShiftSummary
                                    )
                                }

                                composable(LakshyaRoutes.STUDENT_LEARN) {
                                    LearningHubScreen(
                                        profile = profile,
                                        homework = homework,
                                        submissions = submissions,
                                        materials = materials,
                                        onlineTests = onlineTests,
                                        attempts = attempts,
                                        onAddHomework = { _, _, _, _, _ -> },
                                        onSubmitAssignment = { hwId, ans, url ->
                                            academyViewModel.submitAssignment(hwId, profile.name, profile.classId, ans, url)
                                        },
                                        onAddMaterial = { _, _, _, _, _ -> },
                                        onCreateOnlineTest = { _, _, _, _, _ -> },
                                        onSubmitTestAttempt = { tId, tTitle, sc, tot ->
                                            academyViewModel.submitTestAttempt(tId, tTitle, profile.name, sc, tot)
                                        },
                                        onFeedback = emitFeedback
                                    )
                                }

                                composable(LakshyaRoutes.STUDENT_AI) {
                                    AiStudioScreen(
                                        profile = profile,
                                        aiViewModel = aiViewModel,
                                        onSaveTranscriptAsNote = { _, _, _ -> },
                                        onFeedback = emitFeedback,
                                        initialTab = aiInitialTab
                                    )
                                }

                                composable(LakshyaRoutes.STUDENT_SCHEDULE) {
                                    ScheduleAndProgressScreen(
                                        profile = profile,
                                        classes = classes,
                                        exams = exams,
                                        results = results,
                                        attendance = attendance,
                                        students = students,
                                        onAddExam = { _, _, _, _, _, _, _ -> },
                                        onPublishResult = { _, _, _, _, _, _, _, _ -> },
                                        onFeedback = emitFeedback
                                    )
                                }

                                composable(LakshyaRoutes.STUDENT_MORE) {
                                    Column(modifier = Modifier.fillMaxSize()) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 16.dp, vertical = 8.dp),
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            FilterChip(selected = studentMoreSubTab == "NOTICES", onClick = { studentMoreSubTab = "NOTICES" }, label = { Text("Notices") })
                                            FilterChip(selected = studentMoreSubTab == "FORMS", onClick = { studentMoreSubTab = "FORMS" }, label = { Text("Forms") })
                                            FilterChip(selected = studentMoreSubTab == "FEES", onClick = { studentMoreSubTab = "FEES" }, label = { Text("Fees") })
                                            FilterChip(selected = studentMoreSubTab == "ACADEMY", onClick = { studentMoreSubTab = "ACADEMY" }, label = { Text("Profile") })
                                        }
                                        Box(modifier = Modifier.weight(1f)) {
                                            when (studentMoreSubTab) {
                                                "NOTICES" -> NoticeBoardScreen(
                                                    profile = profile,
                                                    notices = notices,
                                                    onPublishNotice = { _, _, _, _, _ -> },
                                                    onFeedback = emitFeedback
                                                )
                                                "FORMS" -> GoogleFormsHubScreen(
                                                    profile = profile,
                                                    formConfigs = formConfigs,
                                                    formSubmissions = formSubmissions,
                                                    onSaveFormConfig = { _, _, _ -> },
                                                    onSubmitForm = { ft, app, ph, cls, det, extra ->
                                                        academyViewModel.submitForm(ft, profile.name, app, ph, cls, det, extra)
                                                    },
                                                    onUpdateSubmissionStatus = { _, _ -> },
                                                    onFeedback = emitFeedback
                                                )
                                                "FEES" -> FeesScreen(
                                                    profile = profile,
                                                    fees = fees,
                                                    students = students,
                                                    onAddFee = { _, _, _, _, _, _, _, _ -> },
                                                    onUpdateFeeStatus = { _, _, _ -> },
                                                    onOpenFeeSubmissionForm = { studentMoreSubTab = "FORMS" }
                                                )
                                                else -> StudentProfileScreen(
                                                    profile = profile,
                                                    classes = classes,
                                                    subjectTeachers = subjectTeachers,
                                                    onUpdateProfile = { name, phone, cls, roll, shift, fName, mName, fPhone, mPhone, permAddr, corrAddr, tName, tPhone ->
                                                        academyViewModel.updateOwnProfileDetails(
                                                            name = name,
                                                            phone = phone,
                                                            classId = cls,
                                                            rollNumber = roll,
                                                            shiftTiming = shift,
                                                            fatherName = fName,
                                                            motherName = mName,
                                                            fatherPhone = fPhone,
                                                            motherPhone = mPhone,
                                                            permanentAddress = permAddr,
                                                            correspondenceAddress = corrAddr,
                                                            tuitionTeacherName = tName,
                                                            tuitionTeacherPhone = tPhone
                                                        )
                                                    },
                                                    onFeedback = emitFeedback
                                                )
                                            }
                                        }
                                    }
                                }

                                // ==================== PARENT DESTINATIONS ====================
                                composable(LakshyaRoutes.PARENT_HOME) {
                                    ParentDashboardScreen(
                                        profile = profile,
                                        attendance = attendance,
                                        homework = homework,
                                        results = results,
                                        fees = fees,
                                        notices = notices,
                                        onNavigateProgress = { navigateTab(LakshyaRoutes.PARENT_PROGRESS) },
                                        onNavigateFees = { navigateTab(LakshyaRoutes.PARENT_FEES) },
                                        onNavigateNoticesForms = { navigateTab(LakshyaRoutes.PARENT_NOTICES_FORMS) },
                                        onFeedback = emitFeedback
                                    )
                                }

                                composable(LakshyaRoutes.PARENT_PROGRESS) {
                                    Column(modifier = Modifier.fillMaxSize()) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 16.dp, vertical = 8.dp),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            FilterChip(selected = parentProgressSubTab == "PROGRESS", onClick = { parentProgressSubTab = "PROGRESS" }, label = { Text("Attendance & Exams") })
                                            FilterChip(selected = parentProgressSubTab == "HOMEWORK", onClick = { parentProgressSubTab = "HOMEWORK" }, label = { Text("Child Homework") })
                                        }
                                        Box(modifier = Modifier.weight(1f)) {
                                            if (parentProgressSubTab == "PROGRESS") {
                                                ScheduleAndProgressScreen(
                                                    profile = profile,
                                                    classes = classes,
                                                    exams = exams,
                                                    results = results,
                                                    attendance = attendance,
                                                    students = students,
                                                    onAddExam = { _, _, _, _, _, _, _ -> },
                                                    onPublishResult = { _, _, _, _, _, _, _, _ -> },
                                                    onFeedback = emitFeedback
                                                )
                                            } else {
                                                LearningHubScreen(
                                                    profile = profile,
                                                    homework = homework,
                                                    submissions = submissions,
                                                    materials = materials,
                                                    onlineTests = onlineTests,
                                                    attempts = attempts,
                                                    onAddHomework = { _, _, _, _, _ -> },
                                                    onSubmitAssignment = { _, _, _ -> },
                                                    onAddMaterial = { _, _, _, _, _ -> },
                                                    onCreateOnlineTest = { _, _, _, _, _ -> },
                                                    onSubmitTestAttempt = { _, _, _, _ -> },
                                                    onFeedback = emitFeedback
                                                )
                                            }
                                        }
                                    }
                                }

                                composable(LakshyaRoutes.PARENT_FEES) {
                                    FeesScreen(
                                        profile = profile,
                                        fees = fees,
                                        students = students,
                                        onAddFee = { _, _, _, _, _, _, _, _ -> },
                                        onUpdateFeeStatus = { _, _, _ -> },
                                        onOpenFeeSubmissionForm = {
                                            parentMoreSubTab = "FORMS"
                                            navigateTab(LakshyaRoutes.PARENT_NOTICES_FORMS)
                                        }
                                    )
                                }

                                composable(LakshyaRoutes.PARENT_NOTICES_FORMS) {
                                    Column(modifier = Modifier.fillMaxSize()) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 16.dp, vertical = 8.dp),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            FilterChip(selected = parentMoreSubTab == "NOTICES", onClick = { parentMoreSubTab = "NOTICES" }, label = { Text(strings.notices) })
                                            FilterChip(selected = parentMoreSubTab == "FORMS", onClick = { parentMoreSubTab = "FORMS" }, label = { Text(strings.googleFormsHub) })
                                            FilterChip(selected = parentMoreSubTab == "AI", onClick = { parentMoreSubTab = "AI" }, label = { Text("AI Help") })
                                        }
                                        Box(modifier = Modifier.weight(1f)) {
                                            when (parentMoreSubTab) {
                                                "NOTICES" -> NoticeBoardScreen(
                                                    profile = profile,
                                                    notices = notices,
                                                    onPublishNotice = { _, _, _, _, _ -> },
                                                    onFeedback = emitFeedback
                                                )
                                                "FORMS" -> GoogleFormsHubScreen(
                                                    profile = profile,
                                                    formConfigs = formConfigs,
                                                    formSubmissions = formSubmissions,
                                                    onSaveFormConfig = { _, _, _ -> },
                                                    onSubmitForm = { ft, app, ph, cls, det, extra ->
                                                        academyViewModel.submitForm(ft, profile.name, app, ph, cls, det, extra)
                                                    },
                                                    onUpdateSubmissionStatus = { _, _ -> },
                                                    onFeedback = emitFeedback
                                                )
                                                else -> AiStudioScreen(
                                                    profile = profile,
                                                    aiViewModel = aiViewModel,
                                                    onSaveTranscriptAsNote = { _, _, _ -> },
                                                    onFeedback = emitFeedback,
                                                    initialTab = aiInitialTab
                                                )
                                            }
                                        }
                                    }
                                }

                                // ==================== SHARED ACADEMY & NEW TUITION ROUTES ====================
                                composable(LakshyaRoutes.ACADEMY_PROFILE) {
                                    AcademyProfileAndContactScreen(
                                        profile = profile,
                                        onToggleLanguage = onToggleLanguage,
                                        onSignOut = onSignOut,
                                        onFeedback = emitFeedback
                                    )
                                }

                                composable(LakshyaRoutes.STUDENT_PROFILE) {
                                    StudentProfileScreen(
                                        profile = profile,
                                        classes = classes,
                                        subjectTeachers = subjectTeachers,
                                        onUpdateProfile = { name, phone, cls, roll, shift, fName, mName, fPhone, mPhone, permAddr, corrAddr, tName, tPhone ->
                                            academyViewModel.updateOwnProfileDetails(
                                                name = name,
                                                phone = phone,
                                                classId = cls,
                                                rollNumber = roll,
                                                shiftTiming = shift,
                                                fatherName = fName,
                                                motherName = mName,
                                                fatherPhone = fPhone,
                                                motherPhone = mPhone,
                                                permanentAddress = permAddr,
                                                correspondenceAddress = corrAddr,
                                                tuitionTeacherName = tName,
                                                tuitionTeacherPhone = tPhone
                                            )
                                        },
                                        onFeedback = emitFeedback
                                    )
                                }

                                composable(LakshyaRoutes.ACADEMICS_HUB) {
                                    StudentAcademicsHubScreen(
                                        profile = profile,
                                        attendance = attendance,
                                        results = results,
                                        testCategories = testCategories,
                                        syllabusItems = syllabusItems,
                                        achievements = achievements,
                                        students = students,
                                        onAddTestCategory = { name, desc, cls ->
                                            academyViewModel.addTestCategory(name, desc, cls)
                                        },
                                        onDeleteTestCategory = { id ->
                                            academyViewModel.deleteTestCategory(id)
                                        },
                                        onPublishCategorizedResult = { sId, sName, cls, exTitle, subj, marks, maxM, rem, catId, catName, period ->
                                            academyViewModel.publishResult(
                                                studentId = sId,
                                                studentName = sName,
                                                classId = cls,
                                                examTitle = exTitle,
                                                subject = subj,
                                                marksObtained = marks,
                                                maxMarks = maxM,
                                                remarks = rem,
                                                testCategoryId = catId,
                                                testCategoryName = catName,
                                                examPeriod = period
                                            )
                                        },
                                        onAddSyllabus = { cls, subj, unit, topics, term, status ->
                                            academyViewModel.addSyllabusItem(cls, subj, unit, topics, term, status)
                                        },
                                        onUpdateSyllabusStatus = { id, status ->
                                            academyViewModel.updateSyllabusStatus(id, status)
                                        },
                                        onDeleteSyllabus = { id ->
                                            academyViewModel.deleteSyllabusItem(id)
                                        },
                                        onAddAchievement = { sId, sName, cls, title, cat, desc, date ->
                                            academyViewModel.addAchievement(sId, sName, cls, title, cat, desc, date)
                                        },
                                        onDeleteAchievement = { id ->
                                            academyViewModel.deleteAchievement(id)
                                        }
                                    )
                                }

                                composable(LakshyaRoutes.TUITION_DIARY) {
                                    TuitionDiaryScreen(
                                        profile = profile,
                                        homework = homework,
                                        submissions = submissions,
                                        diaryActivities = diaryActivities,
                                        attendance = attendance,
                                        students = students,
                                        onAddHomework = { c, s, t, d, due ->
                                            academyViewModel.addHomework(c, s, t, d, due, profile.name)
                                        },
                                        onSubmitAssignment = { hwId, ans, url ->
                                            academyViewModel.submitAssignment(hwId, profile.name, profile.classId, ans, url)
                                        },
                                        onAddDiaryActivity = { cls, title, desc, dt, cat, targetUid ->
                                            academyViewModel.addDiaryActivity(cls, title, desc, dt, cat, targetUid, profile.name)
                                        },
                                        onDeleteDiaryActivity = { id ->
                                            academyViewModel.deleteDiaryActivity(id)
                                        }
                                    )
                                }

                                composable(LakshyaRoutes.GALLERY) {
                                    GalleryHubScreen(
                                        profile = profile,
                                        albums = galleryAlbums,
                                        items = galleryItems,
                                        onCreateAlbum = { title, desc, type ->
                                            academyViewModel.createGalleryAlbum(title, desc, type)
                                        },
                                        onDeleteAlbum = { id ->
                                            academyViewModel.deleteGalleryAlbum(id)
                                        },
                                        onUploadPhoto = { albumId, title, caption, b64 ->
                                            academyViewModel.addGalleryPhoto(albumId, title, caption, b64)
                                        },
                                        onAddVideoLink = { albumId, mediaType, title, caption, url ->
                                            academyViewModel.addGalleryVideo(albumId, mediaType, title, caption, url)
                                        },
                                        onDeleteItem = { id ->
                                            academyViewModel.deleteGalleryItem(id)
                                        },
                                        onFeedback = emitFeedback
                                    )
                                }

                                composable(LakshyaRoutes.COMMUNICATION) {
                                    TuitionCommunicationScreen(
                                        profile = profile,
                                        complaints = complaints,
                                        initialBugCategory = false,
                                        onSubmitComplaint = { cat, subj, desc ->
                                            academyViewModel.submitComplaint(profile.name, profile.classId, cat, subj, desc)
                                        },
                                        onReplyAndUpdateStatus = { id, status, reply ->
                                            academyViewModel.replyAndUpdateComplaint(id, status, reply, profile.name)
                                        },
                                        onCloseOwnComplaint = { id ->
                                            academyViewModel.closeOwnComplaint(id)
                                        }
                                    )
                                }

                                composable(LakshyaRoutes.COMMUNICATION_BUG) {
                                    TuitionCommunicationScreen(
                                        profile = profile,
                                        complaints = complaints,
                                        initialBugCategory = true,
                                        onSubmitComplaint = { cat, subj, desc ->
                                            academyViewModel.submitComplaint(profile.name, profile.classId, cat, subj, desc)
                                        },
                                        onReplyAndUpdateStatus = { id, status, reply ->
                                            academyViewModel.replyAndUpdateComplaint(id, status, reply, profile.name)
                                        },
                                        onCloseOwnComplaint = { id ->
                                            academyViewModel.closeOwnComplaint(id)
                                        }
                                    )
                                }

                                composable(LakshyaRoutes.EMERGENCY_TEACHERS) {
                                    EmergencyAndTeachersScreen(
                                        profile = profile,
                                        subjectTeachers = subjectTeachers,
                                        onAddSubjectTeacher = { name, subj, cls, phone, email, primary, shift ->
                                            academyViewModel.addSubjectTeacher(name, subj, cls, phone, email, primary, shift)
                                        },
                                        onDeleteSubjectTeacher = { id ->
                                            academyViewModel.deleteSubjectTeacher(id)
                                        },
                                        onFeedback = emitFeedback
                                    )
                                }

                                composable(LakshyaRoutes.TUITION_VIDEOS) {
                                    TuitionVideosScreen(
                                        profile = profile,
                                        albums = galleryAlbums,
                                        items = galleryItems,
                                        onAddTuitionVideo = { albumId, title, caption, url ->
                                            academyViewModel.addGalleryVideo(albumId, "TUITION_VIDEO", title, caption, url)
                                        },
                                        onCreateTuitionAlbum = { title, desc ->
                                            academyViewModel.createGalleryAlbum(title, desc, "TUITION_VIDEO")
                                        },
                                        onFeedback = emitFeedback
                                    )
                                }

                                composable(LakshyaRoutes.SETTINGS) {
                                    LakshyaSettingsScreen(
                                        profile = profile,
                                        settings = appSettings,
                                        appPrefs = appPrefs,
                                        onSelectLanguage = onSelectLanguage,
                                        onUpdateParentsInfo = { fName, mName, fPhone, mPhone, fPhoto, mPhoto ->
                                            academyViewModel.updateOwnProfileDetails(
                                                fatherName = fName,
                                                motherName = mName,
                                                fatherPhone = fPhone,
                                                motherPhone = mPhone,
                                                fatherPhotoBase64 = fPhoto,
                                                motherPhotoBase64 = mPhoto
                                            )
                                        },
                                        onOpenTuitionVideos = { navigateSubRoute(LakshyaRoutes.TUITION_VIDEOS) },
                                        onReportAppBug = { navigateSubRoute(LakshyaRoutes.COMMUNICATION_BUG) },
                                        onSignOut = onSignOut,
                                        onFeedback = emitFeedback
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showNotificationCenter) {
        NotificationCenterDialog(
            profile = profile,
            notifications = notifications,
            onMarkRead = { academyViewModel.markNotificationRead(it) },
            onMarkAllRead = { academyViewModel.markAllNotificationsRead(notifications) },
            onSendBroadcast = { title, body, category, priority, targetRole, targetClassId ->
                academyViewModel.sendPushBroadcast(
                    title = title,
                    body = body,
                    category = category,
                    priority = priority,
                    targetRole = targetRole,
                    targetClassId = targetClassId,
                    senderName = profile.name,
                    senderRole = profile.role
                )
            },
            onFeedback = emitFeedback,
            onDismiss = { showNotificationCenter = false }
        )
    }
}
