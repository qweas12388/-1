package com.example.calendarapp.data  // 必须是这个包名

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

// 数据库表名：schedule（默认用类名小写，可通过 tableName 指定）
@Entity(tableName = "schedule")
data class Schedule(
    @PrimaryKey(autoGenerate = true) val id: Long = 0, // 主键自增
    val title: String, // 日程标题
    val date: Long, // 日程日期（时间戳，精确到天）
    val startTime: Long, // 开始时间（时间戳，精确到分钟）
    val endTime: Long, // 结束时间（时间戳，精确到分钟）
    val content: String // 日程内容
)