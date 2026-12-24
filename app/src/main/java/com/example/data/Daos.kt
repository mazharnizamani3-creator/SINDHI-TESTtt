package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface QuestionDao {
    @Query("SELECT * FROM questions ORDER BY id ASC")
    fun getAllQuestions(): Flow<List<QuestionEntity>>

    @Query("SELECT COUNT(*) FROM questions")
    suspend fun getQuestionCount(): Int

    @Query("SELECT * FROM questions WHERE subjectId = :subjectId ORDER BY id ASC")
    suspend fun getQuestionsBySubject(subjectId: String): List<QuestionEntity>

    @Query("SELECT * FROM questions WHERE categoryId = :categoryId ORDER BY id ASC")
    suspend fun getQuestionsByCategory(categoryId: String): List<QuestionEntity>

    @Query("SELECT * FROM questions WHERE isPastPaper = 1 ORDER BY pastPaperYear DESC, id ASC")
    suspend fun getPastPaperQuestions(): List<QuestionEntity>

    @Query("SELECT * FROM questions WHERE isBookmarked = 1 ORDER BY id ASC")
    fun observeBookmarkedQuestions(): Flow<List<QuestionEntity>>

    @Query("SELECT * FROM questions WHERE isBookmarked = 1 ORDER BY id ASC")
    suspend fun getBookmarkedQuestions(): List<QuestionEntity>

    @Query("SELECT * FROM questions ORDER BY id ASC")
    suspend fun getAllQuestionsOnce(): List<QuestionEntity>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertQuestions(questions: List<QuestionEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuestion(question: QuestionEntity)

    @Query("SELECT COALESCE(MAX(id), 0) FROM questions")
    suspend fun getMaxQuestionId(): Int

    @Query("UPDATE questions SET isBookmarked = :bookmarked WHERE id = :questionId")
    suspend fun setBookmarked(questionId: Int, bookmarked: Boolean)

    @Query("DELETE FROM questions WHERE id BETWEEN 1 AND 48")
    suspend fun deleteLegacySampleQuestions()

    @Query("DELETE FROM questions WHERE id >= 50000")
    suspend fun deleteSyncedQuizQuestions()
}

@Dao
interface LectureDao {
    @Query("SELECT * FROM lectures ORDER BY id ASC")
    fun observeAllLectures(): Flow<List<LectureEntity>>

    @Query("SELECT * FROM lectures ORDER BY id ASC")
    suspend fun getAllLecturesOnce(): List<LectureEntity>

    @Query("SELECT COUNT(*) FROM lectures")
    suspend fun getLectureCount(): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertLectures(lectures: List<LectureEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLecture(lecture: LectureEntity): Long

    @Query("UPDATE lectures SET isWatched = :watched WHERE id = :lectureId")
    suspend fun setWatched(lectureId: Int, watched: Boolean)

    @Query("DELETE FROM lectures WHERE id = :lectureId")
    suspend fun deleteLecture(lectureId: Int)
}

@Dao
interface TestAttemptDao {
    @Query("SELECT * FROM test_attempts ORDER BY timestamp DESC")
    fun observeAllAttempts(): Flow<List<TestAttemptEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAttempt(attempt: TestAttemptEntity): Long

    @Query("DELETE FROM test_attempts")
    suspend fun clearAllAttempts()
}

@Dao
interface UserDao {
    @Query("SELECT * FROM local_users WHERE id = :id LIMIT 1")
    fun observeUserById(id: Int): Flow<LocalUserEntity?>

    @Query("SELECT * FROM local_users WHERE id = :id LIMIT 1")
    suspend fun getUserById(id: Int): LocalUserEntity?

    @Query("SELECT * FROM local_users WHERE LOWER(phoneOrEmail) = LOWER(:identifier) LIMIT 1")
    suspend fun findByIdentifier(identifier: String): LocalUserEntity?

    @Query("SELECT COUNT(*) FROM local_users")
    fun observeUserCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM local_users")
    suspend fun getUserCount(): Int

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertUser(user: LocalUserEntity): Long

    @Query("UPDATE local_users SET passwordHash = :newHash, salt = :newSalt WHERE id = :userId")
    suspend fun updatePassword(userId: Int, newHash: String, newSalt: String)

    @Query("UPDATE local_users SET emailVerified = :verified WHERE id = :userId")
    suspend fun setEmailVerified(userId: Int, verified: Boolean)

    @Query("UPDATE local_users SET role = :role WHERE id = :userId")
    suspend fun setUserRole(userId: Int, role: String)
}

@Dao
interface ScienceNoteDao {
    @Query("SELECT * FROM science_notes ORDER BY categoryId ASC, chapterNumber ASC")
    fun observeAllNotes(): Flow<List<ScienceNoteEntity>>

    @Query("SELECT * FROM science_notes ORDER BY categoryId ASC, chapterNumber ASC")
    suspend fun getAllNotesOnce(): List<ScienceNoteEntity>

    @Query("SELECT COUNT(*) FROM science_notes")
    suspend fun getNotesCount(): Int

    @Query("SELECT COALESCE(MAX(id), 0) FROM science_notes")
    suspend fun getMaxNoteId(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotes(notes: List<ScienceNoteEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNote(note: ScienceNoteEntity)

    @Query("DELETE FROM science_notes WHERE id = :id")
    suspend fun deleteNote(id: Int)

    @Query("DELETE FROM science_notes WHERE id < :minProtectedId")
    suspend fun deleteNotesBelowId(minProtectedId: Int = 1000)
}

@Dao
interface TextbookLinkDao {
    @Query("SELECT * FROM textbook_links ORDER BY grade ASC, id ASC")
    fun observeAllBooks(): Flow<List<TextbookLinkEntity>>

    @Query("SELECT COUNT(*) FROM textbook_links")
    suspend fun getBookCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBooks(books: List<TextbookLinkEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBook(book: TextbookLinkEntity): Long

    @Query("DELETE FROM textbook_links WHERE id = :id")
    suspend fun deleteBook(id: Int)
}

@Dao
interface AnnouncementDao {
    @Query("SELECT * FROM announcements ORDER BY createdAt DESC, id DESC")
    fun observeAllAnnouncements(): Flow<List<AnnouncementEntity>>

    @Query("SELECT * FROM announcements WHERE isActive = 1 ORDER BY createdAt DESC, id DESC")
    fun observeActiveAnnouncements(): Flow<List<AnnouncementEntity>>

    @Query("SELECT COUNT(*) FROM announcements")
    suspend fun getAnnouncementCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAnnouncements(items: List<AnnouncementEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAnnouncement(item: AnnouncementEntity): Long

    @Query("UPDATE announcements SET isActive = :active WHERE id = :id")
    suspend fun setActive(id: Int, active: Boolean)

    @Query("DELETE FROM announcements WHERE id = :id")
    suspend fun deleteAnnouncement(id: Int)
}
