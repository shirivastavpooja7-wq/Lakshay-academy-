package com.example.data

import android.content.Context
import com.example.firebase.OperationType
import com.example.firebase.handleFirestoreError
import com.example.firebase.unwrapFirestoreThrowable
import com.example.model.AcademyClass
import com.example.model.AssignmentSubmission
import com.example.model.AttendanceRecord
import com.example.model.ExamResult
import com.example.model.ExamScheduleItem
import com.example.model.HomeworkItem
import com.example.model.OnlineTest
import com.example.model.StudyMaterial
import com.example.model.TestAttempt
import com.example.model.TestQuestion
import com.example.model.UserRole
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class AcademicsRepository(private val db: FirebaseFirestore) {
    constructor(context: Context) : this(createNamedFirestore(context))

    private val auth = Firebase.auth

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")

    // --- CLASSES & TIMETABLES ---
    fun observeClasses(uid: String): Flow<List<AcademyClass>> = flow {
        if (uid.isBlank()) {
            emit(emptyList())
            return@flow
        }
        val path = "classes"
        emitAll(
            db.collection(path).snapshots()
                .map { snap ->
                    snap.toObjects(AcademyClass::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.name.lowercase() }
                }
                .catch { error ->
                    val root = unwrapFirestoreThrowable(error) ?: throw error
                    if (auth.currentUser?.uid == uid) handleFirestoreError(root, OperationType.LIST, path)
                    throw root
                }
        )
    }

    suspend fun addClass(
        name: String,
        teacherId: String,
        teacherName: String,
        scheduleSummary: String,
        timetableSummary: String
    ): Result<Unit> {
        val docRef = db.collection("classes").document()
        return try {
            val uid = requireUserId()
            val cleanName = name.trim().take(120)
            require(cleanName.isNotBlank()) { "Class name is required" }
            val cleanSchedule = scheduleSummary.trim().take(300).ifBlank { "Mon–Sat • Regular Batch" }
            val payload = linkedMapOf<String, Any?>(
                "name" to cleanName,
                "teacherId" to teacherId.trim().take(128).ifBlank { null },
                "teacherName" to teacherName.trim().take(100).ifBlank { "Faculty" },
                "scheduleSummary" to cleanSchedule,
                "timetableSummary" to timetableSummary.trim().take(2000).ifBlank { null },
                "createdByUid" to uid,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    // --- ATTENDANCE ---
    fun observeAttendance(uid: String, role: UserRole, targetStudentId: String): Flow<List<AttendanceRecord>> = flow {
        if (uid.isBlank()) {
            emit(emptyList())
            return@flow
        }
        val path = "attendance"
        val isStaff = role == UserRole.ADMIN || role == UserRole.TEACHER
        val query = if (isStaff) {
            db.collection(path)
        } else {
            db.collection(path).whereEqualTo("studentId", targetStudentId.ifBlank { uid })
        }
        emitAll(
            query.snapshots()
                .map { snap ->
                    snap.toObjects(AttendanceRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.date }
                }
                .catch { error ->
                    val root = unwrapFirestoreThrowable(error) ?: throw error
                    if (auth.currentUser?.uid == uid) handleFirestoreError(root, OperationType.LIST, path)
                    throw root
                }
        )
    }

    suspend fun markAttendance(
        studentId: String,
        studentName: String,
        classId: String,
        date: String,
        status: String
    ): Result<Unit> {
        val safeDocId = "${studentId}_${date}".replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(120)
        val docRef = db.collection("attendance").document(safeDocId)
        return try {
            val uid = requireUserId()
            require(studentId.isNotBlank() && date.trim().isNotBlank()) { "Student and date required" }
            val existing = docRef.get().await()
            if (existing.exists()) {
                docRef.update(
                    mapOf(
                        "status" to status,
                        "markedByUid" to uid,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                val payload = mapOf(
                    "studentId" to studentId.trim().take(128),
                    "studentName" to studentName.trim().take(100),
                    "classId" to classId.trim().take(128).ifBlank { "General" },
                    "date" to date.trim().take(20),
                    "status" to status,
                    "markedByUid" to uid,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            Result.failure(e)
        }
    }

    // --- HOMEWORK & SUBMISSIONS ---
    fun observeHomework(uid: String): Flow<List<HomeworkItem>> = flow {
        if (uid.isBlank()) {
            emit(emptyList())
            return@flow
        }
        val path = "homework"
        emitAll(
            db.collection(path).snapshots()
                .map { snap ->
                    snap.toObjects(HomeworkItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val root = unwrapFirestoreThrowable(error) ?: throw error
                    if (auth.currentUser?.uid == uid) handleFirestoreError(root, OperationType.LIST, path)
                    throw root
                }
        )
    }

    suspend fun addHomework(
        classId: String,
        subject: String,
        title: String,
        description: String,
        dueDate: String,
        teacherName: String
    ): Result<Unit> {
        val docRef = db.collection("homework").document()
        return try {
            val uid = requireUserId()
            require(title.trim().isNotBlank() && description.trim().isNotBlank()) { "Title and description required" }
            val payload = mapOf(
                "classId" to classId.trim().take(128).ifBlank { "All Classes" },
                "subject" to subject.trim().take(80).ifBlank { "General" },
                "title" to title.trim().take(160),
                "description" to description.trim().take(3000),
                "dueDate" to dueDate.trim().take(40).ifBlank { "Upcoming" },
                "teacherId" to uid,
                "teacherName" to teacherName.trim().take(100).ifBlank { "Teacher" },
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    fun observeSubmissions(uid: String, role: UserRole, targetStudentId: String): Flow<List<AssignmentSubmission>> = flow {
        if (uid.isBlank()) {
            emit(emptyList())
            return@flow
        }
        val path = "submissions"
        val isStaff = role == UserRole.ADMIN || role == UserRole.TEACHER
        val query = if (isStaff) {
            db.collection(path)
        } else {
            db.collection(path).whereEqualTo("studentId", targetStudentId.ifBlank { uid })
        }
        emitAll(
            query.snapshots()
                .map { snap ->
                    snap.toObjects(AssignmentSubmission::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val root = unwrapFirestoreThrowable(error) ?: throw error
                    if (auth.currentUser?.uid == uid) handleFirestoreError(root, OperationType.LIST, path)
                    throw root
                }
        )
    }

    suspend fun submitAssignment(
        homeworkId: String,
        studentName: String,
        classId: String,
        answerText: String,
        attachmentUrl: String
    ): Result<Unit> {
        val docRef = db.collection("submissions").document()
        return try {
            val uid = requireUserId()
            require(answerText.trim().isNotBlank()) { "Answer text is required" }
            val payload = linkedMapOf<String, Any?>(
                "homeworkId" to homeworkId.trim().take(128),
                "studentId" to uid,
                "studentName" to studentName.trim().take(100).ifBlank { "Student" },
                "classId" to classId.trim().take(128).ifBlank { "General" },
                "answerText" to answerText.trim().take(4000),
                "attachmentUrl" to attachmentUrl.trim().take(500).ifBlank { null },
                "status" to "SUBMITTED",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    // --- STUDY MATERIALS (NOTES & PDF) ---
    fun observeStudyMaterials(uid: String): Flow<List<StudyMaterial>> = flow {
        if (uid.isBlank()) {
            emit(emptyList())
            return@flow
        }
        val path = "studyMaterials"
        emitAll(
            db.collection(path).snapshots()
                .map { snap ->
                    snap.toObjects(StudyMaterial::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val root = unwrapFirestoreThrowable(error) ?: throw error
                    if (auth.currentUser?.uid == uid) handleFirestoreError(root, OperationType.LIST, path)
                    throw root
                }
        )
    }

    suspend fun addStudyMaterial(
        classId: String,
        subject: String,
        title: String,
        contentText: String,
        pdfUrl: String,
        uploadedByName: String
    ): Result<Unit> {
        val docRef = db.collection("studyMaterials").document()
        return try {
            val uid = requireUserId()
            require(title.trim().isNotBlank() && contentText.trim().isNotBlank()) { "Title and notes required" }
            val payload = linkedMapOf<String, Any?>(
                "classId" to classId.trim().take(128).ifBlank { "All Classes" },
                "subject" to subject.trim().take(80).ifBlank { "General" },
                "title" to title.trim().take(160),
                "contentText" to contentText.trim().take(15000),
                "pdfUrl" to pdfUrl.trim().take(600).ifBlank { null },
                "uploadedByUid" to uid,
                "uploadedByName" to uploadedByName.trim().take(100).ifBlank { "Teacher" },
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    // --- EXAMS & RESULTS ---
    fun observeExams(uid: String): Flow<List<ExamScheduleItem>> = flow {
        if (uid.isBlank()) {
            emit(emptyList())
            return@flow
        }
        val path = "exams"
        emitAll(
            db.collection(path).snapshots()
                .map { snap ->
                    snap.toObjects(ExamScheduleItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.examDate }
                }
                .catch { error ->
                    val root = unwrapFirestoreThrowable(error) ?: throw error
                    if (auth.currentUser?.uid == uid) handleFirestoreError(root, OperationType.LIST, path)
                    throw root
                }
        )
    }

    suspend fun addExam(
        title: String,
        classId: String,
        subject: String,
        examDate: String,
        timeSlot: String,
        maxMarks: Long,
        syllabus: String
    ): Result<Unit> {
        val docRef = db.collection("exams").document()
        return try {
            val uid = requireUserId()
            val cleanTitle = title.trim().take(140)
            require(cleanTitle.isNotBlank()) { "Exam title is required" }
            val cleanDate = examDate.trim().take(40).ifBlank { "Upcoming" }
            val cleanTime = timeSlot.trim().take(60).ifBlank { "10:00 AM" }
            val payload = linkedMapOf<String, Any?>(
                "title" to cleanTitle,
                "classId" to classId.trim().take(128).ifBlank { "Class 10" },
                "subject" to subject.trim().take(80).ifBlank { "General" },
                "examDate" to cleanDate,
                "timeSlot" to cleanTime,
                "maxMarks" to maxMarks.coerceIn(1L, 1000L),
                "syllabus" to syllabus.trim().take(1000).ifBlank { null },
                "createdByUid" to uid,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    fun observeResults(uid: String, role: UserRole, targetStudentId: String): Flow<List<ExamResult>> = flow {
        if (uid.isBlank()) {
            emit(emptyList())
            return@flow
        }
        val path = "results"
        val isStaff = role == UserRole.ADMIN || role == UserRole.TEACHER
        val query = if (isStaff) {
            db.collection(path)
        } else {
            db.collection(path).whereEqualTo("studentId", targetStudentId.ifBlank { uid })
        }
        emitAll(
            query.snapshots()
                .map { snap ->
                    snap.toObjects(ExamResult::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val root = unwrapFirestoreThrowable(error) ?: throw error
                    if (auth.currentUser?.uid == uid) handleFirestoreError(root, OperationType.LIST, path)
                    throw root
                }
        )
    }

    suspend fun publishResult(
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
    ): Result<Unit> {
        val docRef = db.collection("results").document()
        return try {
            val uid = requireUserId()
            val safeMax = maxMarks.coerceIn(1L, 1000L)
            val safeMarks = marksObtained.coerceIn(0L, safeMax)
            val pct = (safeMarks * 100) / safeMax
            val grade = when {
                pct >= 90 -> "A+"
                pct >= 80 -> "A"
                pct >= 70 -> "B+"
                pct >= 60 -> "B"
                pct >= 45 -> "C"
                else -> "D"
            }
            val payload = linkedMapOf<String, Any?>(
                "studentId" to studentId.trim().take(128),
                "studentName" to studentName.trim().take(100),
                "classId" to classId.trim().take(128).ifBlank { "General" },
                "examTitle" to examTitle.trim().take(140),
                "subject" to subject.trim().take(80),
                "marksObtained" to safeMarks,
                "maxMarks" to safeMax,
                "grade" to grade,
                "remarks" to remarks.trim().take(500).ifBlank { null },
                "testCategoryId" to testCategoryId.trim().take(128).ifBlank { null },
                "testCategoryName" to testCategoryName.trim().take(80).ifBlank { null },
                "examPeriod" to examPeriod.trim().take(60).ifBlank { null },
                "rankPosition" to rankPosition.takeIf { it > 0L }?.coerceAtMost(1000L),
                "updatedByUid" to uid,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    // --- ONLINE TESTS & ATTEMPTS ---
    fun observeOnlineTests(uid: String): Flow<List<OnlineTest>> = flow {
        if (uid.isBlank()) {
            emit(emptyList())
            return@flow
        }
        val path = "onlineTests"
        emitAll(
            db.collection(path).snapshots()
                .map { snap ->
                    snap.toObjects(OnlineTest::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val root = unwrapFirestoreThrowable(error) ?: throw error
                    if (auth.currentUser?.uid == uid) handleFirestoreError(root, OperationType.LIST, path)
                    throw root
                }
        )
    }

    suspend fun createOnlineTest(
        title: String,
        classId: String,
        subject: String,
        durationMinutes: Long,
        questions: List<TestQuestion>
    ): Result<Unit> {
        val docRef = db.collection("onlineTests").document()
        return try {
            val uid = requireUserId()
            require(title.trim().isNotBlank() && questions.isNotEmpty()) { "Test title and at least one question required" }
            val questionMaps = questions.take(50).map { q ->
                mapOf(
                    "question" to q.question.trim(),
                    "options" to q.options.map { it.trim() },
                    "correctIndex" to q.correctIndex
                )
            }
            val payload = mapOf(
                "title" to title.trim().take(140),
                "classId" to classId.trim().take(128).ifBlank { "All Classes" },
                "subject" to subject.trim().take(80).ifBlank { "General" },
                "durationMinutes" to durationMinutes.coerceIn(1L, 300L),
                "questions" to questionMaps,
                "createdByUid" to uid,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    fun observeTestAttempts(uid: String, role: UserRole, targetStudentId: String): Flow<List<TestAttempt>> = flow {
        if (uid.isBlank()) {
            emit(emptyList())
            return@flow
        }
        val path = "testAttempts"
        val isStaff = role == UserRole.ADMIN || role == UserRole.TEACHER
        val query = if (isStaff) {
            db.collection(path)
        } else {
            db.collection(path).whereEqualTo("studentId", targetStudentId.ifBlank { uid })
        }
        emitAll(
            query.snapshots()
                .map { snap ->
                    snap.toObjects(TestAttempt::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val root = unwrapFirestoreThrowable(error) ?: throw error
                    if (auth.currentUser?.uid == uid) handleFirestoreError(root, OperationType.LIST, path)
                    throw root
                }
        )
    }

    suspend fun submitTestAttempt(
        testId: String,
        testTitle: String,
        studentName: String,
        score: Long,
        totalQuestions: Long
    ): Result<Unit> {
        val docRef = db.collection("testAttempts").document()
        return try {
            val uid = requireUserId()
            val safeTotal = totalQuestions.coerceIn(1L, 100L)
            val safeScore = score.coerceIn(0L, safeTotal)
            val payload = mapOf(
                "testId" to testId.trim().take(128),
                "testTitle" to testTitle.trim().take(140),
                "studentId" to uid,
                "studentName" to studentName.trim().take(100).ifBlank { "Student" },
                "score" to safeScore,
                "totalQuestions" to safeTotal,
                "createdAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }
}
