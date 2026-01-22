package com.example.calendarapp.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.calendarapp.data.Schedule
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Composable
fun ScheduleDialog(
    isShow: Boolean,
    selectedDate: Long,
    onDismiss: () -> Unit,
    onSave: (Schedule) -> Unit,
    editSchedule: Schedule? = null // 编辑模式时传入已有日程
) {
    if (!isShow) return

    // 初始化输入状态（编辑模式填充已有数据，新增模式为空）
    var title by remember { mutableStateOf(editSchedule?.title ?: "") }
    var content by remember { mutableStateOf(editSchedule?.content ?: "") }
    var startTime by remember {
        mutableStateOf(
            editSchedule?.startTime?.let {
                formatTime(it)
            } ?: "09:00" // 默认开始时间
        )
    }
    var endTime by remember {
        mutableStateOf(
            editSchedule?.endTime?.let {
                formatTime(it)
            } ?: "10:00" // 默认结束时间
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (editSchedule == null) "添加日程" else "编辑日程") },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.padding(vertical = 8.dp)
            ) {
                // 日程标题
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("标题") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                // 开始时间
                OutlinedTextField(
                    value = startTime,
                    onValueChange = { if (isValidTimeFormat(it)) startTime = it },
                    label = { Text("开始时间（HH:MM）") },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    singleLine = true
                )

                // 结束时间
                OutlinedTextField(
                    value = endTime,
                    onValueChange = { if (isValidTimeFormat(it)) endTime = it },
                    label = { Text("结束时间（HH:MM）") },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    singleLine = true
                )

                // 日程内容
                OutlinedTextField(
                    value = content,
                    onValueChange = { content = it },
                    label = { Text("内容") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    // 验证输入
                    if (title.isBlank() || !isValidTimeFormat(startTime) || !isValidTimeFormat(endTime)) {
                        return@Button
                    }

                    // 转换时间格式（日期+时间 → 时间戳）
                    val startTimestamp = combineDateAndTime(selectedDate, startTime)
                    val endTimestamp = combineDateAndTime(selectedDate, endTime)

                    // 创建/更新日程对象
                    val schedule = editSchedule?.copy(
                        title = title,
                        content = content,
                        startTime = startTimestamp,
                        endTime = endTimestamp
                    ) ?: Schedule(
                        title = title,
                        date = selectedDate,
                        startTime = startTimestamp,
                        endTime = endTimestamp,
                        content = content
                    )

                    onSave(schedule)
                    onDismiss()
                }
            ) {
                Text("保存")
            }
        },
        dismissButton = {
            Button(onClick = onDismiss) {
                Text("取消")
            }
        }
    )
}

// 工具方法：验证时间格式（HH:MM）
private fun isValidTimeFormat(time: String): Boolean {
    val regex = Regex("^([01]\\d|2[0-3]):([0-5]\\d)$")
    return regex.matches(time)
}

// 工具方法：将时间戳转换为 HH:MM 格式
private fun formatTime(timestamp: Long): String {
    val sdf = SimpleDateFormat("HH:mm", Locale.getDefault())
    return sdf.format(timestamp)
}

// 工具方法：合并日期和时间为时间戳（date 是精确到天的时间戳）
private fun combineDateAndTime(date: Long, time: String): Long {
    val calendar = Calendar.getInstance()
    calendar.timeInMillis = date
    val (hour, minute) = time.split(":").map { it.toInt() }
    calendar.set(Calendar.HOUR_OF_DAY, hour)
    calendar.set(Calendar.MINUTE, minute)
    calendar.set(Calendar.SECOND, 0)
    calendar.set(Calendar.MILLISECOND, 0)
    return calendar.timeInMillis
}