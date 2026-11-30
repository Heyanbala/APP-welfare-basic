package com.welfare.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.welfare.app.data.dao.AssignmentDao
import com.welfare.app.data.dao.CategoryDao
import com.welfare.app.data.dao.RequestDao
import com.welfare.app.data.dao.ReviewerDecisionDao
import com.welfare.app.data.dao.StatusHistoryDao
import com.welfare.app.data.dao.UserDao
import com.welfare.app.data.dao.VisitRecordDao
import com.welfare.app.data.local.entity.AssignmentEntity
import com.welfare.app.data.local.entity.CategoryEntity
import com.welfare.app.data.local.entity.RequestEntity
import com.welfare.app.data.local.entity.ReviewerDecisionEntity
import com.welfare.app.data.local.entity.StatusHistoryEntity
import com.welfare.app.data.local.entity.UserEntity
import com.welfare.app.data.local.entity.VisitRecordEntity

/**
 * Room database. Keeping migrations destructive for the student project — a real release
 * would supply Migration objects between version bumps.
 */
@Database(
    entities = [
        UserEntity::class, CategoryEntity::class, RequestEntity::class,
        AssignmentEntity::class, StatusHistoryEntity::class,
        VisitRecordEntity::class, ReviewerDecisionEntity::class
    ],
    version = 1,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun categoryDao(): CategoryDao
    abstract fun requestDao(): RequestDao
    abstract fun assignmentDao(): AssignmentDao
    abstract fun statusHistoryDao(): StatusHistoryDao
    abstract fun visitRecordDao(): VisitRecordDao
    abstract fun reviewerDecisionDao(): ReviewerDecisionDao

    companion object {
        fun build(context: Context): AppDatabase = Room
            .databaseBuilder(context.applicationContext, AppDatabase::class.java, "welfare.db")
            .fallbackToDestructiveMigration()
            .build()
    }
}
