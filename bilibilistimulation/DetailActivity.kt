package com.example.bilibilistimulation

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.bilibilistimulation.data.Up
import com.example.bilibilistimulation.ui.DetailScreen
import com.example.bilibilistimulation.ui.theme.BilibiliStimulationTheme

/**
 * 考核条目 3：长按 UP 主后进入的个人信息页。
 *
 * - 显示名字、头像、粉丝数、UID（通过 Intent extra 传递）
 * - 取关按钮：Toast 提示取关成功 → setResult 把 UP 主 id 回传给 MainActivity → finish()
 * - 返回按钮：只 finish()，MainActivity 的列表数据不变
 */
class DetailActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val upId = intent.getStringExtra(EXTRA_UP_ID).orEmpty()
        val name = intent.getStringExtra(EXTRA_UP_NAME).orEmpty()
        val avatar = intent.getStringExtra(EXTRA_UP_AVATAR).orEmpty()
        val fans = intent.getLongExtra(EXTRA_UP_FANS, 0L)
        val uid = intent.getLongExtra(EXTRA_UP_UID, 0L)

        setContent {
            BilibiliStimulationTheme {
                DetailScreen(
                    name = name,
                    avatar = avatar,
                    fans = fans,
                    uid = uid,
                    onBack = { finish() },
                    onUnfollow = {
                        Toast.makeText(this@DetailActivity, "取关成功", Toast.LENGTH_SHORT).show()
                        setResult(RESULT_OK, Intent().putExtra(EXTRA_UP_ID, upId))
                        finish()
                    }
                )
            }
        }
    }

    companion object {
        const val EXTRA_UP_ID = "extra_up_id"
        const val EXTRA_UP_NAME = "extra_up_name"
        const val EXTRA_UP_AVATAR = "extra_up_avatar"
        const val EXTRA_UP_FANS = "extra_up_fans"
        const val EXTRA_UP_UID = "extra_up_uid"

        fun newIntent(context: Context, up: Up): Intent =
            Intent(context, DetailActivity::class.java).apply {
                putExtra(EXTRA_UP_ID, up.id)
                putExtra(EXTRA_UP_NAME, up.name)
                putExtra(EXTRA_UP_AVATAR, up.avatar)
                putExtra(EXTRA_UP_FANS, up.fans)
                putExtra(EXTRA_UP_UID, up.uid)
            }
    }
}
