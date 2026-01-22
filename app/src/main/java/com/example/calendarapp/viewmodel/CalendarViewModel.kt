package com.example.calendarapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.calendarapp.data.AppDatabase
import com.example.calendarapp.data.Schedule
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Calendar

class CalendarViewModel(private val database: AppDatabase) : ViewModel() {
    // 当前选中的日期（时间戳，精确到天）
    private val _selectedDate = MutableStateFlow(getCurrentDateTimestamp())
    val selectedDate: StateFlow<Long> = _selectedDate.asStateFlow()

    // 当前选中日期的日程列表
    private val _schedules = MutableStateFlow<List<Schedule>>(emptyList())
    val schedules: StateFlow<List<Schedule>> = _schedules.asStateFlow()

    init {
        // 监听选中日期变化，自动加载对应日程
        viewModelScope.launch {
            selectedDate.collect { date ->
                database.scheduleDao().getSchedulesByDate(date).collect { list ->
                    _schedules.value = list
                }
            }
        }
    }

    // 更新选中日期
    fun updateSelectedDate(timestamp: Long) {
        _selectedDate.value = timestamp
    }

    // 添加日程
    fun addSchedule(schedule: Schedule) {
        viewModelScope.launch {
            database.scheduleDao().insertSchedule(schedule)
        }
    }

    // 更新日程
    fun updateSchedule(schedule: Schedule) {
        viewModelScope.launch {
            database.scheduleDao().updateSchedule(schedule)
        }
    }

    // 删除日程
    fun deleteSchedule(schedule: Schedule) {
        viewModelScope.launch {
            database.scheduleDao().deleteSchedule(schedule)
        }
    }

    // 工具方法：获取当前日期的时间戳（精确到天，清除时分秒）
    private fun getCurrentDateTimestamp(): Long {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        return calendar.timeInMillis
    }

    // 工具方法：将时间戳转换为 Calendar 对象
    fun timestampToCalendar(timestamp: Long): Calendar {
        val calendar = Calendar.getInstance()
        calendar.timeInMillis = timestamp
        return calendar
    }

    // 工具方法：计算指定月份的天数
    fun getDaysInMonth(year: Int, month: Int): Int {
        val calendar = Calendar.getInstance()
        calendar.set(year, month, 1)
        return calendar.getActualMaximum(Calendar.DAY_OF_MONTH)
    }

    // 工具方法：获取指定月份第一天是星期几（1=周日，2=周一，...，7=周六）
    fun getFirstDayOfWeek(year: Int, month: Int): Int {
        val calendar = Calendar.getInstance()
        calendar.set(year, month, 1)
        return calendar.get(Calendar.DAY_OF_WEEK)
    }
}