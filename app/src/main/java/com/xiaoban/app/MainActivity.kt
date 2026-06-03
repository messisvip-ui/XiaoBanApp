package com.xiaoban.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.xiaoban.app.ui.navigation.XiaoBanNavGraph
import com.xiaoban.app.ui.theme.XiaoBanTheme
import dagger.hilt.android.AndroidEntryPoint

/**
 * 小伴 App 主 Activity
 *
 * - @AndroidEntryPoint 启用 Hilt 注入
 * - 使用 Jetpack Compose 构建 UI
 * - 入口为 NavGraph 导航图
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            XiaoBanTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()
                    XiaoBanNavGraph(navController = navController)
                }
            }
        }
    }
}
