package com.example.calendarapp.data  // 必须是这个包名

import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import android.content.Context

// 数据库版本号：1（后续升级需修改），entities 包含所有实体类
@Database(entities = [Schedule::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    // 提供 Dao 实例
    abstract fun scheduleDao(): ScheduleDao

    companion object {
        // 单例模式（避免重复创建数据库实例）
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext, // 应用上下文（避免内存泄漏）
                    AppDatabase::class.java,
                    "calendar_database" // 数据库文件名
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}