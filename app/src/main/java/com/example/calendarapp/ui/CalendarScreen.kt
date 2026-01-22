package com.example.calendarapp.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.calendarapp.data.Schedule
import com.example.calendarapp.viewmodel.CalendarViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Composable
fun CalendarScreen(viewModel: CalendarViewModel) {
    val selectedDate by viewModel.selectedDate.collectAsState()
    val schedules by viewModel.schedules.collectAsState()
    var isScheduleDialogShow by remember { mutableStateOf(false) }
    var editSchedule by remember { mutableStateOf<Schedule?>(null) }

    val selectedCalendar = viewModel.timestampToCalendar(selectedDate)
    val currentYear = selectedCalendar.get(Calendar.YEAR)
    val currentMonth = selectedCalendar.get(Calendar.MONTH)

    Column(modifier = Modifier.fillMaxSize()) {
        // 顶部导航栏
        CalendarTopBar(
            year = currentYear,
            month = currentMonth + 1,
            onPrevMonth = {
                val prevCalendar = Calendar.getInstance()
                prevCalendar.set(currentYear, currentMonth, 1)
                prevCalendar.add(Calendar.MONTH, -1)
                viewModel.updateSelectedDate(getDateWithoutTime(prevCalendar.timeInMillis))
            },
            onNextMonth = {
                val nextCalendar = Calendar.getInstance()
                nextCalendar.set(currentYear, currentMonth, 1)
                nextCalendar.add(Calendar.MONTH, 1)
                viewModel.updateSelectedDate(getDateWithoutTime(nextCalendar.timeInMillis))
            }
        )

        // 星期标题行
        WeekTitleRow()

        // 月视图日期网格
        MonthDateGrid(
            year = currentYear,
            month = currentMonth,
            selectedDate = selectedDate,
            onDateClick = { dateTimestamp ->
                viewModel.updateSelectedDate(dateTimestamp)
            }
        )

        // 添加日程按钮
        Button(
            onClick = {
                editSchedule = null
                isScheduleDialogShow = true
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text("添加日程")
        }

        // 当日日程列表
        if (schedules.isNotEmpty()) {
            Text(
                text = "当日日程（${formatDate(selectedDate)}）",
                modifier = Modifier.padding(start = 16.dp, top = 8.dp),
                fontSize = 16.sp,
                color = Color.DarkGray
            )
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight()
            ) {
                items(schedules) { schedule ->
                    ScheduleItem(
                        schedule = schedule,
                        onEdit = {
                            editSchedule = schedule
                            isScheduleDialogShow = true
                        },
                        onDelete = {
                            viewModel.deleteSchedule(schedule)
                        }
                    )
                }
            }
        } else {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Text(text = "暂无日程，点击添加按钮创建", color = Color.Gray)
            }
        }
    }

    // 添加/编辑日程对话框
    if (isScheduleDialogShow) {
        ScheduleDialog(
            isShow = isScheduleDialogShow,
            selectedDate = selectedDate,
            onDismiss = { isScheduleDialogShow = false },
            onSave = { schedule ->
                if (editSchedule == null) {
                    viewModel.addSchedule(schedule)
                } else {
                    viewModel.updateSchedule(schedule)
                }
            },
            editSchedule = editSchedule
        )
    }
}

@Composable
private fun CalendarTopBar(year: Int, month: Int, onPrevMonth: () -> Unit, onNextMonth: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Button(onClick = onPrevMonth) {
            Text("上一月")
        }
        Text(
            text = "$year 年 $month 月",
            fontSize = 18.sp,
            textAlign = TextAlign.Center
        )
        Button(onClick = onNextMonth) {
            Text("下一月")
        }
    }
}

@Composable
private fun WeekTitleRow() {
    val weekTitles = listOf("周日", "周一", "周二", "周三", "周四", "周五", "周六")
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        weekTitles.forEach { title ->
            Text(
                text = title,
                modifier = Modifier.padding(8.dp),
                textAlign = TextAlign.Center,
                fontSize = 14.sp,
                color = Color.Gray
            )
        }
    }
}

@Composable
private fun MonthDateGrid(year: Int, month: Int, selectedDate: Long, onDateClick: (Long) -> Unit) {
    val calendar = Calendar.getInstance()
    calendar.set(year, month, 1)
    val daysInMonth = calendar.getActualMaximum(Calendar.DAY_OF_MONTH)
    val firstDayOfWeek = calendar.get(Calendar.DAY_OF_WEEK) - 1

    Column(modifier = Modifier.fillMaxWidth()) {
        val rows = 6
        val cellSize = 40.dp

        for (row in 0 until rows) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                for (col in 0 until 7) {
                    val cellIndex = row * 7 + col
                    val dayOfMonth = if (cellIndex >= firstDayOfWeek && cellIndex < firstDayOfWeek + daysInMonth) {
                        cellIndex - firstDayOfWeek + 1
                    } else {
                        0
                    }

                    Box(
                        modifier = Modifier
                            .size(cellSize)
                            .padding(4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        val isSelected = dayOfMonth != 0 &&
                                getDateWithoutTime(getDateTimestamp(year, month, dayOfMonth)) == selectedDate
                        val isCurrentMonth = dayOfMonth != 0

                        Card(
                            onClick = {
                                if (dayOfMonth != 0) {
                                    onDateClick(getDateWithoutTime(getDateTimestamp(year, month, dayOfMonth)))
                                }
                            },
                            modifier = Modifier.fillMaxSize(),
                            colors = CardDefaults.cardColors(
                                containerColor = when {
                                    isSelected -> Color(0xFF6200EE)
                                    else -> Color.Transparent
                                }
                            ),
                            elevation = CardDefaults.cardElevation(if (isSelected) 4.dp else 0.dp)
                        ) {
                            Text(
                                text = if (dayOfMonth != 0) dayOfMonth.toString() else "",
                                color = when {
                                    isSelected -> Color.White
                                    isCurrentMonth -> Color.Black
                                    else -> Color.LightGray
                                },
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ScheduleItem(schedule: Schedule, onEdit: () -> Unit, onDelete: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = schedule.title, fontSize = 16.sp, color = Color.Black)
            Row(modifier = Modifier.padding(vertical = 8.dp)) {
                Text(
                    text = formatTime(schedule.startTime),
                    fontSize = 14.sp,
                    color = Color.Gray
                )
                Text(text = " - ", fontSize = 14.sp, color = Color.Gray)
                Text(
                    text = formatTime(schedule.endTime),
                    fontSize = 14.sp,
                    color = Color.Gray
                )
            }
            if (schedule.content.isNotBlank()) {
                Text(
                    text = schedule.content,
                    fontSize = 14.sp,
                    color = Color.DarkGray,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onEdit,
                    modifier = Modifier.padding(end = 8.dp)
                ) {
                    Text("编辑")
                }
                Button(
                    onClick = onDelete,
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
                ) {
                    Text("删除")
                }
            }
        }
    }
}

// 工具方法：获取指定日期的时间戳（精确到天）
private fun getDateTimestamp(year: Int, month: Int, day: Int): Long {
    val calendar = Calendar.getInstance()
    calendar.set(year, month, day)
    return calendar.timeInMillis
}

// 工具方法：清除时间戳的时分秒（精确到天）
private fun getDateWithoutTime(timestamp: Long): Long {
    val calendar = Calendar.getInstance()
    calendar.timeInMillis = timestamp
    calendar.set(Calendar.HOUR_OF_DAY, 0)
    calendar.set(Calendar.MINUTE, 0)
    calendar.set(Calendar.SECOND, 0)
    calendar.set(Calendar.MILLISECOND, 0)
    return calendar.timeInMillis
}

// 工具方法：格式化日期（yyyy-MM-dd）
private fun formatDate(timestamp: Long): String {
    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    return sdf.format(timestamp)
}

// 工具方法：格式化时间（HH:mm）
private fun formatTime(timestamp: Long): String {
    val sdf = SimpleDateFormat("HH:mm", Locale.getDefault())
    return sdf.format(timestamp)
}