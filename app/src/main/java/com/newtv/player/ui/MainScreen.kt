package com.newtv.player.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.foundation.lazy.items as rowItems
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.newtv.player.data.Channel

private val Accent = Color(0xFF4FC3F7)
private val CardBg = Color(0xFF1A1D24)
private val TextPrimary = Color(0xFFFFFFFF)
private val TextSecondary = Color(0xFFB0BEC5)

/**
 * 主界面：顶部搜索 + 分类导航 + 频道网格。全键盘/遥控器导航。
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    channels: List<Channel>,
    favorites: Set<String>,
    loading: Boolean,
    onPlay: (Channel) -> Unit,
    onToggleFavorite: (Channel) -> Unit,
    onReload: () -> Unit
) {
    var selectedCategory by remember { mutableStateOf("全部") }
    var query by remember { mutableStateOf("") }

    val categories = remember(channels, favorites) {
        val groups = mutableSetOf("全部", "收藏")
        channels.forEach { groups.add(it.group) }
        groups.toList()
    }

    val visible = remember(channels, favorites, selectedCategory, query) {
        var list = channels
        if (selectedCategory == "收藏") {
            list = list.filter { it.id in favorites }
        } else if (selectedCategory != "全部") {
            list = list.filter { it.group == selectedCategory }
        }
        if (query.isNotBlank()) {
            val q = query.trim()
            list = list.filter { it.name.contains(q, ignoreCase = true) }
        }
        list
    }

    MaterialTheme(colorScheme = MaterialTheme.colorScheme.copy(background = Color.Black)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF0B0D12))
                .padding(horizontal = 28.dp, vertical = 20.dp)
        ) {
            // 标题 + 搜索
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "NewTV Player",
                    color = Accent,
                    fontSize = 26.sp,
                    maxLines = 1
                )
                Spacer(Modifier.width(24.dp))
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    modifier = Modifier
                        .width(360.dp)
                        .height(56.dp),
                    placeholder = { Text("搜索频道…", color = TextSecondary) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { /* 实时过滤 */ })
                )
                Spacer(Modifier.width(16.dp))
                Text(
                    text = "${visible.size} 个频道",
                    color = TextSecondary,
                    fontSize = 16.sp
                )
            }

            Spacer(Modifier.height(16.dp))

            // 分类导航
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(vertical = 4.dp)
            ) {
                rowItems(categories) { cat ->
                    CategoryChip(
                        text = cat,
                        selected = cat == selectedCategory,
                        onClick = { selectedCategory = cat }
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            if (loading) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Accent)
                }
            } else if (visible.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("没有频道", color = TextPrimary, fontSize = 20.sp)
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = if (selectedCategory == "收藏") "按 OK 键在频道上添加收藏"
                                   else "试试切换分类或检查网络后重新加载",
                            color = TextSecondary,
                            fontSize = 15.sp
                        )
                        Spacer(Modifier.height(20.dp))
                        ReloadButton(onClick = onReload)
                    }
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 190.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    contentPadding = PaddingValues(bottom = 24.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    gridItems(visible, key = { it.id }) { channel ->
                        ChannelCard(
                            channel = channel,
                            isFavorite = channel.id in favorites,
                            onClick = { onPlay(channel) },
                            onFavorite = { onToggleFavorite(channel) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CategoryChip(text: String, selected: Boolean, onClick: () -> Unit) {
    var focused by remember { mutableStateOf(false) }
    val bg = when {
        selected -> Accent
        focused -> Color(0xFF263238)
        else -> Color(0xFF161A22)
    }
    val fg = if (selected) Color.Black else TextPrimary
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(bg)
            .border(
                width = if (focused) 2.dp else 0.dp,
                color = if (focused) Accent else Color.Transparent,
                shape = RoundedCornerShape(20.dp)
            )
            .clickable { onClick() }
            .focusable()
            .onFocusChanged { focused = it.isFocused }
            .padding(horizontal = 22.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text, color = fg, fontSize = 16.sp, maxLines = 1)
    }
}

@Composable
private fun ChannelCard(
    channel: Channel,
    isFavorite: Boolean,
    onClick: () -> Unit,
    onFavorite: () -> Unit
) {
    var focused by remember { mutableStateOf(false) }
    Card(
        modifier = Modifier
            .scale(if (focused) 1.06f else 1f)
            .onFocusChanged { focused = it.isFocused }
            .focusable()
            .clickable { onClick() }
            .border(
                width = if (focused) 3.dp else 1.dp,
                color = if (focused) Accent else Color(0xFF2A2F3A),
                shape = RoundedCornerShape(12.dp)
            ),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = CardBg),
        elevation = CardDefaults.cardElevation(defaultElevation = if (focused) 12.dp else 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(width = 96.dp, height = 54.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFF0E1117)),
                contentAlignment = Alignment.Center
            ) {
                if (!channel.logo.isNullOrBlank()) {
                    AsyncImage(
                        model = channel.logo,
                        contentDescription = channel.name,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(width = 92.dp, height = 50.dp)
                    )
                } else {
                    Text(
                        text = channel.name.take(2),
                        color = Accent,
                        fontSize = 22.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = channel.name,
                color = TextPrimary,
                fontSize = 15.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                modifier = Modifier.height(40.dp)
            )
            Spacer(Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = channel.group,
                    color = TextSecondary,
                    fontSize = 12.sp,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (isFavorite) "★" else "☆",
                    color = if (isFavorite) Color(0xFFFFD54F) else TextSecondary,
                    fontSize = 20.sp,
                    modifier = Modifier
                        .clickable { onFavorite() }
                        .padding(start = 6.dp)
                )
            }
        }
    }
}

@Composable
private fun ReloadButton(onClick: () -> Unit) {
    var focused by remember { mutableStateOf(false) }
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(Accent)
            .onFocusChanged { focused = it.isFocused }
            .focusable()
            .clickable { onClick() }
            .border(
                width = if (focused) 3.dp else 0.dp,
                color = Color.White,
                shape = RoundedCornerShape(10.dp)
            )
            .padding(horizontal = 28.dp, vertical = 12.dp)
    ) {
        Text("重新加载", color = Color.Black, fontSize = 16.sp)
    }
}
