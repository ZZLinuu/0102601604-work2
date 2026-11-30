package com.example.bilibilistimulation.ui.components

import android.content.Context
import android.content.res.AssetManager
import android.graphics.BitmapFactory
import android.media.MediaMetadataRetriever
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import java.io.File

/**
 * 读取 assets 里的本地图片与视频。
 * 图片按目标宽度做采样，避免九宫格里的大图把内存撑爆；
 * 视频先复制到 cacheDir，再用 MediaMetadataRetriever / ExoPlayer 读取，
 * 这样 assets 是否被压缩都不影响播放。
 */
object AssetMedia {

    private val copyLock = Any()

    fun decodeImage(assets: AssetManager, path: String, requestWidth: Int): ImageBitmap? =
        runCatching {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            assets.open(path).use { BitmapFactory.decodeStream(it, null, bounds) }
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
                null
            } else {
                var sample = 1
                while (bounds.outWidth / (sample * 2) >= requestWidth) {
                    sample *= 2
                }
                val options = BitmapFactory.Options().apply { inSampleSize = sample }
                assets.open(path).use { stream ->
                    BitmapFactory.decodeStream(stream, null, options)?.asImageBitmap()
                }
            }
        }.getOrNull()

    /** 把 assets 中的视频复制到缓存目录，返回可播放的本地文件。 */
    fun videoFile(context: Context, assetPath: String): File = synchronized(copyLock) {
        val dir = File(context.cacheDir, "moment_videos")
        if (!dir.exists()) dir.mkdirs()
        val target = File(dir, "v${assetPath.hashCode()}.mp4")
        if (!target.exists() || target.length() == 0L) {
            context.assets.open(assetPath).use { input ->
                target.outputStream().use { output -> input.copyTo(output) }
            }
        }
        target
    }

    /** 取视频首帧作为封面，用户点击后才真正开始播放。 */
    fun loadVideoCover(context: Context, assetPath: String): ImageBitmap? = runCatching {
        val file = videoFile(context, assetPath)
        val retriever = MediaMetadataRetriever()
        try {
            retriever.setDataSource(file.absolutePath)
            val frame = retriever.getFrameAtTime(0, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
                ?: retriever.getFrameAtTime()
            frame?.asImageBitmap()
        } finally {
            retriever.release()
        }
    }.getOrNull()
}
