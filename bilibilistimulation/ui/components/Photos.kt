package com.example.bilibilistimulation.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** 在后台线程解码 assets 图片，解码完成前返回 null。 */
@Composable
fun rememberAssetImage(path: String, requestWidth: Int): State<ImageBitmap?> {
    val assets = LocalContext.current.assets
    return produceState<ImageBitmap?>(initialValue = null, path, requestWidth) {
        value = withContext(Dispatchers.IO) { AssetMedia.decodeImage(assets, path, requestWidth) }
    }
}

/**
 * 通用 assets 图片。ContentScale.Fit 对应 View 体系的 ScaleType.FIT_CENTER，
 * 完整显示图片且不拉伸变形。
 */
@Composable
fun AssetPhoto(
    path: String,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Fit,
    requestWidth: Int = 1080
) {
    val bitmap by rememberAssetImage(path, requestWidth)
    Box(modifier.background(MaterialTheme.colorScheme.surfaceVariant)) {
        bitmap?.let {
            Image(
                bitmap = it,
                contentDescription = contentDescription,
                modifier = Modifier.fillMaxSize(),
                contentScale = contentScale
            )
        }
    }
}

/** 单图动态：按图片真实宽高比展示，Fit 不裁剪、不变形。 */
@Composable
fun SinglePhoto(path: String, modifier: Modifier = Modifier) {
    val bitmap by rememberAssetImage(path, 1080)
    val ratio = bitmap?.let {
        (it.width.toFloat() / it.height.toFloat()).coerceIn(0.75f, 16f / 9f)
    } ?: (4f / 3f)
    Box(
        modifier
            .aspectRatio(ratio)
            .clip(RoundedCornerShape(8.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
    ) {
        bitmap?.let {
            Image(
                bitmap = it,
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Fit
            )
        }
    }
}

/** 多图动态：九宫格，固定三列，不足三张的行用空白补齐。 */
@Composable
fun PhotoGrid(paths: List<String>, modifier: Modifier = Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        paths.chunked(3).forEach { rowImages ->
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                rowImages.forEach { path ->
                    AssetPhoto(
                        path = path,
                        contentDescription = null,
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1f)
                            .clip(RoundedCornerShape(6.dp)),
                        contentScale = ContentScale.Crop,
                        requestWidth = 360
                    )
                }
                repeat(3 - rowImages.size) {
                    Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}
