package com.example.teachersstudio.data

import android.content.Context
import android.net.Uri
import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

class TeacherStudioRepository(context: Context) {
    private val appContext = context.applicationContext
    private val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val auth: FirebaseAuth?
        get() = try { FirebaseAuth.getInstance() } catch (_: Exception) { null }

    private val firestore: FirebaseFirestore?
        get() = try { FirebaseFirestore.getInstance() } catch (_: Exception) { null }

    private val storage: FirebaseStorage?
        get() = try { FirebaseStorage.getInstance() } catch (_: Exception) { null }

    fun currentUid(): String? = auth?.currentUser?.uid
    fun isSignedIn(): Boolean = auth?.currentUser != null

    private fun docId(raw: String): String =
        raw.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(120).ifBlank { "id_${System.currentTimeMillis()}" }

    // -------- Local cache helpers --------
    private fun readJsonList(key: String): List<JSONObject> {
        val raw = prefs.getString(key, "[]") ?: "[]"
        return try {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    arr.optJSONObject(i)?.let(::add)
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun writeJsonList(key: String, list: List<JSONObject>) {
        val arr = JSONArray()
        list.forEach { arr.put(it) }
        prefs.edit().putString(key, arr.toString()).apply()
    }

    // -------- Language preference --------
    fun loadPreferredLanguage(): StudioLanguage =
        StudioLanguage.fromCode(prefs.getString(KEY_LANG, "en"))

    fun savePreferredLanguage(lang: StudioLanguage) {
        prefs.edit().putString(KEY_LANG, lang.code).apply()
    }

    // -------- History --------
    suspend fun loadHistory(): List<StudioHistoryItem> = withContext(Dispatchers.IO) {
        val local = readJsonList(KEY_HISTORY).map(StudioHistoryItem::fromJson)
        val uid = currentUid() ?: return@withContext local.sortedByDescending { it.updatedAt }
        val db = firestore ?: return@withContext local.sortedByDescending { it.updatedAt }
        try {
            val snap = db.collection("teacher_studio_history")
                .whereEqualTo("ownerUid", uid)
                .get()
                .await()
            val remote = snap.documents.mapNotNull { d ->
                val id = d.id
                val toolId = d.getString("toolId") ?: return@mapNotNull null
                val title = d.getString("title") ?: return@mapNotNull null
                StudioHistoryItem(
                    id = id,
                    toolId = toolId,
                    title = title,
                    subtitle = d.getString("subtitle").orEmpty(),
                    languageCode = d.getString("languageCode") ?: "en",
                    content = d.getString("content").orEmpty(),
                    secondaryContent = d.getString("secondaryContent").orEmpty(),
                    updatedAt = d.getLong("updatedAt") ?: 0L
                )
            }
            val merged = (remote + local).associateBy { it.id }.values
                .sortedByDescending { it.updatedAt }
                .take(80)
            writeJsonList(KEY_HISTORY, merged.map { it.toJson() })
            merged
        } catch (e: Exception) {
            Log.w(TAG, "loadHistory remote fallback: ${e.message}")
            local.sortedByDescending { it.updatedAt }
        }
    }

    suspend fun saveHistory(item: StudioHistoryItem): Boolean = withContext(Dispatchers.IO) {
        val current = readJsonList(KEY_HISTORY).map(StudioHistoryItem::fromJson).toMutableList()
        current.removeAll { it.id == item.id }
        current.add(0, item)
        writeJsonList(KEY_HISTORY, current.take(80).map { it.toJson() })

        val uid = currentUid() ?: return@withContext false
        val db = firestore ?: return@withContext false
        try {
            val map = mapOf(
                "ownerUid" to uid,
                "toolId" to item.toolId.take(64),
                "title" to item.title.take(200),
                "subtitle" to item.subtitle.take(300),
                "languageCode" to item.languageCode,
                "content" to item.content.take(95000),
                "secondaryContent" to item.secondaryContent.take(30000),
                "updatedAt" to item.updatedAt
            )
            db.collection("teacher_studio_history").document(docId(item.id)).set(map).await()
            true
        } catch (e: Exception) {
            Log.w(TAG, "saveHistory cloud sync deferred: ${e.message}")
            false
        }
    }

    suspend fun deleteHistory(id: String) = withContext(Dispatchers.IO) {
        val current = readJsonList(KEY_HISTORY).map(StudioHistoryItem::fromJson).filterNot { it.id == id }
        writeJsonList(KEY_HISTORY, current.map { it.toJson() })
        val db = firestore ?: return@withContext
        if (!isSignedIn()) return@withContext
        try {
            db.collection("teacher_studio_history").document(docId(id)).delete().await()
        } catch (e: Exception) {
            Log.w(TAG, "deleteHistory remote warning: ${e.message}")
        }
    }

    // -------- Chat Favorites --------
    suspend fun loadFavorites(): List<FavoriteResponseItem> = withContext(Dispatchers.IO) {
        val local = readJsonList(KEY_FAVORITES).map(FavoriteResponseItem::fromJson)
        val uid = currentUid() ?: return@withContext local.sortedByDescending { it.updatedAt }
        val db = firestore ?: return@withContext local.sortedByDescending { it.updatedAt }
        try {
            val snap = db.collection("teacher_favorites").whereEqualTo("ownerUid", uid).get().await()
            val remote = snap.documents.mapNotNull { d ->
                val text = d.getString("text") ?: return@mapNotNull null
                FavoriteResponseItem(
                    id = d.id,
                    prompt = d.getString("prompt").orEmpty(),
                    text = text,
                    languageCode = d.getString("languageCode") ?: "en",
                    updatedAt = d.getLong("updatedAt") ?: 0L
                )
            }
            val merged = (remote + local).associateBy { it.id }.values.sortedByDescending { it.updatedAt }
            writeJsonList(KEY_FAVORITES, merged.map { it.toJson() })
            merged
        } catch (e: Exception) {
            Log.w(TAG, "loadFavorites fallback: ${e.message}")
            local.sortedByDescending { it.updatedAt }
        }
    }

    suspend fun saveFavorite(item: FavoriteResponseItem): Boolean = withContext(Dispatchers.IO) {
        val current = readJsonList(KEY_FAVORITES).map(FavoriteResponseItem::fromJson).toMutableList()
        current.removeAll { it.id == item.id }
        current.add(0, item)
        writeJsonList(KEY_FAVORITES, current.map { it.toJson() })
        val uid = currentUid() ?: return@withContext false
        val db = firestore ?: return@withContext false
        try {
            db.collection("teacher_favorites").document(docId(item.id)).set(
                mapOf(
                    "ownerUid" to uid,
                    "prompt" to item.prompt.take(1000),
                    "text" to item.text.take(29000),
                    "languageCode" to item.languageCode,
                    "updatedAt" to item.updatedAt
                )
            ).await()
            true
        } catch (e: Exception) {
            Log.w(TAG, "saveFavorite sync warning: ${e.message}")
            false
        }
    }

    suspend fun deleteFavorite(id: String) = withContext(Dispatchers.IO) {
        val current = readJsonList(KEY_FAVORITES).map(FavoriteResponseItem::fromJson).filterNot { it.id == id }
        writeJsonList(KEY_FAVORITES, current.map { it.toJson() })
        try {
            if (isSignedIn()) firestore?.collection("teacher_favorites")?.document(docId(id))?.delete()?.await()
        } catch (_: Exception) {}
    }

    // -------- Students --------
    suspend fun loadStudents(): List<TeacherStudent> = withContext(Dispatchers.IO) {
        val local = readJsonList(KEY_STUDENTS).map(TeacherStudent::fromJson)
        val uid = currentUid() ?: return@withContext local.sortedBy { it.rollNumber }
        val db = firestore ?: return@withContext local
        try {
            val snap = db.collection("teacher_students").whereEqualTo("ownerUid", uid).get().await()
            val remote = snap.documents.mapNotNull { d ->
                val name = d.getString("fullName") ?: return@mapNotNull null
                TeacherStudent(
                    id = d.id,
                    fullName = name,
                    rollNumber = d.getString("rollNumber").orEmpty(),
                    className = d.getString("className").orEmpty(),
                    guardianContact = d.getString("guardianContact").orEmpty(),
                    progressNote = d.getString("progressNote").orEmpty(),
                    updatedAt = d.getLong("updatedAt") ?: 0L
                )
            }
            val merged = (remote + local).associateBy { it.id }.values.sortedBy { it.className + it.rollNumber }
            writeJsonList(KEY_STUDENTS, merged.map { it.toJson() })
            merged
        } catch (e: Exception) {
            Log.w(TAG, "loadStudents fallback: ${e.message}")
            local
        }
    }

    suspend fun saveStudent(student: TeacherStudent): Boolean = withContext(Dispatchers.IO) {
        val current = readJsonList(KEY_STUDENTS).map(TeacherStudent::fromJson).toMutableList()
        current.removeAll { it.id == student.id }
        current.add(student)
        writeJsonList(KEY_STUDENTS, current.map { it.toJson() })
        val uid = currentUid() ?: return@withContext false
        val db = firestore ?: return@withContext false
        try {
            db.collection("teacher_students").document(docId(student.id)).set(
                mapOf(
                    "ownerUid" to uid,
                    "fullName" to student.fullName.take(140),
                    "rollNumber" to student.rollNumber.take(64),
                    "className" to student.className.take(80),
                    "guardianContact" to student.guardianContact.take(80),
                    "progressNote" to student.progressNote.take(2000),
                    "updatedAt" to student.updatedAt
                )
            ).await()
            true
        } catch (_: Exception) {
            false
        }
    }

    suspend fun deleteStudent(id: String) = withContext(Dispatchers.IO) {
        val current = readJsonList(KEY_STUDENTS).map(TeacherStudent::fromJson).filterNot { it.id == id }
        writeJsonList(KEY_STUDENTS, current.map { it.toJson() })
        try {
            if (isSignedIn()) firestore?.collection("teacher_students")?.document(docId(id))?.delete()?.await()
        } catch (_: Exception) {}
    }

    // -------- Attendance --------
    suspend fun loadAttendance(): List<AttendanceRecord> = withContext(Dispatchers.IO) {
        val local = readJsonList(KEY_ATTENDANCE).map(AttendanceRecord::fromJson)
        val uid = currentUid() ?: return@withContext local.sortedByDescending { it.dateKey }
        val db = firestore ?: return@withContext local
        try {
            val snap = db.collection("teacher_attendance").whereEqualTo("ownerUid", uid).get().await()
            val remote = snap.documents.mapNotNull { d ->
                val dateKey = d.getString("dateKey") ?: return@mapNotNull null
                @Suppress("UNCHECKED_CAST")
                val rawMap = (d.get("statusByStudentId") as? Map<String, Any>)?.mapValues { it.value.toString() } ?: emptyMap()
                AttendanceRecord(
                    id = d.id,
                    dateKey = dateKey,
                    className = d.getString("className").orEmpty(),
                    statusByStudentId = rawMap,
                    updatedAt = d.getLong("updatedAt") ?: 0L
                )
            }
            val merged = (remote + local).associateBy { it.id }.values.sortedByDescending { it.dateKey }
            writeJsonList(KEY_ATTENDANCE, merged.map { it.toJson() })
            merged
        } catch (_: Exception) {
            local
        }
    }

    suspend fun saveAttendance(record: AttendanceRecord): Boolean = withContext(Dispatchers.IO) {
        val current = readJsonList(KEY_ATTENDANCE).map(AttendanceRecord::fromJson).toMutableList()
        current.removeAll { it.id == record.id }
        current.add(0, record)
        writeJsonList(KEY_ATTENDANCE, current.map { it.toJson() })
        val uid = currentUid() ?: return@withContext false
        val db = firestore ?: return@withContext false
        try {
            db.collection("teacher_attendance").document(docId(record.id)).set(
                mapOf(
                    "ownerUid" to uid,
                    "dateKey" to record.dateKey,
                    "className" to record.className.take(80),
                    "statusByStudentId" to record.statusByStudentId,
                    "updatedAt" to record.updatedAt
                )
            ).await()
            true
        } catch (_: Exception) {
            false
        }
    }

    // -------- Schedules --------
    suspend fun loadSchedules(): List<ClassScheduleItem> = withContext(Dispatchers.IO) {
        val local = readJsonList(KEY_SCHEDULES).map(ClassScheduleItem::fromJson)
        val uid = currentUid() ?: return@withContext local
        val db = firestore ?: return@withContext local
        try {
            val snap = db.collection("teacher_schedules").whereEqualTo("ownerUid", uid).get().await()
            val remote = snap.documents.mapNotNull { d ->
                val subj = d.getString("subject") ?: return@mapNotNull null
                ClassScheduleItem(
                    id = d.id,
                    dayOfWeek = d.getString("dayOfWeek") ?: "Monday",
                    timeLabel = d.getString("timeLabel").orEmpty(),
                    className = d.getString("className").orEmpty(),
                    subject = subj,
                    room = d.getString("room").orEmpty(),
                    updatedAt = d.getLong("updatedAt") ?: 0L
                )
            }
            val merged = (remote + local).associateBy { it.id }.values.toList()
            writeJsonList(KEY_SCHEDULES, merged.map { it.toJson() })
            merged
        } catch (_: Exception) {
            local
        }
    }

    suspend fun saveSchedule(item: ClassScheduleItem): Boolean = withContext(Dispatchers.IO) {
        val current = readJsonList(KEY_SCHEDULES).map(ClassScheduleItem::fromJson).toMutableList()
        current.removeAll { it.id == item.id }
        current.add(item)
        writeJsonList(KEY_SCHEDULES, current.map { it.toJson() })
        val uid = currentUid() ?: return@withContext false
        val db = firestore ?: return@withContext false
        try {
            db.collection("teacher_schedules").document(docId(item.id)).set(
                mapOf(
                    "ownerUid" to uid,
                    "dayOfWeek" to item.dayOfWeek,
                    "timeLabel" to item.timeLabel,
                    "className" to item.className.take(80),
                    "subject" to item.subject.take(100),
                    "room" to item.room.take(40),
                    "updatedAt" to item.updatedAt
                )
            ).await()
            true
        } catch (_: Exception) {
            false
        }
    }

    suspend fun deleteSchedule(id: String) = withContext(Dispatchers.IO) {
        val current = readJsonList(KEY_SCHEDULES).map(ClassScheduleItem::fromJson).filterNot { it.id == id }
        writeJsonList(KEY_SCHEDULES, current.map { it.toJson() })
        try {
            if (isSignedIn()) firestore?.collection("teacher_schedules")?.document(docId(id))?.delete()?.await()
        } catch (_: Exception) {}
    }

    // -------- Homework Records --------
    suspend fun loadHomework(): List<HomeworkRecord> = withContext(Dispatchers.IO) {
        val local = readJsonList(KEY_HOMEWORK).map(HomeworkRecord::fromJson)
        val uid = currentUid() ?: return@withContext local.sortedByDescending { it.updatedAt }
        val db = firestore ?: return@withContext local
        try {
            val snap = db.collection("teacher_homework").whereEqualTo("ownerUid", uid).get().await()
            val remote = snap.documents.mapNotNull { d ->
                val title = d.getString("title") ?: return@mapNotNull null
                HomeworkRecord(
                    id = d.id,
                    title = title,
                    className = d.getString("className").orEmpty(),
                    subject = d.getString("subject").orEmpty(),
                    dueDate = d.getString("dueDate").orEmpty(),
                    details = d.getString("details").orEmpty(),
                    updatedAt = d.getLong("updatedAt") ?: 0L
                )
            }
            val merged = (remote + local).associateBy { it.id }.values.sortedByDescending { it.updatedAt }
            writeJsonList(KEY_HOMEWORK, merged.map { it.toJson() })
            merged
        } catch (_: Exception) {
            local
        }
    }

    suspend fun saveHomework(item: HomeworkRecord): Boolean = withContext(Dispatchers.IO) {
        val current = readJsonList(KEY_HOMEWORK).map(HomeworkRecord::fromJson).toMutableList()
        current.removeAll { it.id == item.id }
        current.add(0, item)
        writeJsonList(KEY_HOMEWORK, current.map { it.toJson() })
        val uid = currentUid() ?: return@withContext false
        val db = firestore ?: return@withContext false
        try {
            db.collection("teacher_homework").document(docId(item.id)).set(
                mapOf(
                    "ownerUid" to uid,
                    "title" to item.title.take(200),
                    "className" to item.className.take(80),
                    "subject" to item.subject.take(100),
                    "dueDate" to item.dueDate.take(40),
                    "details" to item.details.take(20000),
                    "updatedAt" to item.updatedAt
                )
            ).await()
            true
        } catch (_: Exception) {
            false
        }
    }

    suspend fun deleteHomework(id: String) = withContext(Dispatchers.IO) {
        val current = readJsonList(KEY_HOMEWORK).map(HomeworkRecord::fromJson).filterNot { it.id == id }
        writeJsonList(KEY_HOMEWORK, current.map { it.toJson() })
        try {
            if (isSignedIn()) firestore?.collection("teacher_homework")?.document(docId(id))?.delete()?.await()
        } catch (_: Exception) {}
    }

    // -------- Results / Marksheets --------
    suspend fun loadResults(): List<StudentResultRecord> = withContext(Dispatchers.IO) {
        val local = readJsonList(KEY_RESULTS).map(StudentResultRecord::fromJson)
        val uid = currentUid() ?: return@withContext local.sortedByDescending { it.updatedAt }
        val db = firestore ?: return@withContext local
        try {
            val snap = db.collection("teacher_results").whereEqualTo("ownerUid", uid).get().await()
            val remote = snap.documents.mapNotNull { d ->
                val raw = d.getString("jsonPayload") ?: return@mapNotNull null
                try { StudentResultRecord.fromJson(JSONObject(raw)) } catch (_: Exception) { null }
            }
            val merged = (remote + local).associateBy { it.id }.values.sortedByDescending { it.updatedAt }
            writeJsonList(KEY_RESULTS, merged.map { it.toJson() })
            merged
        } catch (_: Exception) {
            local
        }
    }

    suspend fun saveResult(record: StudentResultRecord): Boolean = withContext(Dispatchers.IO) {
        val current = readJsonList(KEY_RESULTS).map(StudentResultRecord::fromJson).toMutableList()
        current.removeAll { it.id == record.id }
        current.add(0, record)
        writeJsonList(KEY_RESULTS, current.map { it.toJson() })
        val uid = currentUid() ?: return@withContext false
        val db = firestore ?: return@withContext false
        try {
            db.collection("teacher_results").document(docId(record.id)).set(
                mapOf(
                    "ownerUid" to uid,
                    "studentName" to record.studentName.take(140),
                    "className" to record.className.take(80),
                    "jsonPayload" to record.toJson().toString(),
                    "updatedAt" to record.updatedAt
                )
            ).await()
            true
        } catch (_: Exception) {
            false
        }
    }

    suspend fun deleteResult(id: String) = withContext(Dispatchers.IO) {
        val current = readJsonList(KEY_RESULTS).map(StudentResultRecord::fromJson).filterNot { it.id == id }
        writeJsonList(KEY_RESULTS, current.map { it.toJson() })
        try {
            if (isSignedIn()) firestore?.collection("teacher_results")?.document(docId(id))?.delete()?.await()
        } catch (_: Exception) {}
    }

    // -------- Answer Sheet Evaluations --------
    suspend fun loadEvaluations(): List<AnswerSheetEvaluation> = withContext(Dispatchers.IO) {
        val local = readJsonList(KEY_EVALUATIONS).map(AnswerSheetEvaluation::fromJson)
        val uid = currentUid() ?: return@withContext local.sortedByDescending { it.updatedAt }
        val db = firestore ?: return@withContext local
        try {
            val snap = db.collection("teacher_evaluations").whereEqualTo("ownerUid", uid).get().await()
            val remote = snap.documents.mapNotNull { d ->
                val raw = d.getString("jsonPayload") ?: return@mapNotNull null
                try { AnswerSheetEvaluation.fromJson(JSONObject(raw)) } catch (_: Exception) { null }
            }
            val merged = (remote + local).associateBy { it.id }.values.sortedByDescending { it.updatedAt }
            writeJsonList(KEY_EVALUATIONS, merged.map { it.toJson() })
            merged
        } catch (_: Exception) {
            local
        }
    }

    suspend fun saveEvaluation(eval: AnswerSheetEvaluation): Boolean = withContext(Dispatchers.IO) {
        val current = readJsonList(KEY_EVALUATIONS).map(AnswerSheetEvaluation::fromJson).toMutableList()
        current.removeAll { it.id == eval.id }
        current.add(0, eval)
        writeJsonList(KEY_EVALUATIONS, current.map { it.toJson() })
        val uid = currentUid() ?: return@withContext false
        val db = firestore ?: return@withContext false
        try {
            db.collection("teacher_evaluations").document(docId(eval.id)).set(
                mapOf(
                    "ownerUid" to uid,
                    "studentName" to eval.studentName.take(140),
                    "teacherApproved" to eval.teacherApproved,
                    "jsonPayload" to eval.toJson().toString(),
                    "updatedAt" to eval.updatedAt
                )
            ).await()
            true
        } catch (_: Exception) {
            false
        }
    }

    suspend fun uploadTeacherSheetBytes(bytes: ByteArray, fileName: String, contentType: String): String? =
        withContext(Dispatchers.IO) {
            val uid = currentUid() ?: return@withContext null
            val st = storage ?: return@withContext null
            try {
                val safeName = docId(fileName.substringBeforeLast('.')) + "_" + System.currentTimeMillis() +
                    (if (contentType == "application/pdf") ".pdf" else ".jpg")
                val ref = st.reference.child("teacher_sheets/$uid/$safeName")
                val meta = com.google.firebase.storage.StorageMetadata.Builder()
                    .setContentType(contentType)
                    .build()
                ref.putBytes(bytes, meta).await()
                ref.downloadUrl.await().toString()
            } catch (e: Exception) {
                Log.w(TAG, "uploadTeacherSheetBytes skipped: ${e.message}")
                null
            }
        }

    // -------- Training Progress --------
    suspend fun loadTrainingProgress(): Map<String, TrainingCourseProgress> = withContext(Dispatchers.IO) {
        val map = mutableMapOf<String, TrainingCourseProgress>()
        readJsonList(KEY_TRAINING).forEach { o ->
            val cid = o.optString("courseId")
            if (cid.isNotBlank()) {
                val lessons = mutableSetOf<String>()
                val arr = o.optJSONArray("completedLessons") ?: JSONArray()
                for (i in 0 until arr.length()) lessons.add(arr.optString(i))
                map[cid] = TrainingCourseProgress(
                    courseId = cid,
                    completedLessonIds = lessons,
                    quizPassed = o.optBoolean("quizPassed", false),
                    quizScore = o.optInt("quizScore", 0),
                    updatedAt = o.optLong("updatedAt", 0L)
                )
            }
        }
        val uid = currentUid() ?: return@withContext map
        val db = firestore ?: return@withContext map
        try {
            val snap = db.collection("teacher_training_progress").whereEqualTo("ownerUid", uid).get().await()
            snap.documents.forEach { d ->
                val cid = d.getString("courseId") ?: return@forEach
                @Suppress("UNCHECKED_CAST")
                val lessons = (d.get("completedLessons") as? List<String>)?.toSet() ?: emptySet()
                val remote = TrainingCourseProgress(
                    courseId = cid,
                    completedLessonIds = lessons,
                    quizPassed = d.getBoolean("quizPassed") ?: false,
                    quizScore = (d.getLong("quizScore") ?: 0L).toInt(),
                    updatedAt = d.getLong("updatedAt") ?: 0L
                )
                val local = map[cid]
                if (local == null || remote.updatedAt >= local.updatedAt) {
                    map[cid] = remote
                }
            }
            persistTrainingLocal(map)
        } catch (_: Exception) {}
        map
    }

    private fun persistTrainingLocal(map: Map<String, TrainingCourseProgress>) {
        val list = map.values.map { p ->
            JSONObject().apply {
                put("courseId", p.courseId)
                put("completedLessons", JSONArray(p.completedLessonIds.toList()))
                put("quizPassed", p.quizPassed)
                put("quizScore", p.quizScore)
                put("updatedAt", p.updatedAt)
            }
        }
        writeJsonList(KEY_TRAINING, list)
    }

    suspend fun saveTrainingProgress(progress: TrainingCourseProgress) = withContext(Dispatchers.IO) {
        val current = loadTrainingProgress().toMutableMap()
        current[progress.courseId] = progress
        persistTrainingLocal(current)
        val uid = currentUid() ?: return@withContext
        val db = firestore ?: return@withContext
        try {
            db.collection("teacher_training_progress").document(docId("${uid}_${progress.courseId}")).set(
                mapOf(
                    "ownerUid" to uid,
                    "courseId" to progress.courseId,
                    "completedLessons" to progress.completedLessonIds.toList(),
                    "quizPassed" to progress.quizPassed,
                    "quizScore" to progress.quizScore,
                    "updatedAt" to progress.updatedAt
                )
            ).await()
        } catch (_: Exception) {}
    }

    companion object {
        private const val TAG = "TeacherStudioRepo"
        private const val PREFS_NAME = "smart_sindh_teacher_studio_cache"
        private const val KEY_LANG = "studio_lang"
        private const val KEY_HISTORY = "history_json"
        private const val KEY_FAVORITES = "favorites_json"
        private const val KEY_STUDENTS = "students_json"
        private const val KEY_ATTENDANCE = "attendance_json"
        private const val KEY_SCHEDULES = "schedules_json"
        private const val KEY_HOMEWORK = "homework_json"
        private const val KEY_RESULTS = "results_json"
        private const val KEY_EVALUATIONS = "evaluations_json"
        private const val KEY_TRAINING = "training_json"
    }
}
