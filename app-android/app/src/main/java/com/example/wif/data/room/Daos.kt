package com.example.wif.data.room

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Upsert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
internal interface UserDao {
    @Query("SELECT * FROM users ORDER BY position")
    suspend fun readUsers(): List<UserEntity>

    @Upsert
    suspend fun saveUsers(values: List<UserEntity>)

    @Query("DELETE FROM users WHERE id NOT IN (:ids)")
    suspend fun removeMissingUsers(ids: List<String>)

    @Query("SELECT * FROM user_courses ORDER BY position")
    suspend fun readUserCourses(): List<UserCourseEntity>

    @Insert
    suspend fun insertUserCourses(values: List<UserCourseEntity>)

    @Query("DELETE FROM user_courses")
    suspend fun clearUserCourses()

    @Query("SELECT * FROM user_classes ORDER BY position")
    suspend fun readUserClasses(): List<UserClassEntity>

    @Insert
    suspend fun insertUserClasses(values: List<UserClassEntity>)

    @Query("DELETE FROM user_classes")
    suspend fun clearUserClasses()

    @Query("SELECT * FROM credentials ORDER BY position")
    suspend fun readCredentials(): List<CredentialEntity>

    @Insert
    suspend fun insertCredentials(values: List<CredentialEntity>)

    @Query("DELETE FROM credentials")
    suspend fun clearCredentials()
}

@Dao
internal interface TurmaDao {
    @Query("SELECT * FROM classes ORDER BY position")
    suspend fun readClasses(): List<ClassEntity>

    @Upsert
    suspend fun saveClasses(values: List<ClassEntity>)

    @Query("DELETE FROM classes WHERE id NOT IN (:ids)")
    suspend fun removeMissingClasses(ids: List<String>)
}

@Dao
internal interface NoticeDao {
    @Query("SELECT * FROM notices ORDER BY position")
    suspend fun readNotices(): List<NoticeEntity>

    @Upsert
    suspend fun saveNotices(values: List<NoticeEntity>)

    @Query("DELETE FROM notices WHERE id NOT IN (:ids)")
    suspend fun removeMissingNotices(ids: List<String>)

    @Query("SELECT * FROM notice_targets ORDER BY position")
    suspend fun readNoticeTargets(): List<NoticeTargetEntity>

    @Insert
    suspend fun insertNoticeTargets(values: List<NoticeTargetEntity>)

    @Query("DELETE FROM notice_targets")
    suspend fun clearNoticeTargets()

    @Query("SELECT * FROM notice_reads")
    suspend fun readNoticeReads(): List<NoticeReadEntity>

    @Insert
    suspend fun insertNoticeReads(values: List<NoticeReadEntity>)

    @Query("DELETE FROM notice_reads")
    suspend fun clearNoticeReads()
}

@Dao
internal interface AuditDao {
    @Query("SELECT * FROM membership_changes ORDER BY position")
    suspend fun readMembershipChanges(): List<MembershipEntity>

    @Insert
    suspend fun insertMembershipChanges(values: List<MembershipEntity>)

    @Query("DELETE FROM membership_changes")
    suspend fun clearMembershipChanges()
}

@Dao
internal interface StorageDao {
    @Query("SELECT revision FROM storage_state WHERE id = 1")
    fun observeRevision(): Flow<Long?>

    @Query("SELECT * FROM storage_state WHERE id = 1")
    suspend fun state(): StorageStateEntity?

    @Upsert
    suspend fun saveState(value: StorageStateEntity)
}
