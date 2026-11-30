package com.example.bilibilistimulation.ui.components

import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.DefaultRenderersFactory
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.mediacodec.MediaCodecSelector
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

/**
 * 视频动态。
 * 默认只显示首帧封面 + 播放按钮，用户点击后才创建 ExoPlayer 开始播放；
 * 视频不自动播放，离开页面（组件被回收）时播放器随之释放。
 */
@Composable
fun VideoMoment(
    assetPath: String,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var started by remember(assetPath) { mutableStateOf(false) }
    var cachedFile by remember(assetPath) { mutableStateOf<File?>(null) }
    var copyFailed by remember(assetPath) { mutableStateOf(false) }
    val cover by produceState<ImageBitmap?>(initialValue = null, assetPath) {
        value = withContext(Dispatchers.IO) { AssetMedia.loadVideoCover(context, assetPath) }
    }

    // 先把 assets 里的视频复制到缓存目录，复制完成后才允许播放
    LaunchedEffect(assetPath) {
        val file = withContext(Dispatchers.IO) {
            runCatching { AssetMedia.videoFile(context, assetPath) }.getOrNull()
        }
        if (file == null) {
            copyFailed = true
        } else {
            cachedFile = file
        }
    }

    Box(modifier.background(Color.Black)) {
        val file = cachedFile
        if (started && file != null) {
            VideoPlayer(file = file, modifier = Modifier.fillMaxSize())
        } else {
            cover?.let {
                Image(
                    bitmap = it,
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Fit
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable(enabled = !copyFailed) { started = true },
                contentAlignment = Alignment.Center
            ) {
                if (started && !copyFailed) {
                    // 已点击但视频还在复制
                    CircularProgressIndicator(
                        color = Color.White,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(28.dp)
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(CircleShape)
                            .background(Color(0x99000000)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PlayArrow,
                            contentDescription = "播放",
                            tint = Color.White,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }
            }
            Text(
                text = when {
                    copyFailed -> "视频加载失败"
                    started -> "正在准备视频…"
                    else -> "点击播放"
                },
                color = Color.White,
                fontSize = 11.sp,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(10.dp)
            )
        }
    }
}

@androidx.annotation.OptIn(UnstableApi::class)
@Composable
private fun VideoPlayer(
    file: File,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    // 默认用系统硬件解码；如果解码器初始化/送帧失败（例如模拟器的 Goldfish 解码器不可用），
    // 自动改用软件解码重新创建播放器，避免整段视频黑屏无法播放。
    var softwareDecode by remember(file) { mutableStateOf(false) }
    var failed by remember(file) { mutableStateOf(false) }

    if (failed) {
        Box(modifier, contentAlignment = Alignment.Center) {
            Text(
                text = "视频无法播放",
                color = Color.White,
                fontSize = 13.sp
            )
        }
        return
    }

    val renderersFactory = remember(softwareDecode) {
        DefaultRenderersFactory(context).apply {
            setEnableDecoderFallback(true)
            setMediaCodecSelector(
                if (softwareDecode) MediaCodecSelector.PREFER_SOFTWARE else MediaCodecSelector.DEFAULT
            )
        }
    }

    val player = remember(file, renderersFactory) {
        ExoPlayer.Builder(context, renderersFactory).build().apply {
            setMediaItem(MediaItem.fromUri(Uri.fromFile(file)))
            prepare()
            playWhenReady = true
        }
    }

    DisposableEffect(player) {
        val listener = object : Player.Listener {
            override fun onPlayerError(error: PlaybackException) {
                if (softwareDecode) {
                    failed = true
                } else {
                    softwareDecode = true
                }
            }
        }
        player.addListener(listener)
        onDispose {
            player.removeListener(listener)
            player.release()
        }
    }

    // 进入后台 / 打开 DetailActivity 时暂停，避免声音继续播放
    val lifecycleOwner = context as? LifecycleOwner
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_PAUSE) {
                player.playWhenReady = false
            }
        }
        lifecycleOwner?.lifecycle?.addObserver(observer)
        onDispose {
            lifecycleOwner?.lifecycle?.removeObserver(observer)
        }
    }

    AndroidView(
        factory = { ctx ->
            PlayerView(ctx).apply {
                useController = true
                resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT
                setBackgroundColor(android.graphics.Color.BLACK)
            }
        },
        update = { view -> view.player = player },
        modifier = modifier
    )
}
