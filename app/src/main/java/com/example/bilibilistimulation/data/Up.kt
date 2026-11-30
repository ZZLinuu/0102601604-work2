package com.example.bilibilistimulation.data

import androidx.compose.runtime.Immutable
import kotlin.math.roundToInt

/**
 * 关注的 UP 主。
 *
 * @param avatar assets 内的相对路径，例如 "drawable/lindsey_7/头像.jpg"
 * @param moments 动态列表，按“最新的在前”排列，对应 动态1、动态2……
 */
@Immutable
data class Up(
    val id: String,
    val name: String,
    val avatar: String,
    val fans: Long,
    val uid: Long,
    val moments: List<Moment>
)

/**
 * 一条动态：文字 + 若干张图片，或者一个视频（二选一）。
 * 对应考核里 ViewPager2 item 的 TextView + ImageView。
 */
@Immutable
data class Moment(
    val id: String,
    val text: String,
    val date: String,
    val likes: Int,
    val comments: Int,
    val shares: Int,
    val images: List<String> = emptyList(),
    val video: String? = null
)

/** 把 12800 显示成 "1.3万"，5200000 显示成 "520万"。 */
fun Long.toCompactCount(): String = when {
    this >= 100_000_000L -> oneDecimal(this / 100_000_000.0) + "亿"
    this >= 10_000L -> oneDecimal(this / 10_000.0) + "万"
    else -> toString()
}

fun Int.toCompactCount(): String = toLong().toCompactCount()

private fun oneDecimal(value: Double): String {
    val rounded = (value * 10).roundToInt() / 10.0
    return if (rounded % 1.0 == 0.0) rounded.toInt().toString() else rounded.toString()
}
