package com.sharemusic.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.sharemusic.app.ShareMusicApplication
import com.sharemusic.app.data.model.SongDto
import com.sharemusic.app.ui.util.formatDurationSec
import kotlinx.coroutines.launch

@Composable
fun HomeScreen(
    app: ShareMusicApplication,
    onNeedLogin: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    var loading by remember { mutableStateOf(true) }
    var loadingMore by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val songs = remember { mutableStateListOf<SongDto>() }
    val favoriteIds = remember { mutableStateListOf<String>() }
    var page by remember { mutableIntStateOf(1) }
    var totalPages by remember { mutableIntStateOf(1) }

    fun applyFirstPage(body: com.sharemusic.app.data.model.HomePayload) {
        songs.clear()
        body.songs?.let { songs.addAll(it) }
        favoriteIds.clear()
        body.favoriteSongIds?.let { favoriteIds.addAll(it) }
        page = body.page ?: 1
        totalPages = body.totalPages ?: 1
    }

    val authKey = app.session.authToken.orEmpty()
    LaunchedEffect(app.session.effectiveBaseUrl(), authKey) {
        loading = true
        error = null
        try {
            val r = app.api().home(1, 24)
            val b = r.body()
            if (r.isSuccessful && b?.success == true && b.data != null) {
                applyFirstPage(b.data!!)
            } else {
                error = b?.error ?: "加载失败 (${r.code()})"
            }
        } catch (e: Exception) {
            error = e.message ?: "网络错误"
        }
        loading = false
    }

    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        Text("歌曲", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.padding(vertical = 12.dp))
        when {
            loading -> {
                CircularProgressIndicator(Modifier.align(Alignment.CenterHorizontally).padding(24.dp))
            }
            error != null -> {
                Text(error!!, color = MaterialTheme.colorScheme.error)
                Button(onClick = {
                    scope.launch {
                        loading = true
                        error = null
                        try {
                            val r = app.api().home(1, 24)
                            val b = r.body()
                            if (r.isSuccessful && b?.success == true && b.data != null) {
                                applyFirstPage(b.data!!)
                                error = null
                            } else {
                                error = b?.error ?: "加载失败"
                            }
                        } catch (e: Exception) {
                            error = e.message ?: "网络错误"
                        }
                        loading = false
                    }
                }) { Text("重试") }
            }
            else -> {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(bottom = 24.dp),
                ) {
                    items(songs, key = { it.id }) { song ->
                        SongRow(
                            song = song,
                            liked = favoriteIds.contains(song.id),
                            onFavoriteClick = {
                                if (app.session.authToken.isNullOrBlank()) {
                                    onNeedLogin()
                                    return@SongRow
                                }
                                scope.launch {
                                    val nowLiked = favoriteIds.contains(song.id)
                                    try {
                                        val res = if (nowLiked) {
                                            app.api().removeFavorite(mapOf("songId" to song.id))
                                        } else {
                                            app.api().addFavorite(mapOf("songId" to song.id))
                                        }
                                        val ok = res.isSuccessful && (res.body()?.success == true)
                                        if (ok) {
                                            if (nowLiked) favoriteIds.remove(song.id) else favoriteIds.add(song.id)
                                        }
                                    } catch (_: Exception) { }
                                }
                            },
                        )
                    }
                    if (page < totalPages) {
                        item {
                            Button(
                                onClick = {
                                    scope.launch {
                                        loadingMore = true
                                        try {
                                            val next = page + 1
                                            val r = app.api().home(next, 24)
                                            val b = r.body()
                                            if (r.isSuccessful && b?.success == true && b.data != null) {
                                                val d = b.data!!
                                                d.songs?.let { songs.addAll(it) }
                                                page = d.page ?: next
                                                totalPages = d.totalPages ?: totalPages
                                            }
                                        } catch (_: Exception) { }
                                        loadingMore = false
                                    }
                                },
                                modifier = Modifier.fillMaxWidth(),
                                enabled = !loadingMore,
                            ) {
                                if (loadingMore) CircularProgressIndicator(Modifier.size(20.dp))
                                else Text("加载更多 ($page / $totalPages)")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SongRow(
    song: SongDto,
    liked: Boolean,
    onFavoriteClick: () -> Unit,
) {
    Card(Modifier.fillMaxWidth()) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AsyncImage(
                model = song.coverUrl,
                contentDescription = null,
                modifier = Modifier.size(56.dp),
                contentScale = ContentScale.Crop,
            )
            Column(
                Modifier
                    .weight(1f)
                    .padding(horizontal = 12.dp),
            ) {
                Text(song.name ?: "未命名", style = MaterialTheme.typography.titleMedium)
                Text(
                    listOfNotNull(song.artist, formatDurationSec(song.durationSec))
                        .joinToString(" · "),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            IconButton(onClick = onFavoriteClick) {
                Icon(
                    if (liked) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                    contentDescription = "喜欢",
                    tint = if (liked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
