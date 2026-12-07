package com.example.data

import android.content.Context
import com.example.R
import com.example.firebase.OperationType
import com.example.firebase.handleFirestoreError
import com.example.firebase.unwrapFirestoreThrowable
import com.example.model.AcademyFormType
import com.example.model.AppLanguage
import com.example.model.FeeRecord
import com.example.model.FormConfig
import com.example.model.FormSubmission
import com.example.model.NoticeItem
import com.example.model.PushNotificationItem
import com.example.model.UserProfile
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

private const val BOOTSTRAP_ADMIN_EMAIL = "shirivastavpooja7@gmail.com"

fun createNamedFirestore(context: Context): FirebaseFirestore {
    val dbId = context.applicationContext.getString(R.string.firestore_database_id)
    return FirebaseFirestore.getInstance(dbId)
}

class UserAndOpsRepository(private val db: FirebaseFirestore) {
    constructor(context: Context) : this(createNamedFirestore(context))

    private val auth = Firebase.auth

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")

    fun isCurrentUserBootstrapAdmin(): Boolean {
        val user = auth.currentUser ?: return false
        return user.isEmailVerified && user.email.equals(BOOTSTRAP_ADMIN_EMAIL, ignoreCase = true)
    }

    fun observeOwnProfile(uid: String): Flow<UserProfile?> = flow {
        if (uid.isBlank()) {
            emit(null)
            return@flow
        }
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snap ->
                    if (snap.exists()) {
                        snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    } else null
                }
                .catch { error ->
                    val root = unwrapFirestoreThrowable(error) ?: throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(root, OperationType.GET, path)
                    }
                    throw root
                }
        )
    }

    fun observeDirectory(uid: String, isStaff: Boolean): Flow<List<UserProfile>> = flow {
        if (uid.isBlank()) {
            emit(emptyList())
            return@flow
        }
        val path = "users"
        val query = if (isStaff) {
            db.collection(path)
        } else {
            db.collection(path).whereEqualTo("uid", uid)
        }
        emitAll(
            query.snapshots()
                .map { snap ->
                    snap.toObjects(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.name.lowercase() }
                }
                .catch { error ->
                    val root = unwrapFirestoreThrowable(error) ?: throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(root, OperationType.LIST, path)
                    }
                    throw root
                }
        )
    }

    suspend fun createOwnProfile(
        name: String,
        phone: String,
        selectedRole: UserRole,
        classId: String,
        rollNumber: String,
        linkedStudentId: String,
        language: AppLanguage
    ): Result<Unit> {
        val user = auth.currentUser
        val uid = user?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/$uid"
        return try {
            val cleanName = name.trim().take(100).ifBlank { user.displayName ?: "Academy User" }
            val email = (user.email ?: "member@lakshya.edu").take(150)
            val bootstrap = isCurrentUserBootstrapAdmin()

            val effectiveRole = when {
                bootstrap -> selectedRole.code
                selectedRole == UserRole.ADMIN -> UserRole.STUDENT.code
                else -> selectedRole.code
            }
            val approved = when {
                bootstrap -> true
                selectedRole == UserRole.ADMIN -> false
                else -> true
            }

            val payload = linkedMapOf<String, Any?>(
                "uid" to uid,
                "name" to cleanName,
                "email" to email,
                "phone" to phone.trim().take(30).ifBlank { null },
                "role" to effectiveRole,
                "requestedRole" to selectedRole.code,
                "classId" to classId.trim().take(128).ifBlank { null },
                "rollNumber" to rollNumber.trim().take(50).ifBlank { null },
                "linkedStudentId" to linkedStudentId.trim().take(128).ifBlank { null },
                "approved" to approved,
                "preferredLanguage" to language.code,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }

            db.collection("users").document(uid).set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateOwnPreferences(
        language: AppLanguage? = null,
        fcmToken: String? = null,
        classId: String? = null,
        linkedStudentId: String? = null
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/$uid"
        return try {
            val updates = linkedMapOf<String, Any>(
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (language != null) updates["preferredLanguage"] = language.code
            if (!fcmToken.isNullOrBlank()) updates["fcmToken"] = fcmToken.take(512)
            if (classId != null) updates["classId"] = classId.trim().take(128)
            if (linkedStudentId != null) updates["linkedStudentId"] = linkedStudentId.trim().take(128)

            db.collection("users").document(uid).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateOwnProfileDetails(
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
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/$uid"
        return try {
            val updates = linkedMapOf<String, Any>(
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (!name.isNullOrBlank()) updates["name"] = name.trim().take(100)
            if (phone != null) updates["phone"] = phone.trim().take(30)
            if (classId != null) updates["classId"] = classId.trim().take(128)
            if (rollNumber != null) updates["rollNumber"] = rollNumber.trim().take(50)
            if (shiftTiming != null) updates["shiftTiming"] = shiftTiming.trim().take(80)
            if (fatherName != null) updates["fatherName"] = fatherName.trim().take(100)
            if (motherName != null) updates["motherName"] = motherName.trim().take(100)
            if (fatherPhone != null) updates["fatherPhone"] = fatherPhone.trim().take(30)
            if (motherPhone != null) updates["motherPhone"] = motherPhone.trim().take(30)
            if (fatherPhotoBase64 != null) updates["fatherPhotoBase64"] = fatherPhotoBase64.take(350_000)
            if (motherPhotoBase64 != null) updates["motherPhotoBase64"] = motherPhotoBase64.take(350_000)
            if (permanentAddress != null) updates["permanentAddress"] = permanentAddress.trim().take(400)
            if (correspondenceAddress != null) updates["correspondenceAddress"] = correspondenceAddress.trim().take(400)
            if (tuitionTeacherName != null) updates["tuitionTeacherName"] = tuitionTeacherName.trim().take(100)
            if (tuitionTeacherPhone != null) updates["tuitionTeacherPhone"] = tuitionTeacherPhone.trim().take(30)

            db.collection("users").document(uid).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun adminAddMember(
        name: String,
        email: String,
        phone: String,
        role: UserRole,
        classId: String,
        rollNumber: String,
        linkedStudentId: String
    ): Result<Unit> {
        val docRef = db.collection("users").document()
        val path = docRef.path
        return try {
            requireUserId()
            val cleanName = name.trim().take(100)
            require(cleanName.isNotBlank()) { "Name is required" }
            val cleanEmail = email.trim().take(150).ifBlank { "${docRef.id}@lakshya.edu" }
            val payload = linkedMapOf<String, Any?>(
                "uid" to docRef.id,
                "name" to cleanName,
                "email" to cleanEmail,
                "phone" to phone.trim().take(30).ifBlank { null },
                "role" to role.code,
                "requestedRole" to role.code,
                "classId" to classId.trim().take(128).ifBlank { null },
                "rollNumber" to rollNumber.trim().take(50).ifBlank { null },
                "linkedStudentId" to linkedStudentId.trim().take(128).ifBlank { null },
                "approved" to true,
                "preferredLanguage" to "en",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun adminUpdateUserRole(
        targetUid: String,
        newRole: UserRole,
        approved: Boolean,
        classId: String? = null,
        linkedStudentId: String? = null
    ): Result<Unit> {
        val path = "users/$targetUid"
        return try {
            requireUserId()
            require(targetUid.isNotBlank()) { "Target user ID required" }
            val updates = linkedMapOf<String, Any>(
                "role" to newRole.code,
                "approved" to approved,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (classId != null) updates["classId"] = classId.trim().take(128)
            if (linkedStudentId != null) updates["linkedStudentId"] = linkedStudentId.trim().take(128)
            db.collection("users").document(targetUid).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun adminDeleteMember(targetUid: String): Result<Unit> {
        val path = "users/$targetUid"
        return try {
            val currentUid = requireUserId()
            require(targetUid.isNotBlank()) { "Target user ID required" }
            require(targetUid != currentUid) { "You cannot delete your own active Admin account." }
            db.collection("users").document(targetUid).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- NOTICES ---
    fun observeNotices(uid: String, role: UserRole): Flow<List<NoticeItem>> = flow {
        if (uid.isBlank()) {
            emit(emptyList())
            return@flow
        }
        val path = "notices"
        val isStaff = role == UserRole.ADMIN || role == UserRole.TEACHER
        val query = if (isStaff) {
            db.collection(path)
        } else {
            db.collection(path).whereIn("targetRole", listOf("ALL", role.code))
        }
        emitAll(
            query.snapshots()
                .map { snap ->
                    snap.toObjects(NoticeItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val root = unwrapFirestoreThrowable(error) ?: throw error
                    if (auth.currentUser?.uid == uid) handleFirestoreError(root, OperationType.LIST, path)
                    throw root
                }
        )
    }

    suspend fun publishNotice(
        title: String,
        body: String,
        targetRole: String,
        classId: String,
        priority: String,
        authorName: String
    ): Result<Unit> {
        val docRef = db.collection("notices").document()
        return try {
            val uid = requireUserId()
            require(title.trim().isNotBlank() && body.trim().isNotBlank()) { "Title and body are required" }
            val payload = linkedMapOf<String, Any?>(
                "title" to title.trim().take(160),
                "body" to body.trim().take(3000),
                "targetRole" to targetRole,
                "classId" to classId.trim().take(128).ifBlank { null },
                "priority" to priority,
                "authorUid" to uid,
                "authorName" to authorName.trim().take(100).ifBlank { "Academy Staff" },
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

    // --- PUSH NOTIFICATIONS ---
    fun observeNotifications(uid: String, role: UserRole): Flow<List<PushNotificationItem>> = flow {
        if (uid.isBlank()) {
            emit(emptyList())
            return@flow
        }
        val path = "notifications"
        val isStaff = role == UserRole.ADMIN || role == UserRole.TEACHER
        val query = if (isStaff) {
            db.collection(path)
        } else {
            db.collection(path).whereIn("targetRole", listOf("ALL", role.code))
        }
        emitAll(
            query.snapshots()
                .map { snap ->
                    snap.toObjects(PushNotificationItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val root = unwrapFirestoreThrowable(error) ?: throw error
                    if (auth.currentUser?.uid == uid) handleFirestoreError(root, OperationType.LIST, path)
                    throw root
                }
        )
    }

    suspend fun sendPushBroadcast(
        title: String,
        body: String,
        category: String,
        priority: String,
        targetRole: String,
        targetClassId: String,
        senderName: String,
        senderRole: String
    ): Result<Unit> {
        val docRef = db.collection("notifications").document()
        return try {
            val uid = requireUserId()
            require(title.trim().isNotBlank() && body.trim().isNotBlank()) { "Title and message required" }
            val payload = linkedMapOf<String, Any?>(
                "title" to title.trim().take(140),
                "body" to body.trim().take(1000),
                "category" to category,
                "priority" to priority,
                "targetRole" to targetRole,
                "targetClassId" to targetClassId.trim().take(128).ifBlank { null },
                "senderUid" to uid,
                "senderName" to senderName.trim().take(100).ifBlank { "Lakshya Staff" },
                "senderRole" to senderRole.take(30),
                "readByUids" to listOf(uid),
                "createdAt" to FieldValue.serverTimestamp()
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

    suspend fun markNotificationRead(notifId: String, currentReadBy: List<String>): Result<Unit> {
        val path = "notifications/$notifId"
        return try {
            val uid = requireUserId()
            if (uid in currentReadBy) return Result.success(Unit)
            val updated = (currentReadBy + uid).distinct().take(500)
            db.collection("notifications").document(notifId)
                .update("readByUids", updated)
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- FEES ---
    fun observeFees(uid: String, role: UserRole, targetStudentId: String): Flow<List<FeeRecord>> = flow {
        if (uid.isBlank()) {
            emit(emptyList())
            return@flow
        }
        val path = "fees"
        val query = when {
            role == UserRole.ADMIN -> db.collection(path)
            role == UserRole.TEACHER -> {
                emit(emptyList())
                return@flow
            }
            else -> db.collection(path).whereEqualTo("studentId", targetStudentId.ifBlank { uid })
        }
        emitAll(
            query.snapshots()
                .map { snap ->
                    snap.toObjects(FeeRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val root = unwrapFirestoreThrowable(error) ?: throw error
                    if (auth.currentUser?.uid == uid) handleFirestoreError(root, OperationType.LIST, path)
                    throw root
                }
        )
    }

    suspend fun addFeeRecord(
        studentId: String,
        studentName: String,
        classId: String,
        monthLabel: String,
        amountInr: Long,
        dueDate: String,
        status: String,
        paymentNote: String
    ): Result<Unit> {
        val docRef = db.collection("fees").document()
        return try {
            val uid = requireUserId()
            require(studentId.isNotBlank() && studentName.isNotBlank()) { "Student is required" }
            val payload = linkedMapOf<String, Any?>(
                "studentId" to studentId.trim().take(128),
                "studentName" to studentName.trim().take(100),
                "classId" to classId.trim().take(128).ifBlank { "General" },
                "monthLabel" to monthLabel.trim().take(60),
                "amountInr" to amountInr.coerceIn(0L, 500000L),
                "dueDate" to dueDate.trim().take(40),
                "status" to status,
                "paymentNote" to paymentNote.trim().take(300).ifBlank { null },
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

    suspend fun updateFeeStatus(feeId: String, newStatus: String, note: String): Result<Unit> {
        val path = "fees/$feeId"
        return try {
            val uid = requireUserId()
            val updates = linkedMapOf<String, Any>(
                "status" to newStatus,
                "updatedByUid" to uid,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (note.isNotBlank()) updates["paymentNote"] = note.trim().take(300)
            db.collection("fees").document(feeId).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- GOOGLE FORMS CONFIG & SUBMISSIONS ---
    fun observeFormConfigs(uid: String): Flow<List<FormConfig>> = flow {
        if (uid.isBlank()) {
            emit(emptyList())
            return@flow
        }
        val path = "formConfigs"
        emitAll(
            db.collection(path).snapshots()
                .map { snap -> snap.toObjects(FormConfig::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .catch { error ->
                    val root = unwrapFirestoreThrowable(error) ?: throw error
                    if (auth.currentUser?.uid == uid) handleFirestoreError(root, OperationType.LIST, path)
                    throw root
                }
        )
    }

    suspend fun saveFormConfig(formType: AcademyFormType, title: String, url: String): Result<Unit> {
        val path = "formConfigs/${formType.code}"
        return try {
            val uid = requireUserId()
            val payload = mapOf(
                "formType" to formType.code,
                "title" to title.trim().take(120),
                "googleFormUrl" to url.trim().take(600),
                "updatedByUid" to uid,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("formConfigs").document(formType.code).set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    fun observeFormSubmissions(uid: String, isAdmin: Boolean): Flow<List<FormSubmission>> = flow {
        if (uid.isBlank()) {
            emit(emptyList())
            return@flow
        }
        val path = "formSubmissions"
        val query = if (isAdmin) {
            db.collection(path)
        } else {
            db.collection(path).whereEqualTo("submittedByUid", uid)
        }
        emitAll(
            query.snapshots()
                .map { snap ->
                    snap.toObjects(FormSubmission::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val root = unwrapFirestoreThrowable(error) ?: throw error
                    if (auth.currentUser?.uid == uid) handleFirestoreError(root, OperationType.LIST, path)
                    throw root
                }
        )
    }

    suspend fun submitForm(
        formType: AcademyFormType,
        submittedByName: String,
        applicantName: String,
        phone: String,
        className: String,
        details: String,
        amountOrScore: String
    ): Result<Unit> {
        val docRef = db.collection("formSubmissions").document()
        return try {
            val uid = requireUserId()
            require(applicantName.trim().isNotBlank() && details.trim().isNotBlank()) { "Applicant name and details required" }
            val payload = linkedMapOf<String, Any?>(
                "formType" to formType.code,
                "submittedByUid" to uid,
                "submittedByName" to submittedByName.trim().take(100).ifBlank { "Member" },
                "applicantName" to applicantName.trim().take(100),
                "phone" to phone.trim().take(30).ifBlank { null },
                "className" to className.trim().take(80).ifBlank { null },
                "details" to details.trim().take(2000),
                "amountOrScore" to amountOrScore.trim().take(60).ifBlank { null },
                "status" to "PENDING",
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

    suspend fun updateFormSubmissionStatus(submissionId: String, status: String): Result<Unit> {
        val path = "formSubmissions/$submissionId"
        return try {
            requireUserId()
            db.collection("formSubmissions").document(submissionId)
                .update(mapOf("status" to status, "updatedAt" to FieldValue.serverTimestamp()))
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }
}
