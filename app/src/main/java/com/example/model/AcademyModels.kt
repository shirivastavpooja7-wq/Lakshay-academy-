package com.example.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

val ACADEMY_CLASSES_1_TO_12: List<String> = (1..12).map { "Class $it" }

val ACADEMY_SUBJECTS: List<String> = listOf(
    "Science",
    "Mathematics",
    "English",
    "Hindi",
    "Social Studies",
    "Physics",
    "Chemistry",
    "Biology",
    "Computer Science",
    "Commerce / Accounts",
    "Economics",
    "EVS / GK"
)

fun normalizeGradeLabel(raw: String?): String {
    val match = Regex("\\b(1[0-2]|[1-9])\\b").find(raw.orEmpty())
    val grade = match?.groupValues?.getOrNull(1)?.toIntOrNull()
    return if (grade != null && grade in 1..12) "Class $grade" else "Class 10"
}

enum class UserRole(val code: String) {
    ADMIN("ADMIN"),
    TEACHER("TEACHER"),
    STUDENT("STUDENT"),
    PARENT("PARENT");

    companion object {
        fun fromCode(raw: String?): UserRole =
            entries.firstOrNull { it.code.equals(raw, ignoreCase = true) } ?: STUDENT
    }
}

enum class AppLanguage(
    val code: String,
    val label: String,
    val englishName: String,
    val nativeName: String,
    val speechLocaleTag: String
) {
    ENGLISH("en", "EN", "English", "English", "en-IN"),
    HINDI("hi", "हिन्दी", "Hindi", "हिन्दी", "hi-IN"),
    BENGALI("bn", "বাংলা", "Bengali", "বাংলা", "bn-IN"),
    MARATHI("mr", "मराठी", "Marathi", "मराठी", "mr-IN"),
    TAMIL("ta", "தமிழ்", "Tamil", "தமிழ்", "ta-IN"),
    TELUGU("te", "తెలుగు", "Telugu", "తెలుగు", "te-IN"),
    GUJARATI("gu", "ગુજરાતી", "Gujarati", "ગુજરાતી", "gu-IN"),
    PUNJABI("pa", "ਪੰਜਾਬੀ", "Punjabi", "ਪੰਜਾਬੀ", "pa-IN"),
    URDU("ur", "اردو", "Urdu", "اردو", "ur-IN"),
    KANNADA("kn", "ಕನ್ನಡ", "Kannada", "ಕನ್ನಡ", "kn-IN"),
    MALAYALAM("ml", "മലയാളം", "Malayalam", "മലയാളം", "ml-IN"),
    ODIA("or", "ଓଡ଼ିଆ", "Odia", "ଓଡ଼ିଆ", "or-IN"),
    ASSAMESE("as", "অসমীয়া", "Assamese", "অসমীয়া", "as-IN"),
    MAITHILI("mai", "मैथिली", "Maithili", "मैथिली", "hi-IN"),
    SANSKRIT("sa", "संस्कृतम्", "Sanskrit", "संस्कृतम्", "hi-IN"),
    KONKANI("kok", "कोंकणी", "Konkani", "कोंकणी", "mr-IN"),
    NEPALI("ne", "नेपाली", "Nepali", "नेपाली", "ne-NP"),
    SINDHI("sd", "सिंधी", "Sindhi", "सिंधी", "hi-IN"),
    KASHMIRI("ks", "कॉशुर", "Kashmiri", "कॉशुर", "hi-IN"),
    DOGRI("doi", "डोगरी", "Dogri", "डोगरी", "hi-IN"),
    MANIPURI("mni", "মৈতৈলোন্", "Manipuri", "মৈতৈলোন্", "bn-IN"),
    BODO("brx", "बड़ो", "Bodo", "बड़ो", "hi-IN"),
    SANTALI("sat", "ᱥᱟᱱᱛᱟᱲᱤ", "Santali", "ᱥᱟᱱᱛᱟᱲᱤ", "hi-IN"),
    BHOJPURI("bho", "भोजपुरी", "Bhojpuri", "भोजपुरी", "hi-IN"),
    RAJASTHANI("raj", "राजस्थानी", "Rajasthani", "राजस्थानी", "hi-IN"),
    HARYANVI("bgc", "हरियाणवी", "Haryanvi", "हरियाणवी", "hi-IN"),
    SPANISH("es", "ES", "Spanish", "Español", "es-ES"),
    FRENCH("fr", "FR", "French", "Français", "fr-FR"),
    GERMAN("de", "DE", "German", "Deutsch", "de-DE"),
    ARABIC("ar", "العربية", "Arabic", "العربية", "ar-SA"),
    PORTUGUESE("pt", "PT", "Portuguese", "Português", "pt-BR"),
    RUSSIAN("ru", "RU", "Russian", "Русский", "ru-RU"),
    JAPANESE("ja", "日本語", "Japanese", "日本語", "ja-JP"),
    KOREAN("ko", "한국어", "Korean", "한국어", "ko-KR"),
    CHINESE("zh", "中文", "Chinese", "中文", "zh-CN"),
    INDONESIAN("id", "ID", "Indonesian", "Bahasa Indonesia", "id-ID"),
    TURKISH("tr", "TR", "Turkish", "Türkçe", "tr-TR"),
    ITALIAN("it", "IT", "Italian", "Italiano", "it-IT"),
    DUTCH("nl", "NL", "Dutch", "Nederlands", "nl-NL"),
    POLISH("pl", "PL", "Polish", "Polski", "pl-PL"),
    VIETNAMESE("vi", "VI", "Vietnamese", "Tiếng Việt", "vi-VN"),
    THAI("th", "ไทย", "Thai", "ไทย", "th-TH"),
    MALAY("ms", "MS", "Malay", "Bahasa Melayu", "ms-MY"),
    PERSIAN("fa", "فارسی", "Persian", "فارسی", "fa-IR"),
    SWAHILI("sw", "SW", "Swahili", "Kiswahili", "sw-KE"),
    UKRAINIAN("uk", "UK", "Ukrainian", "Українська", "uk-UA"),
    GREEK("el", "EL", "Greek", "Ελληνικά", "el-GR"),
    SWEDISH("sv", "SV", "Swedish", "Svenska", "sv-SE"),
    FILIPINO("fil", "FIL", "Filipino", "Filipino", "fil-PH"),
    SINHALA("si", "සිංහල", "Sinhala", "සිංහල", "si-LK");

    companion object {
        fun fromCode(raw: String?): AppLanguage =
            entries.firstOrNull { it.code.equals(raw, ignoreCase = true) } ?: ENGLISH
    }
}

enum class AcademyFormType(val code: String) {
    ADMISSION("ADMISSION"),
    REGISTRATION("REGISTRATION"),
    FEE_SUBMISSION("FEE_SUBMISSION"),
    ONLINE_TEST("ONLINE_TEST"),
    STUDENT_FEEDBACK("STUDENT_FEEDBACK"),
    PARENT_FEEDBACK("PARENT_FEEDBACK");

    companion object {
        fun fromCode(raw: String?): AcademyFormType =
            entries.firstOrNull { it.code.equals(raw, ignoreCase = true) } ?: ADMISSION
    }
}

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val uid: String = "",
    val name: String = "",
    val email: String = "",
    val phone: String = "",
    val role: String = "STUDENT",
    val requestedRole: String = "STUDENT",
    val classId: String = "",
    val rollNumber: String = "",
    val linkedStudentId: String = "",
    val approved: Boolean = true,
    val preferredLanguage: String = "en",
    val fcmToken: String = "",
    val shiftTiming: String = "",
    val fatherName: String = "",
    val motherName: String = "",
    val fatherPhone: String = "",
    val motherPhone: String = "",
    val fatherPhotoBase64: String = "",
    val motherPhotoBase64: String = "",
    val permanentAddress: String = "",
    val correspondenceAddress: String = "",
    val tuitionTeacherName: String = "",
    val tuitionTeacherPhone: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun resolvedRole(): UserRole = UserRole.fromCode(role)
    fun resolvedRequestedRole(): UserRole = UserRole.fromCode(requestedRole)
    fun resolvedLanguage(): AppLanguage = AppLanguage.fromCode(preferredLanguage)
}

@Keep
@IgnoreExtraProperties
data class AcademyClass(
    @DocumentId val id: String = "",
    val name: String = "",
    val teacherId: String = "",
    val teacherName: String = "",
    val scheduleSummary: String = "",
    val timetableSummary: String = "",
    val createdByUid: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AttendanceRecord(
    @DocumentId val id: String = "",
    val studentId: String = "",
    val studentName: String = "",
    val classId: String = "",
    val date: String = "",
    val status: String = "PRESENT",
    val markedByUid: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class HomeworkItem(
    @DocumentId val id: String = "",
    val classId: String = "",
    val subject: String = "",
    val title: String = "",
    val description: String = "",
    val dueDate: String = "",
    val teacherId: String = "",
    val teacherName: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AssignmentSubmission(
    @DocumentId val id: String = "",
    val homeworkId: String = "",
    val studentId: String = "",
    val studentName: String = "",
    val classId: String = "",
    val answerText: String = "",
    val attachmentUrl: String = "",
    val status: String = "SUBMITTED",
    val remarks: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class StudyMaterial(
    @DocumentId val id: String = "",
    val classId: String = "",
    val subject: String = "",
    val title: String = "",
    val contentText: String = "",
    val pdfUrl: String = "",
    val uploadedByUid: String = "",
    val uploadedByName: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class NoticeItem(
    @DocumentId val id: String = "",
    val title: String = "",
    val body: String = "",
    val targetRole: String = "ALL",
    val classId: String = "",
    val priority: String = "NORMAL",
    val authorUid: String = "",
    val authorName: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PushNotificationItem(
    @DocumentId val id: String = "",
    val title: String = "",
    val body: String = "",
    val category: String = "NOTICE",
    val priority: String = "NORMAL",
    val targetRole: String = "ALL",
    val targetClassId: String = "",
    val senderUid: String = "",
    val senderName: String = "",
    val senderRole: String = "ADMIN",
    val readByUids: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ExamScheduleItem(
    @DocumentId val id: String = "",
    val title: String = "",
    val classId: String = "",
    val subject: String = "",
    val examDate: String = "",
    val timeSlot: String = "",
    val maxMarks: Long = 100L,
    val syllabus: String = "",
    val createdByUid: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ExamResult(
    @DocumentId val id: String = "",
    val studentId: String = "",
    val studentName: String = "",
    val classId: String = "",
    val examTitle: String = "",
    val subject: String = "",
    val marksObtained: Long = 0L,
    val maxMarks: Long = 100L,
    val grade: String = "A",
    val remarks: String = "",
    val testCategoryId: String = "",
    val testCategoryName: String = "",
    val examPeriod: String = "",
    val rankPosition: Long = 0L,
    val updatedByUid: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class TestQuestion(
    val question: String = "",
    val options: List<String> = emptyList(),
    val correctIndex: Long = 0L
)

@Keep
@IgnoreExtraProperties
data class OnlineTest(
    @DocumentId val id: String = "",
    val title: String = "",
    val classId: String = "",
    val subject: String = "",
    val durationMinutes: Long = 15L,
    val questions: List<TestQuestion> = emptyList(),
    val createdByUid: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class TestAttempt(
    @DocumentId val id: String = "",
    val testId: String = "",
    val testTitle: String = "",
    val studentId: String = "",
    val studentName: String = "",
    val score: Long = 0L,
    val totalQuestions: Long = 1L,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FeeRecord(
    @DocumentId val id: String = "",
    val studentId: String = "",
    val studentName: String = "",
    val classId: String = "",
    val monthLabel: String = "",
    val amountInr: Long = 0L,
    val dueDate: String = "",
    val status: String = "PENDING",
    val paymentNote: String = "",
    val updatedByUid: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FormConfig(
    @DocumentId val id: String = "",
    val formType: String = "ADMISSION",
    val title: String = "",
    val googleFormUrl: String = "",
    val updatedByUid: String = "",
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FormSubmission(
    @DocumentId val id: String = "",
    val formType: String = "ADMISSION",
    val submittedByUid: String = "",
    val submittedByName: String = "",
    val applicantName: String = "",
    val phone: String = "",
    val className: String = "",
    val details: String = "",
    val amountOrScore: String = "",
    val status: String = "PENDING",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class TestCategory(
    @DocumentId val id: String = "",
    val name: String = "",
    val description: String = "",
    val classId: String = "",
    val createdByUid: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AchievementItem(
    @DocumentId val id: String = "",
    val studentId: String = "",
    val studentName: String = "",
    val classId: String = "",
    val title: String = "",
    val category: String = "ACADEMIC",
    val description: String = "",
    val awardedDate: String = "",
    val awardedByUid: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SyllabusItem(
    @DocumentId val id: String = "",
    val classId: String = "",
    val subject: String = "",
    val unitTitle: String = "",
    val topics: String = "",
    val termLabel: String = "",
    val status: String = "UPCOMING",
    val updatedByUid: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ComplaintItem(
    @DocumentId val id: String = "",
    val studentId: String = "",
    val studentName: String = "",
    val classId: String = "",
    val category: String = "GENERAL_REQUEST",
    val subject: String = "",
    val description: String = "",
    val status: String = "ACTIVE",
    val adminReply: String = "",
    val repliedByName: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class GalleryAlbum(
    @DocumentId val id: String = "",
    val title: String = "",
    val description: String = "",
    val albumType: String = "PHOTO",
    val coverPhotoBase64: String = "",
    val createdByUid: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class GalleryItem(
    @DocumentId val id: String = "",
    val albumId: String = "",
    val mediaType: String = "PHOTO",
    val title: String = "",
    val caption: String = "",
    val imageBase64: String = "",
    val videoUrl: String = "",
    val uploadedByUid: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class DiaryActivity(
    @DocumentId val id: String = "",
    val classId: String = "",
    val title: String = "",
    val description: String = "",
    val activityDate: String = "",
    val category: String = "CLASS_ACTIVITY",
    val targetStudentId: String = "",
    val createdByUid: String = "",
    val createdByName: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SubjectTeacher(
    @DocumentId val id: String = "",
    val name: String = "",
    val subject: String = "",
    val classId: String = "",
    val phone: String = "",
    val email: String = "",
    val isPrimaryTuitionTeacher: Boolean = false,
    val shiftTiming: String = "",
    val updatedByUid: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)
