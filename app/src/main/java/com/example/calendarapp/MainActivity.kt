package com.example.calendarapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.calendarapp.data.AppDatabase
import com.example.calendarapp.ui.CalendarScreen
import com.example.calendarapp.viewmodel.CalendarViewModel

// 1. 移除多余的 AppCompatActivity 导入（因为继承的是 ComponentActivity）
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 初始化数据库实例
        val database = AppDatabase.getInstance(applicationContext)
        // 初始化视图模型
        val viewModel = CalendarViewModel(database)

        setContent {
            // 2. 调用 Composable 类型的主题函数
            CalendarAppTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    CalendarScreen(viewModel = viewModel)
                }
            }
        }
    }
}

// 3. 修正主题定义：必须是 @Composable 函数，且接收 content 参数
@Composable
private fun CalendarAppTheme(
    content: @Composable () -> Unit // 接收 Composable 内容
) {
    // MaterialTheme 是 Composable 函数，需要传入 content
    MaterialTheme(
        colorScheme = MaterialTheme.colorScheme,
        typography = MaterialTheme.typography,
        shapes = MaterialTheme.shapes,
        content = content // 传递内容
    )
}