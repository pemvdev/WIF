package com.example.wif.data.room

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(
    entities = [UserEntity::class, ClassEntity::class, UserCourseEntity::class, UserClassEntity::class, NoticeEntity::class, NoticeTargetEntity::class, NoticeReadEntity::class, CredentialEntity::class, MembershipEntity::class, StorageStateEntity::class],
    version = 1,
    exportSchema = true
)
@TypeConverters(RoomConverters::class)
internal abstract class WifRoomDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun turmaDao(): TurmaDao
    abstract fun noticeDao(): NoticeDao
    abstract fun auditDao(): AuditDao
    abstract fun storageDao(): StorageDao

    companion object {
        fun open(context: Context): WifRoomDatabase = Room.databaseBuilder(
            context.applicationContext,
            WifRoomDatabase::class.java,
            "warnif.db"
        ).build()
    }
}
