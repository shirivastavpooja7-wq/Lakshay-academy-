package com.example.data

import android.content.Context
import com.example.firebase.OperationType
import com.example.firebase.handleFirestoreError
import com.example.firebase.unwrapFirestoreThrowable
import com.example.model.AchievementItem
import com.example.model.ComplaintItem
import com.example.model.DiaryActivity
import com.example.model.GalleryAlbum
import com.example.model.GalleryItem
import com.example.model.SubjectTeacher
import com.example.model.SyllabusItem
import com.example.model.TestCategory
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

class CampusExtensionsRepository(private val db: FirebaseFirestore) {
    constructor(context: Context) : this(createNamedFirestore(context))

    private val auth = Firebase.auth

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")

    // --- 1. DYNAMIC TEST CATEGORIES ---
    fun observeTestCategories(uid: String): Flow<List<TestCategory>> = flow {
        if (uid.isBlank()) {
            emit(emptyList())
            return@flow
        }
        val path = "testCategories"
        emitAll(
            db.collection(path).snapshots()
                .map { snap ->
                    snap.toObjects(TestCategory::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.name.lowercase() }
                }
                .catch { error ->
                    val root = unwrapFirestoreThrowable(error) ?: throw error
                    if (auth.currentUser?.uid == uid) handleFirestoreError(root, OperationType.LIST, path)
                    throw root
                }
        )
    }

    suspend fun addTestCategory(name: String, description: String, classId: String): Result<Unit> {
        val docRef = db.collection("testCategories").document()
        return try {
            val uid = requireUserId()
            val cleanName = name.trim().take(80)
            require(cleanName.isNotBlank()) { "Category name is required" }
            val payload = linkedMapOf<String, Any?>(
                "name" to cleanName,
                "description" to description.trim().take(300).ifBlank { null },
                "classId" to classId.trim().take(128).ifBlank { null },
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

    suspend fun deleteTestCategory(categoryId: String): Result<Unit> =
        deleteDoc("testCategories", categoryId)

    // --- 2. STUDENT ACHIEVEMENTS ---
    fun observeAchievements(uid: String, role: UserRole, targetStudentId: String): Flow<List<AchievementItem>> = flow {
        if (uid.isBlank()) {
            emit(emptyList())
            return@flow
        }
        val path = "achievements"
        val isStaff = role == UserRole.ADMIN || role == UserRole.TEACHER
        val query = if (isStaff) {
            db.collection(path)
        } else {
            db.collection(path).whereEqualTo("studentId", targetStudentId.ifBlank { uid })
        }
        emitAll(
            query.snapshots()
                .map { snap ->
                    snap.toObjects(AchievementItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val root = unwrapFirestoreThrowable(error) ?: throw error
                    if (auth.currentUser?.uid == uid) handleFirestoreError(root, OperationType.LIST, path)
                    throw root
                }
        )
    }

    suspend fun addAchievement(
        studentId: String,
        studentName: String,
        classId: String,
        title: String,
        category: String,
        description: String,
        awardedDate: String
    ): Result<Unit> {
        val docRef = db.collection("achievements").document()
        return try {
            val uid = requireUserId()
            require(studentId.isNotBlank() && title.trim().isNotBlank()) { "Student and achievement title required" }
            val payload = mapOf(
                "studentId" to studentId.trim().take(128),
                "studentName" to studentName.trim().take(100).ifBlank { "Student" },
                "classId" to classId.trim().take(128).ifBlank { "General" },
                "title" to title.trim().take(140),
                "category" to category,
                "description" to description.trim().take(1000).ifBlank { title.trim().take(1000) },
                "awardedDate" to awardedDate.trim().take(40).ifBlank { "2026" },
                "awardedByUid" to uid,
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

    suspend fun deleteAchievement(achievementId: String): Result<Unit> =
        deleteDoc("achievements", achievementId)

    // --- 3. SYLLABUS ---
    fun observeSyllabusItems(uid: String): Flow<List<SyllabusItem>> = flow {
        if (uid.isBlank()) {
            emit(emptyList())
            return@flow
        }
        val path = "syllabusItems"
        emitAll(
            db.collection(path).snapshots()
                .map { snap ->
                    snap.toObjects(SyllabusItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedWith(compareBy({ it.classId }, { it.subject }, { it.unitTitle }))
                }
                .catch { error ->
                    val root = unwrapFirestoreThrowable(error) ?: throw error
                    if (auth.currentUser?.uid == uid) handleFirestoreError(root, OperationType.LIST, path)
                    throw root
                }
        )
    }

    suspend fun addSyllabusItem(
        classId: String,
        subject: String,
        unitTitle: String,
        topics: String,
        termLabel: String,
        status: String
    ): Result<Unit> {
        val docRef = db.collection("syllabusItems").document()
        return try {
            val uid = requireUserId()
            require(unitTitle.trim().isNotBlank() && topics.trim().isNotBlank()) { "Unit title and topics required" }
            val payload = linkedMapOf<String, Any?>(
                "classId" to classId.trim().take(128).ifBlank { "Class 10" },
                "subject" to subject.trim().take(80).ifBlank { "General" },
                "unitTitle" to unitTitle.trim().take(140),
                "topics" to topics.trim().take(3000),
                "termLabel" to termLabel.trim().take(60).ifBlank { null },
                "status" to status,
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

    suspend fun updateSyllabusStatus(syllabusId: String, newStatus: String): Result<Unit> {
        val path = "syllabusItems/$syllabusId"
        return try {
            val uid = requireUserId()
            db.collection("syllabusItems").document(syllabusId)
                .update(
                    mapOf(
                        "status" to newStatus,
                        "updatedByUid" to uid,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteSyllabusItem(syllabusId: String): Result<Unit> =
        deleteDoc("syllabusItems", syllabusId)

    // --- 4. TUITION COMMUNICATION & COMPLAINTS ---
    fun observeComplaints(uid: String, role: UserRole, targetStudentId: String): Flow<List<ComplaintItem>> = flow {
        if (uid.isBlank()) {
            emit(emptyList())
            return@flow
        }
        val path = "complaints"
        val isStaff = role == UserRole.ADMIN || role == UserRole.TEACHER
        val query = if (isStaff) {
            db.collection(path)
        } else {
            db.collection(path).whereEqualTo("studentId", targetStudentId.ifBlank { uid })
        }
        emitAll(
            query.snapshots()
                .map { snap ->
                    snap.toObjects(ComplaintItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val root = unwrapFirestoreThrowable(error) ?: throw error
                    if (auth.currentUser?.uid == uid) handleFirestoreError(root, OperationType.LIST, path)
                    throw root
                }
        )
    }

    suspend fun submitComplaint(
        studentName: String,
        classId: String,
        category: String,
        subject: String,
        description: String
    ): Result<Unit> {
        val docRef = db.collection("complaints").document()
        return try {
            val uid = requireUserId()
            require(subject.trim().isNotBlank() && description.trim().isNotBlank()) { "Subject and details are required" }
            val payload = linkedMapOf<String, Any?>(
                "studentId" to uid,
                "studentName" to studentName.trim().take(100).ifBlank { "Student" },
                "classId" to classId.trim().take(128).ifBlank { null },
                "category" to category,
                "subject" to subject.trim().take(140),
                "description" to description.trim().take(2000),
                "status" to "ACTIVE",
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

    suspend fun replyAndUpdateComplaint(
        complaintId: String,
        status: String,
        adminReply: String,
        repliedByName: String
    ): Result<Unit> {
        val path = "complaints/$complaintId"
        return try {
            requireUserId()
            val updates = linkedMapOf<String, Any>(
                "status" to status,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (adminReply.trim().isNotBlank()) {
                updates["adminReply"] = adminReply.trim().take(1500)
                updates["repliedByName"] = repliedByName.trim().take(100).ifBlank { "Lakshya Admin" }
            }
            db.collection("complaints").document(complaintId).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun closeOwnComplaint(complaintId: String): Result<Unit> {
        val path = "complaints/$complaintId"
        return try {
            requireUserId()
            db.collection("complaints").document(complaintId)
                .update(mapOf("status" to "CLOSED", "updatedAt" to FieldValue.serverTimestamp()))
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- 5. PHOTO GALLERY, VIDEO GALLERY & TUITION VIDEOS ---
    fun observeGalleryAlbums(uid: String): Flow<List<GalleryAlbum>> = flow {
        if (uid.isBlank()) {
            emit(emptyList())
            return@flow
        }
        val path = "galleryAlbums"
        emitAll(
            db.collection(path).snapshots()
                .map { snap ->
                    snap.toObjects(GalleryAlbum::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val root = unwrapFirestoreThrowable(error) ?: throw error
                    if (auth.currentUser?.uid == uid) handleFirestoreError(root, OperationType.LIST, path)
                    throw root
                }
        )
    }

    suspend fun createGalleryAlbum(
        title: String,
        description: String,
        albumType: String,
        coverPhotoBase64: String? = null
    ): Result<Unit> {
        val docRef = db.collection("galleryAlbums").document()
        return try {
            val uid = requireUserId()
            require(title.trim().isNotBlank()) { "Album title is required" }
            val payload = linkedMapOf<String, Any?>(
                "title" to title.trim().take(120),
                "description" to description.trim().take(500).ifBlank { null },
                "albumType" to albumType,
                "coverPhotoBase64" to coverPhotoBase64?.takeIf { it.isNotBlank() && it.length <= 350_000 },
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

    suspend fun deleteGalleryAlbum(albumId: String): Result<Unit> =
        deleteDoc("galleryAlbums", albumId)

    fun observeGalleryItems(uid: String): Flow<List<GalleryItem>> = flow {
        if (uid.isBlank()) {
            emit(emptyList())
            return@flow
        }
        val path = "galleryItems"
        emitAll(
            db.collection(path).snapshots()
                .map { snap ->
                    snap.toObjects(GalleryItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val root = unwrapFirestoreThrowable(error) ?: throw error
                    if (auth.currentUser?.uid == uid) handleFirestoreError(root, OperationType.LIST, path)
                    throw root
                }
        )
    }

    suspend fun addGalleryPhoto(
        albumId: String,
        title: String,
        caption: String,
        imageBase64: String
    ): Result<Unit> {
        val docRef = db.collection("galleryItems").document()
        return try {
            val uid = requireUserId()
            require(albumId.isNotBlank() && imageBase64.isNotBlank()) { "Album and photo are required" }
            require(imageBase64.length <= 350_000) { "Photo is too large; please pick a smaller image." }
            val payload = linkedMapOf<String, Any?>(
                "albumId" to albumId.trim().take(128),
                "mediaType" to "PHOTO",
                "title" to title.trim().take(140).ifBlank { "Academy Photo" },
                "caption" to caption.trim().take(500).ifBlank { null },
                "imageBase64" to imageBase64,
                "uploadedByUid" to uid,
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

    suspend fun addGalleryVideo(
        albumId: String,
        mediaType: String,
        title: String,
        caption: String,
        videoUrl: String
    ): Result<Unit> {
        val docRef = db.collection("galleryItems").document()
        return try {
            val uid = requireUserId()
            require(albumId.isNotBlank() && title.trim().isNotBlank() && videoUrl.trim().isNotBlank()) {
                "Album, title, and video link are required"
            }
            val payload = linkedMapOf<String, Any?>(
                "albumId" to albumId.trim().take(128),
                "mediaType" to if (mediaType == "TUITION_VIDEO") "TUITION_VIDEO" else "VIDEO",
                "title" to title.trim().take(140),
                "caption" to caption.trim().take(500).ifBlank { null },
                "videoUrl" to videoUrl.trim().take(600),
                "uploadedByUid" to uid,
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

    suspend fun deleteGalleryItem(itemId: String): Result<Unit> =
        deleteDoc("galleryItems", itemId)

    // --- 6. TUITION DIARY ACTIVITIES ---
    fun observeDiaryActivities(uid: String): Flow<List<DiaryActivity>> = flow {
        if (uid.isBlank()) {
            emit(emptyList())
            return@flow
        }
        val path = "diaryActivities"
        emitAll(
            db.collection(path).snapshots()
                .map { snap ->
                    snap.toObjects(DiaryActivity::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val root = unwrapFirestoreThrowable(error) ?: throw error
                    if (auth.currentUser?.uid == uid) handleFirestoreError(root, OperationType.LIST, path)
                    throw root
                }
        )
    }

    suspend fun addDiaryActivity(
        classId: String,
        title: String,
        description: String,
        activityDate: String,
        category: String,
        targetStudentId: String,
        createdByName: String
    ): Result<Unit> {
        val docRef = db.collection("diaryActivities").document()
        return try {
            val uid = requireUserId()
            require(title.trim().isNotBlank() && description.trim().isNotBlank()) { "Title and details are required" }
            val payload = linkedMapOf<String, Any?>(
                "classId" to classId.trim().take(128).ifBlank { "All Classes" },
                "title" to title.trim().take(140),
                "description" to description.trim().take(2000),
                "activityDate" to activityDate.trim().take(40).ifBlank { "Today" },
                "category" to category,
                "targetStudentId" to targetStudentId.trim().take(128).ifBlank { null },
                "createdByUid" to uid,
                "createdByName" to createdByName.trim().take(100).ifBlank { "Teacher" },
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

    suspend fun deleteDiaryActivity(activityId: String): Result<Unit> =
        deleteDoc("diaryActivities", activityId)

    // --- 7. SUBJECT & TUITION TEACHERS ---
    fun observeSubjectTeachers(uid: String): Flow<List<SubjectTeacher>> = flow {
        if (uid.isBlank()) {
            emit(emptyList())
            return@flow
        }
        val path = "subjectTeachers"
        emitAll(
            db.collection(path).snapshots()
                .map { snap ->
                    snap.toObjects(SubjectTeacher::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedWith(compareByDescending<SubjectTeacher> { it.isPrimaryTuitionTeacher }.thenBy { it.subject.lowercase() })
                }
                .catch { error ->
                    val root = unwrapFirestoreThrowable(error) ?: throw error
                    if (auth.currentUser?.uid == uid) handleFirestoreError(root, OperationType.LIST, path)
                    throw root
                }
        )
    }

    suspend fun addSubjectTeacher(
        name: String,
        subject: String,
        classId: String,
        phone: String,
        email: String,
        isPrimaryTuitionTeacher: Boolean,
        shiftTiming: String
    ): Result<Unit> {
        val docRef = db.collection("subjectTeachers").document()
        return try {
            val uid = requireUserId()
            require(name.trim().isNotBlank() && subject.trim().isNotBlank()) { "Teacher name and subject required" }
            val payload = linkedMapOf<String, Any?>(
                "name" to name.trim().take(100),
                "subject" to subject.trim().take(80),
                "classId" to classId.trim().take(128).ifBlank { "All Classes" },
                "phone" to phone.trim().take(30).ifBlank { null },
                "email" to email.trim().take(120).ifBlank { null },
                "isPrimaryTuitionTeacher" to isPrimaryTuitionTeacher,
                "shiftTiming" to shiftTiming.trim().take(80).ifBlank { null },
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

    suspend fun deleteSubjectTeacher(teacherEntryId: String): Result<Unit> =
        deleteDoc("subjectTeachers", teacherEntryId)

    private suspend fun deleteDoc(collection: String, docId: String): Result<Unit> {
        val path = "$collection/$docId"
        return try {
            requireUserId()
            db.collection(collection).document(docId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }
}
