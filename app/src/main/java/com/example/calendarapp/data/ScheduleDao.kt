package com.example.calendarapp.data  // 必须是这个包名

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ScheduleDao {
    // 插入一条日程
    @Insert
    suspend fun insertSchedule(schedule: Schedule)

    // 更新日程
    @Update
    suspend fun updateSchedule(schedule: Schedule)

    // 删除日程
    @Delete
    suspend fun deleteSchedule(schedule: Schedule)

    // 根据日期查询当天所有日程（date 为精确到天的时间戳）
    @Query("SELECT * FROM schedule WHERE date = :targetDate ORDER BY startTime ASC")
    fun getSchedulesByDate(targetDate: Long): Flow<List<Schedule>>

    // 查询所有日程（用于测试，可选）
    @Query("SELECT * FROM schedule ORDER BY date ASC, startTime ASC")
    fun getAllSchedules(): Flow<List<Schedule>>
}