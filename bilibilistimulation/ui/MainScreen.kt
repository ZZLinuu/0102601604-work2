package com.example.bilibilistimulation.ui

import android.app.Activity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bilibilistimulation.DetailActivity
import com.example.bilibilistimulation.data.MockUps
import com.example.bilibilistimulation.data.Moment
import com.example.bilibilistimulation.data.Up
import com.example.bilibilistimulation.data.toCompactCount
import com.example.bilibilistimulation.ui.components.AssetPhoto
import com.example.bilibilistimulation.ui.components.PhotoGrid
import com.example.bilibilistimulation.ui.components.SinglePhoto
import com.example.bilibilistimulation.ui.components.VideoMoment
import com.example.bilibilistimulation.ui.theme.BiliPink

/**
 * MainActivity 的 Compose 页面。
 *
 * 考核条目的对应关系：
 * - 上方横向 RecyclerView 展示关注 UP 主 → LazyRow
 * - 下方 ViewPager2 → 竖向 LazyColumn（一次展示当前 UP 的全部动态，右侧带滚动条）
 * - ViewPager2 item 的 TextView + ImageView → MomentCard 里的 Text + Image(ContentScale.Fit)
 * - 点击头像/名字切换该 UP 的动态 → selectedUpId 状态切换，列表滚动回顶部
 * - 长按头像/名字跳转 → combinedClickable(onLongClick) + Intent
 * - 取关后局部刷新列表 → SnapshotStateList 的 removeAt 只更新受影响的项，
 *   等价于 RecyclerView.Adapter 的 notifyItemRemoved（性能优于 notifyDataSetChanged）
 * - 点赞 → 只切换图标颜色表示已点赞，不改动点赞数，也不弹 Toast
 */
@Composable
fun DynamicFeedScreen() {
    val context = LocalContext.current

    // 关注列表：取关时直接删元素，Compose 会精确重组受影响的区域
    val ups = remember { mutableStateListOf<Up>().apply { addAll(MockUps.ups) } }

    // 当前选中的 UP：点击上方头像切换，下方的动态列表随之切换
    var selectedUpId by rememberSaveable { mutableStateOf(ups.firstOrNull()?.id) }
    val selectedUp = ups.firstOrNull { it.id == selectedUpId } ?: ups.firstOrNull()

    val feedState = rememberLazyListState()

    // 已点赞的动态 id，只影响图标显示，不修改点赞数
    val likedMoments = remember { mutableStateMapOf<String, Boolean>() }

    // 取关返回结果：RESULT_OK 时从关注列表里移除该 UP
    val detailLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val removedId = result.data?.getStringExtra(DetailActivity.EXTRA_UP_ID)
            val index = ups.indexOfFirst { it.id == removedId }
            if (index >= 0) {
                val removedSelected = ups[index].id == selectedUpId
                ups.removeAt(index)
                if (removedSelected) {
                    selectedUpId = ups.firstOrNull()?.id
                }
            }
        }
    }

    // 切换 UP 后，动态列表回到顶部
    LaunchedEffect(selectedUpId) {
        feedState.scrollToItem(0)
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            // 标题栏与头像栏本身不能滚动，滚轮事件交给下方动态列表处理
            Column(modifier = Modifier.wheelScrollsFeed(feedState)) {
                FeedHeader()
                UpStrip(
                    ups = ups,
                    selectedUpId = selectedUp?.id,
                    onUpClick = { up -> selectedUpId = up.id },
                    onUpLongClick = { up ->
                        detailLauncher.launch(DetailActivity.newIntent(context, up))
                    }
                )
                HorizontalDivider(
                    thickness = 6.dp,
                    color = MaterialTheme.colorScheme.surfaceVariant
                )
            }

            val currentUp = selectedUp
            if (currentUp == null) {
                EmptyFeed(modifier = Modifier.weight(1f))
            } else {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    LazyColumn(
                        state = feedState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = 24.dp)
                    ) {
                        items(items = currentUp.moments, key = { it.id }) { moment ->
                            MomentCard(
                                up = currentUp,
                                moment = moment,
                                liked = likedMoments[moment.id] == true,
                                onToggleLike = {
                                    likedMoments[moment.id] = likedMoments[moment.id] != true
                                }
                            )
                        }
                    }
                    FeedScrollbar(
                        listState = feedState,
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .fillMaxHeight()
                    )
                }
            }
        }
    }
}

/**
 * 让鼠标滚轮在顶部标题栏 / 头像栏上也能滚动下方的动态列表。
 * 滚轮落在动态列表本身时由 LazyColumn 原生处理，事件已被消费，这里不会重复滚动。
 */
private fun Modifier.wheelScrollsFeed(feedState: LazyListState): Modifier =
    pointerInput(feedState) {
        awaitPointerEventScope {
            while (true) {
                val event = awaitPointerEvent()
                if (event.type != PointerEventType.Scroll) continue
                val change = event.changes.firstOrNull() ?: continue
                if (change.isConsumed) continue
                val wheel = change.scrollDelta.y
                if (wheel != 0f) {
                    feedState.dispatchRawDelta(wheel * WHEEL_PIXELS_PER_UNIT)
                    change.consume()
                }
            }
        }
    }

/** 滚轮每格对应的滚动像素，尽量接近 LazyColumn 原生滚轮的手感 */
private const val WHEEL_PIXELS_PER_UNIT = 48f

/**
 * 动态列表右侧的滚动条。
 * LazyColumn 不提供内置滚动条，这里用 layoutInfo 粗略换算滚动进度，
 * 画一条随滚动位置移动的滑块。
 */
@Composable
private fun FeedScrollbar(
    listState: LazyListState,
    modifier: Modifier = Modifier
) {
    val layoutInfo = listState.layoutInfo
    val total = layoutInfo.totalItemsCount
    val visible = layoutInfo.visibleItemsInfo
    if (total == 0 || visible.isEmpty()) return

    val density = LocalDensity.current
    val thumbColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)

    BoxWithConstraints(modifier = modifier.width(4.dp)) {
        val viewport = constraints.maxHeight.toFloat().coerceAtLeast(1f)
        val averageItemHeight = visible.map { it.size }.average().toFloat().coerceAtLeast(1f)
        val contentHeight = averageItemHeight * total
        // 内容不足一屏时不需要滚动条
        if (contentHeight <= viewport * 1.01f) return@BoxWithConstraints

        val thumbHeight = (viewport * viewport / contentHeight)
            .coerceIn(viewport * 0.12f, viewport)
        val first = visible.first()
        val scrolled = first.index + first.offset.toFloat() / first.size.coerceAtLeast(1)
        val progress = (scrolled / total).coerceIn(0f, 1f)

        Box(
            modifier = Modifier
                .offset(y = with(density) { ((viewport - thumbHeight) * progress).toDp() })
                .width(4.dp)
                .height(with(density) { thumbHeight.toDp() })
                .clip(RoundedCornerShape(2.dp))
                .background(thumbColor)
        )
    }
}

@Composable
private fun FeedHeader() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "动态",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(Modifier.weight(1f))
        Icon(
            imageVector = Icons.Filled.Search,
            contentDescription = "搜索",
            tint = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.size(22.dp)
        )
    }
}

/** 上方的横向关注列表：头像 + 昵称，单击切换、长按进详情。 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun UpStrip(
    ups: List<Up>,
    selectedUpId: String?,
    onUpClick: (Up) -> Unit,
    onUpLongClick: (Up) -> Unit
) {
    LazyRow(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(items = ups, key = { it.id }) { up ->
            val selected = up.id == selectedUpId
            Column(
                modifier = Modifier
                    .width(68.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .combinedClickable(
                        onClick = { onUpClick(up) },
                        onLongClick = { onUpLongClick(up) }
                    )
                    .padding(vertical = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(modifier = Modifier.size(56.dp)) {
                    AssetPhoto(
                        path = up.avatar,
                        contentDescription = up.name,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(if (selected) 2.dp else 0.dp)
                            .clip(CircleShape),
                        contentScale = ContentScale.Crop,
                        requestWidth = 200
                    )
                    if (selected) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .border(2.dp, BiliPink, CircleShape)
                        )
                    }
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    text = up.name,
                    fontSize = 11.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color = if (selected) BiliPink else MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                )
            }
        }
    }
}

@Composable
private fun MomentCard(
    up: Up,
    moment: Moment,
    liked: Boolean,
    onToggleLike: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            AssetPhoto(
                path = up.avatar,
                contentDescription = up.name,
                modifier = Modifier.size(40.dp).clip(CircleShape),
                contentScale = ContentScale.Crop,
                requestWidth = 120
            )
            Spacer(Modifier.width(10.dp))
            Column {
                Text(
                    text = up.name,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = moment.date,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        if (moment.text.isNotBlank()) {
            Spacer(Modifier.height(10.dp))
            Text(
                text = moment.text,
                fontSize = 15.sp,
                lineHeight = 22.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        Spacer(Modifier.height(10.dp))
        val videoPath = moment.video
        when {
            videoPath != null -> VideoMoment(
                assetPath = videoPath,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .clip(RoundedCornerShape(8.dp))
            )

            moment.images.size == 1 -> SinglePhoto(
                path = moment.images.first(),
                modifier = Modifier.fillMaxWidth()
            )

            moment.images.isNotEmpty() -> PhotoGrid(
                paths = moment.images,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(Modifier.height(12.dp))
        ActionRow(moment = moment, liked = liked, onToggleLike = onToggleLike)
    }
}

@Composable
private fun ActionRow(
    moment: Moment,
    liked: Boolean,
    onToggleLike: () -> Unit
) {
    val secondary = MaterialTheme.colorScheme.onSurfaceVariant
    val likeColor = if (liked) BiliPink else secondary
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // 点赞：只切换图标颜色，点赞数保持不变
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .clickable(onClick = onToggleLike)
                .padding(vertical = 2.dp, horizontal = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Filled.ThumbUp,
                contentDescription = if (liked) "取消点赞" else "点赞",
                tint = likeColor,
                modifier = Modifier.size(16.dp)
            )
            Spacer(Modifier.width(5.dp))
            Text(moment.likes.toCompactCount(), fontSize = 12.sp, color = likeColor)
        }

        Spacer(Modifier.width(22.dp))
        Text("评论 ${moment.comments.toCompactCount()}", fontSize = 12.sp, color = secondary)

        Spacer(Modifier.width(22.dp))
        Icon(
            imageVector = Icons.Filled.Share,
            contentDescription = "转发",
            tint = secondary,
            modifier = Modifier.size(16.dp)
        )
        Spacer(Modifier.width(5.dp))
        Text(moment.shares.toCompactCount(), fontSize = 12.sp, color = secondary)

        Spacer(Modifier.weight(1f))
        Icon(
            imageVector = Icons.Filled.MoreVert,
            contentDescription = "更多",
            tint = secondary,
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
private fun EmptyFeed(modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        Text(
            text = "关注列表空空如也",
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
