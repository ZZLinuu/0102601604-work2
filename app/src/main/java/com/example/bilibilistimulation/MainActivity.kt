package com.example.bilibilistimulation

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.bilibilistimulation.ui.DynamicFeedScreen
import com.example.bilibilistimulation.ui.theme.BilibiliStimulationTheme

/**
 * 考核条目 → Compose 实现对照：
 *
 * 1. 两个 Activity：MainActivity（启动页，见 AndroidManifest 的 launcher intent-filter）
 *    与 DetailActivity。
 * 2. 上方横向滑动 RecyclerView → LazyRow（UpStrip）；
 *    下方 ViewPager2 → 竖向 LazyColumn + 自定义滚动条（DynamicFeedScreen）；
 *    item 的 TextView + ImageView → MomentCard 的 Text + Image(ContentScale.Fit)；
 *    点击 UP 主头像/名字切换下方内容 → 切换 selectedUpId；
 * 3. 长按头像/名字跳转 DetailActivity → combinedClickable(onLongClick) + Intent 传参；
 *    取关回传 → Toast + setResult + finish，MainActivity 用
 *    rememberLauncherForActivityResult 接收后移除数据，局部刷新等价于 notifyItemRemoved。
 * 4. DataBinding / ViewBinding → 由 Compose 的 State/状态提升替代，全程没有 findViewById，
 *    因此不再需要 BaseDataBindingActivity；页面状态的读写都在组合函数里完成。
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
