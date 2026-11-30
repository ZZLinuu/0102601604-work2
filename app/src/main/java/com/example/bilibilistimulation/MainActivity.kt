package com.example.bilibilistimulation

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.bilibilistimulation.ui.DynamicFeedScreen
import com.example.bilibilistimulation.ui.theme.BilibiliStimulationTheme

/**
 * - 主页面
 *
 * 1. 两个 Activity：MainActivity  DetailActivity。
 * 2. 上方 LazyRow（UpStrip）；
 *    下方 竖向 LazyColumn + 自定义滚动条（DynamicFeedScreen）；
 *    点击 UP 主头像/名字切换下方内容 → 切换 selectedUpId；
 * 3. 长按头像/名字跳转 DetailActivity → combinedClickable(onLongClick) + Intent 传参；
 *    取关回传 → Toast + setResult + finish，MainActivity 用
 *    rememberLauncherForActivityResult 接收后移除数据。
 *
 */
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BilibiliStimulationTheme {
                DynamicFeedScreen()
            }
        }
    }
}
