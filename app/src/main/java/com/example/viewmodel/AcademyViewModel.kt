package com.example.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.AcademicsRepository
import com.example.data.AppPreferencesStore
import com.example.data.CampusExtensionsRepository
import com.example.data.UserAndOpsRepository
import com.example.data.createNamedFirestore
import com.example.firebase.unwrapFirestoreThrowable
import com.example.model.AcademyClass
import com.example.model.AcademyFormType
import com.example.model.AchievementItem
import com.example.model.AppLanguage
import com.example.model.AssignmentSubmission
import com.example.model.AttendanceRecord
import com.example.model.ComplaintItem
import com.example.model.DiaryActivity
import com.example.model.ExamResult
import com.example.model.ExamScheduleItem
import com.example.model.FeeRecord
import com.example.model.FormConfig
import com.example.model.FormSubmission
import com.example.model.GalleryAlbum
import com.example.model.GalleryItem
import com.example.model.HomeworkItem
import com.example.model.NoticeItem
import com.example.model.OnlineTest
import com.example.model.PushNotificationItem
import com.example.model.StudyMaterial
import com.example.model.SubjectTeacher
import com.example.model.SyllabusItem
import com.example.model.TestAttempt
import com.example.model.TestCategory
import com.example.model.TestQuestion
import com.example.model.UiState
import com.example.model.UserProfile
import com.example.model.UserRole
import com.example.notifications.LakshyaNotificationHelper
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.retryWhen
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

@OptIn(ExperimentalCoroutinesApi::class)
class AcademyViewModel(
    private val appContext: Context,
    val currentUserId: String,
    private val userRepo: UserAndOpsRepository,
    private val academicsRepo: AcademicsRepository,
    private val extensionsRepo: CampusExtensionsRepository,
    private val prefsStore: AppPreferencesStore
) : ViewModel() {

    private var notificationsEnabledFlag: Boolean = true

    init {
        viewModelScope.launch {
            prefsStore.settingsFlow.collect { settings ->
                notificationsEnabledFlag = settings.notificationsEnabled
            }
        }
    }

    private val _events = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val events: SharedFlow<String> = _events.asSharedFlow()

    private val refreshTrigger = MutableStateFlow(0)
    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    private val seenNotificationIds = mutableSetOf<String>()
    private var initialNotifBatchLoaded = false

    val isBootstrapAdmin: Boolean
        get() = userRepo.isCurrentUserBootstrapAdmin()

    fun refreshData() {
        viewModelScope.launch {
            _isRefreshing.value = true
            try {
                Firebase.auth.currentUser?.getIdToken(true)?.await()
            } catch (_: Exception) {
                // Keep refreshing Firestore listeners even if token refresh is offline
            }
            refreshTrigger.value += 1
            delay(650L)
            _isRefreshing.value = false
            _events.tryEmit("Data refreshed & synced!")
        }
    }

    val profileState: StateFlow<UiState<UserProfile?>> = refreshTrigger
        .flatMapLatest {
            userRepo.observeOwnProfile(currentUserId)
                .onEach { profile ->
                    if (profile != null) {
                        LakshyaNotificationHelper.subscribeRoleTopics(profile.role, profile.classId)
                        LakshyaNotificationHelper.fetchFcmToken { token ->
                            if (token != profile.fcmToken) {
                                viewModelScope.launch { userRepo.updateOwnPreferences(fcmToken = token) }
                            }
                        }
                    }
                }
                .map<UserProfile?, UiState<UserProfile?>> { UiState.Success(it) }
                .catch { error ->
                    val root = unwrapFirestoreThrowable(error) ?: throw error
                    emit(UiState.Error(root.message ?: "Failed to load profile"))
                }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    private fun <T> Flow<List<T>>.asUiState(label: String): StateFlow<UiState<List<T>>> =
        this.retryWhen { cause, attempt ->
            val root = unwrapFirestoreThrowable(cause)
            if (root != null && attempt < 2) {
                delay(900L * (attempt + 1))
                true
            } else {
                false
            }
        }
            .map<List<T>, UiState<List<T>>> { UiState.Success(it) }
            .catch { error ->
                val root = unwrapFirestoreThrowable(error) ?: throw error
                emit(UiState.Error("[$label] ${root.message ?: "Failed to load $label"}"))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    private inline fun <T> profileScopedFlow(
        crossinline block: (UserProfile) -> Flow<List<T>>
    ): Flow<List<T>> = combine(profileState, refreshTrigger) { state, _ -> state }
        .flatMapLatest { state ->
            val profile = (state as? UiState.Success)?.data
            if (profile == null) flowOf(emptyList()) else block(profile)
        }

    val directoryState: StateFlow<UiState<List<UserProfile>>> = profileScopedFlow { p ->
        val isStaff = p.resolvedRole() == UserRole.ADMIN || p.resolvedRole() == UserRole.TEACHER
        userRepo.observeDirectory(currentUserId, isStaff)
    }.asUiState("directory")

    val classesState: StateFlow<UiState<List<AcademyClass>>> = profileScopedFlow {
        academicsRepo.observeClasses(currentUserId)
    }.asUiState("classes")

    val attendanceState: StateFlow<UiState<List<AttendanceRecord>>> = profileScopedFlow { p ->
        val targetId = if (p.resolvedRole() == UserRole.PARENT) p.linkedStudentId.ifBlank { currentUserId } else currentUserId
        academicsRepo.observeAttendance(currentUserId, p.resolvedRole(), targetId)
    }.asUiState("attendance")

    val homeworkState: StateFlow<UiState<List<HomeworkItem>>> = profileScopedFlow {
        academicsRepo.observeHomework(currentUserId)
    }.asUiState("homework")

    val submissionsState: StateFlow<UiState<List<AssignmentSubmission>>> = profileScopedFlow { p ->
        val targetId = if (p.resolvedRole() == UserRole.PARENT) p.linkedStudentId.ifBlank { currentUserId } else currentUserId
        academicsRepo.observeSubmissions(currentUserId, p.resolvedRole(), targetId)
    }.asUiState("submissions")

    val studyMaterialsState: StateFlow<UiState<List<StudyMaterial>>> = profileScopedFlow {
        academicsRepo.observeStudyMaterials(currentUserId)
    }.asUiState("study materials")

    val noticesState: StateFlow<UiState<List<NoticeItem>>> = profileScopedFlow { p ->
        userRepo.observeNotices(currentUserId, p.resolvedRole())
    }.asUiState("notices")

    val notificationsState: StateFlow<UiState<List<PushNotificationItem>>> = profileScopedFlow { p ->
        userRepo.observeNotifications(currentUserId, p.resolvedRole()).onEach { list ->
            if (!initialNotifBatchLoaded) {
                seenNotificationIds.addAll(list.map { it.id })
                initialNotifBatchLoaded = true
            } else {
                list.filter { it.id !in seenNotificationIds && it.senderUid != currentUserId }
                    .forEach { fresh ->
                        seenNotificationIds.add(fresh.id)
                        if (notificationsEnabledFlag) {
                            LakshyaNotificationHelper.showSystemNotification(
                                context = appContext,
                                title = fresh.title,
                                body = fresh.body,
                                urgent = fresh.priority == "URGENT"
                            )
                        }
                    }
            }
        }
    }.asUiState("notifications")

    val examsState: StateFlow<UiState<List<ExamScheduleItem>>> = profileScopedFlow {
        academicsRepo.observeExams(currentUserId)
    }.asUiState("exams")

    val resultsState: StateFlow<UiState<List<ExamResult>>> = profileScopedFlow { p ->
        val targetId = if (p.resolvedRole() == UserRole.PARENT) p.linkedStudentId.ifBlank { currentUserId } else currentUserId
        academicsRepo.observeResults(currentUserId, p.resolvedRole(), targetId)
    }.asUiState("results")

    val onlineTestsState: StateFlow<UiState<List<OnlineTest>>> = profileScopedFlow {
        academicsRepo.observeOnlineTests(currentUserId)
    }.asUiState("online tests")

    val testAttemptsState: StateFlow<UiState<List<TestAttempt>>> = profileScopedFlow { p ->
        val targetId = if (p.resolvedRole() == UserRole.PARENT) p.linkedStudentId.ifBlank { currentUserId } else currentUserId
        academicsRepo.observeTestAttempts(currentUserId, p.resolvedRole(), targetId)
    }.asUiState("test attempts")

    val feesState: StateFlow<UiState<List<FeeRecord>>> = profileScopedFlow { p ->
        val targetId = if (p.resolvedRole() == UserRole.PARENT) p.linkedStudentId.ifBlank { currentUserId } else currentUserId
        userRepo.observeFees(currentUserId, p.resolvedRole(), targetId)
    }.asUiState("fees")

    val formConfigsState: StateFlow<UiState<List<FormConfig>>> = profileScopedFlow {
        userRepo.observeFormConfigs(currentUserId)
    }.asUiState("form configs")

    val formSubmissionsState: StateFlow<UiState<List<FormSubmission>>> = profileScopedFlow { p ->
        userRepo.observeFormSubmissions(currentUserId, p.resolvedRole() == UserRole.ADMIN)
    }.asUiState("form submissions")

    val testCategoriesState: StateFlow<UiState<List<TestCategory>>> = profileScopedFlow {
        extensionsRepo.observeTestCategories(currentUserId)
    }.asUiState("test categories")

    val achievementsState: StateFlow<UiState<List<AchievementItem>>> = profileScopedFlow { p ->
        val targetId = if (p.resolvedRole() == UserRole.PARENT) p.linkedStudentId.ifBlank { currentUserId } else currentUserId
        extensionsRepo.observeAchievements(currentUserId, p.resolvedRole(), targetId)
    }.asUiState("achievements")

    val syllabusState: StateFlow<UiState<List<SyllabusItem>>> = profileScopedFlow {
        extensionsRepo.observeSyllabusItems(currentUserId)
    }.asUiState("syllabus")

    val complaintsState: StateFlow<UiState<List<ComplaintItem>>> = profileScopedFlow { p ->
        val targetId = if (p.resolvedRole() == UserRole.PARENT) p.linkedStudentId.ifBlank { currentUserId } else currentUserId
        extensionsRepo.observeComplaints(currentUserId, p.resolvedRole(), targetId)
    }.asUiState("complaints")

    val galleryAlbumsState: StateFlow<UiState<List<GalleryAlbum>>> = profileScopedFlow {
        extensionsRepo.observeGalleryAlbums(currentUserId)
    }.asUiState("gallery albums")

    val galleryItemsState: StateFlow<UiState<List<GalleryItem>>> = profileScopedFlow {
        extensionsRepo.observeGalleryItems(currentUserId)
    }.asUiState("gallery items")

    val diaryActivitiesState: StateFlow<UiState<List<DiaryActivity>>> = profileScopedFlow {
        extensionsRepo.observeDiaryActivities(currentUserId)
    }.asUiState("tuition diary activities")

    val subjectTeachersState: StateFlow<UiState<List<SubjectTeacher>>> = profileScopedFlow {
        extensionsRepo.observeSubjectTeachers(currentUserId)
    }.asUiState("subject teachers")

    private fun runMutation(successMessage: String, block: suspend () -> Result<Unit>) {
        viewModelScope.launch {
            val res = block()
            res.fold(
                onSuccess = { _events.tryEmit(successMessage) },
                onFailure = { err -> _events.tryEmit(err.localizedMessage ?: "Operation failed") }
            )
        }
    }

    fun completeOnboarding(
        name: String,
        phone: String,
        role: UserRole,
        classId: String,
        rollNumber: String,
        linkedStudentId: String,
        language: AppLanguage
    ) = viewModelScope.launch {
        val res = userRepo.createOwnProfile(name, phone, role, classId, rollNumber, linkedStudentId, language)
        res.fold(
            onSuccess = {
                refreshTrigger.value += 1
                _events.tryEmit("Profile saved!")
            },
            onFailure = { err ->
                _events.tryEmit(err.localizedMessage ?: "Failed to save profile")
            }
        )
    }

    fun syncPreferredLanguage(language: AppLanguage) {
        val hasProfile = (profileState.value as? UiState.Success)?.data != null
        if (!hasProfile) return
        viewModelScope.launch { userRepo.updateOwnPreferences(language = language) }
    }

    fun updateOwnProfileDetails(
        name: String? = null,
        phone: String? = null,
        classId: String? = null,
        rollNumber: String? = null,
        shiftTiming: String? = null,
        fatherName: String? = null,
        motherName: String? = null,
        fatherPhone: String? = null,
        motherPhone: String? = null,
        fatherPhotoBase64: String? = null,
        motherPhotoBase64: String? = null,
        permanentAddress: String? = null,
        correspondenceAddress: String? = null,
        tuitionTeacherName: String? = null,
        tuitionTeacherPhone: String? = null
    ) = runMutation("Profile updated!") {
        userRepo.updateOwnProfileDetails(
            name = name,
            phone = phone,
            classId = classId,
            rollNumber = rollNumber,
            shiftTiming = shiftTiming,
            fatherName = fatherName,
            motherName = motherName,
            fatherPhone = fatherPhone,
            motherPhone = motherPhone,
            fatherPhotoBase64 = fatherPhotoBase64,
            motherPhotoBase64 = motherPhotoBase64,
            permanentAddress = permanentAddress,
            correspondenceAddress = correspondenceAddress,
            tuitionTeacherName = tuitionTeacherName,
            tuitionTeacherPhone = tuitionTeacherPhone
        )
    }

    fun adminAddMember(
        name: String,
        email: String,
        phone: String,
        role: UserRole,
        classId: String,
        rollNumber: String,
        linkedStudentId: String
    ) = runMutation("Member added!") {
        userRepo.adminAddMember(name, email, phone, role, classId, rollNumber, linkedStudentId)
    }

    fun adminUpdateUserRole(
        targetUid: String,
        newRole: UserRole,
        approved: Boolean,
        classId: String? = null,
        linkedStudentId: String? = null
    ) = runMutation("Role updated!") {
        userRepo.adminUpdateUserRole(targetUid, newRole, approved, classId, linkedStudentId)
    }

    fun adminDeleteMember(targetUid: String) =
        runMutation("Student / Member deleted!") {
            userRepo.adminDeleteMember(targetUid)
        }

    fun addClass(name: String, teacherName: String, scheduleSummary: String, timetableSummary: String) =
        runMutation("Class created!") {
            academicsRepo.addClass(name, "", teacherName, scheduleSummary, timetableSummary)
        }

    fun markAttendance(studentId: String, studentName: String, classId: String, date: String, status: String) =
        runMutation("Attendance saved!") {
            academicsRepo.markAttendance(studentId, studentName, classId, date, status)
        }

    fun addHomework(classId: String, subject: String, title: String, description: String, dueDate: String, teacherName: String) =
        runMutation("Homework published!") {
            academicsRepo.addHomework(classId, subject, title, description, dueDate, teacherName)
        }

    fun submitAssignment(homeworkId: String, studentName: String, classId: String, answerText: String, attachmentUrl: String) =
        runMutation("Assignment submitted!") {
            academicsRepo.submitAssignment(homeworkId, studentName, classId, answerText, attachmentUrl)
        }

    fun addStudyMaterial(classId: String, subject: String, title: String, contentText: String, pdfUrl: String, uploaderName: String) =
        runMutation("Study material uploaded!") {
            academicsRepo.addStudyMaterial(classId, subject, title, contentText, pdfUrl, uploaderName)
        }

    fun publishNotice(title: String, body: String, targetRole: String, classId: String, priority: String, authorName: String) =
        runMutation("Notice published!") {
            userRepo.publishNotice(title, body, targetRole, classId, priority, authorName)
        }

    fun sendPushBroadcast(
        title: String,
        body: String,
        category: String,
        priority: String,
        targetRole: String,
        targetClassId: String,
        senderName: String,
        senderRole: String
    ) = runMutation("Push notification broadcast sent!") {
        userRepo.sendPushBroadcast(title, body, category, priority, targetRole, targetClassId, senderName, senderRole)
    }

    fun markNotificationRead(item: PushNotificationItem) {
        viewModelScope.launch { userRepo.markNotificationRead(item.id, item.readByUids) }
    }

    fun markAllNotificationsRead(items: List<PushNotificationItem>) {
        viewModelScope.launch {
            items.filter { currentUserId !in it.readByUids }.forEach { item ->
                userRepo.markNotificationRead(item.id, item.readByUids)
            }
        }
    }

    fun addExam(title: String, classId: String, subject: String, examDate: String, timeSlot: String, maxMarks: Long, syllabus: String) =
        runMutation("Exam scheduled!") {
            academicsRepo.addExam(title, classId, subject, examDate, timeSlot, maxMarks, syllabus)
        }

    fun publishResult(
        studentId: String,
        studentName: String,
        classId: String,
        examTitle: String,
        subject: String,
        marksObtained: Long,
        maxMarks: Long,
        remarks: String,
        testCategoryId: String = "",
        testCategoryName: String = "",
        examPeriod: String = "",
        rankPosition: Long = 0L
    ) = runMutation("Marks published!") {
        val existing = (resultsState.value as? UiState.Success)?.data.orEmpty()
        val computedRank = if (rankPosition > 0L) {
            rankPosition
        } else {
            val samePeers = existing.filter {
                it.classId.equals(classId, ignoreCase = true) &&
                    it.examTitle.equals(examTitle, ignoreCase = true) &&
                    it.subject.equals(subject, ignoreCase = true) &&
                    it.studentId != studentId
            }
            val pct = if (maxMarks > 0L) marksObtained.toDouble() / maxMarks.toDouble() else 0.0
            (samePeers.count {
                val p = if (it.maxMarks > 0L) it.marksObtained.toDouble() / it.maxMarks.toDouble() else 0.0
                p > pct
            } + 1).toLong()
        }
        academicsRepo.publishResult(
            studentId = studentId,
            studentName = studentName,
            classId = classId,
            examTitle = examTitle,
            subject = subject,
            marksObtained = marksObtained,
            maxMarks = maxMarks,
            remarks = remarks,
            testCategoryId = testCategoryId,
            testCategoryName = testCategoryName,
            examPeriod = examPeriod,
            rankPosition = computedRank
        )
    }

    fun createOnlineTest(title: String, classId: String, subject: String, durationMinutes: Long, questions: List<TestQuestion>) =
        runMutation("Online test published!") {
            academicsRepo.createOnlineTest(title, classId, subject, durationMinutes, questions)
        }

    fun submitTestAttempt(testId: String, testTitle: String, studentName: String, score: Long, totalQuestions: Long) =
        runMutation("Test score saved!") {
            academicsRepo.submitTestAttempt(testId, testTitle, studentName, score, totalQuestions)
        }

    fun addFeeRecord(
        studentId: String,
        studentName: String,
        classId: String,
        monthLabel: String,
        amountInr: Long,
        dueDate: String,
        status: String,
        paymentNote: String
    ) = runMutation("Fee invoice saved!") {
        userRepo.addFeeRecord(studentId, studentName, classId, monthLabel, amountInr, dueDate, status, paymentNote)
    }

    fun updateFeeStatus(feeId: String, newStatus: String, note: String) =
        runMutation("Fee status updated!") {
            userRepo.updateFeeStatus(feeId, newStatus, note)
        }

    fun saveFormConfig(formType: AcademyFormType, title: String, url: String) =
        runMutation("Google Form link saved!") {
            userRepo.saveFormConfig(formType, title, url)
        }

    fun submitForm(
        formType: AcademyFormType,
        submittedByName: String,
        applicantName: String,
        phone: String,
        className: String,
        details: String,
        amountOrScore: String
    ) = runMutation("Form submitted!") {
        userRepo.submitForm(formType, submittedByName, applicantName, phone, className, details, amountOrScore)
    }

    fun updateFormStatus(submissionId: String, status: String) =
        runMutation("Submission updated!") {
            userRepo.updateFormSubmissionStatus(submissionId, status)
        }

    // --- NEW EXTENSION MUTATIONS ---
    fun addTestCategory(name: String, description: String, classId: String) =
        runMutation("Test category created!") {
            extensionsRepo.addTestCategory(name, description, classId)
        }

    fun deleteTestCategory(categoryId: String) =
        runMutation("Test category deleted!") {
            extensionsRepo.deleteTestCategory(categoryId)
        }

    fun addAchievement(
        studentId: String,
        studentName: String,
        classId: String,
        title: String,
        category: String,
        description: String,
        awardedDate: String
    ) = runMutation("Achievement awarded!") {
        extensionsRepo.addAchievement(studentId, studentName, classId, title, category, description, awardedDate)
    }

    fun deleteAchievement(achievementId: String) =
        runMutation("Achievement removed!") {
            extensionsRepo.deleteAchievement(achievementId)
        }

    fun addSyllabusItem(
        classId: String,
        subject: String,
        unitTitle: String,
        topics: String,
        termLabel: String,
        status: String
    ) = runMutation("Syllabus added!") {
        extensionsRepo.addSyllabusItem(classId, subject, unitTitle, topics, termLabel, status)
    }

    fun updateSyllabusStatus(syllabusId: String, newStatus: String) =
        runMutation("Syllabus status updated!") {
            extensionsRepo.updateSyllabusStatus(syllabusId, newStatus)
        }

    fun deleteSyllabusItem(syllabusId: String) =
        runMutation("Syllabus item deleted!") {
            extensionsRepo.deleteSyllabusItem(syllabusId)
        }

    fun submitComplaint(
        studentName: String,
        classId: String,
        category: String,
        subject: String,
        description: String
    ) = runMutation("Request submitted!") {
        extensionsRepo.submitComplaint(studentName, classId, category, subject, description)
    }

    fun replyAndUpdateComplaint(
        complaintId: String,
        status: String,
        adminReply: String,
        repliedByName: String
    ) = runMutation("Request status updated!") {
        extensionsRepo.replyAndUpdateComplaint(complaintId, status, adminReply, repliedByName)
    }

    fun closeOwnComplaint(complaintId: String) =
        runMutation("Request closed!") {
            extensionsRepo.closeOwnComplaint(complaintId)
        }

    fun createGalleryAlbum(
        title: String,
        description: String,
        albumType: String,
        coverPhotoBase64: String? = null
    ) = runMutation("Album created!") {
        extensionsRepo.createGalleryAlbum(title, description, albumType, coverPhotoBase64)
    }

    fun deleteGalleryAlbum(albumId: String) =
        runMutation("Album deleted!") {
            extensionsRepo.deleteGalleryAlbum(albumId)
        }

    fun addGalleryPhoto(albumId: String, title: String, caption: String, imageBase64: String) =
        runMutation("Photo uploaded to album!") {
            extensionsRepo.addGalleryPhoto(albumId, title, caption, imageBase64)
        }

    fun addGalleryVideo(albumId: String, mediaType: String, title: String, caption: String, videoUrl: String) =
        runMutation("Video link added!") {
            extensionsRepo.addGalleryVideo(albumId, mediaType, title, caption, videoUrl)
        }

    fun deleteGalleryItem(itemId: String) =
        runMutation("Media item deleted!") {
            extensionsRepo.deleteGalleryItem(itemId)
        }

    fun addDiaryActivity(
        classId: String,
        title: String,
        description: String,
        activityDate: String,
        category: String,
        targetStudentId: String,
        createdByName: String
    ) = runMutation("Tuition Diary updated!") {
        extensionsRepo.addDiaryActivity(classId, title, description, activityDate, category, targetStudentId, createdByName)
    }

    fun deleteDiaryActivity(activityId: String) =
        runMutation("Diary entry deleted!") {
            extensionsRepo.deleteDiaryActivity(activityId)
        }

    fun addSubjectTeacher(
        name: String,
        subject: String,
        classId: String,
        phone: String,
        email: String,
        isPrimaryTuitionTeacher: Boolean,
        shiftTiming: String
    ) = runMutation("Teacher saved!") {
        extensionsRepo.addSubjectTeacher(name, subject, classId, phone, email, isPrimaryTuitionTeacher, shiftTiming)
    }

    fun deleteSubjectTeacher(teacherEntryId: String) =
        runMutation("Teacher removed!") {
            extensionsRepo.deleteSubjectTeacher(teacherEntryId)
        }

    companion object {
        fun provideFactory(context: Context, userId: String): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val appCtx = context.applicationContext
                val db = createNamedFirestore(appCtx)
                AcademyViewModel(
                    appContext = appCtx,
                    currentUserId = userId,
                    userRepo = UserAndOpsRepository(db),
                    academicsRepo = AcademicsRepository(db),
                    extensionsRepo = CampusExtensionsRepository(db),
                    prefsStore = AppPreferencesStore(appCtx)
                )
            }
        }
    }
}
