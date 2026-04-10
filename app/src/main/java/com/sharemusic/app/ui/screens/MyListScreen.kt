package com.sharemusic.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.sharemusic.app.ShareMusicApplication
import com.sharemusic.app.data.model.UserCategoryDto
import com.sharemusic.app.data.model.UserCategorySongDto

@Composable
fun MyListScreen(
    app: ShareMusicApplication,
    onNeedLogin: () -> Unit,
) {
    if (app.session.authToken.isNullOrBlank()) {
        Column(Modifier.fillMaxSize().padding(16.dp)) {
            Text("登录后查看我的歌单", style = MaterialTheme.typography.titleMedium)
            Button(onClick = onNeedLogin, modifier = Modifier.padding(top = 12.dp)) {
                Text("去登录")
            }
        }
        return
    }

    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var categories by remember { mutableStateOf<List<UserCategoryDto>>(emptyList()) }

    LaunchedEffect(app.session.authToken, app.session.effectiveBaseUrl()) {
        loading = true
        error = null
        try {
            val r = app.api().userCategories()
            val b = r.body()
            if (r.isSuccessful && b?.success == true && b.data != null) {
                categories = b.data!!
            } else {
                if (r.code() == 401) {
                    app.session.clearAuth()
                    onNeedLogin()
                } else {
                    error = b?.error ?: "加载失败 (${r.code()})"
                }
            }
        } catch (e: Exception) {
            error = e.message ?: "网络错误"
        }
        loading = false
    }

    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        Text("我的歌单", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.padding(vertical = 12.dp))
        when {
            loading -> CircularProgressIndicator(Modifier.padding(24.dp))
            error != null -> Text(error!!, color = MaterialTheme.colorScheme.error)
            else -> {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 24.dp),
                ) {
                    items(categories, key = { it.id }) { cat ->
                        CategoryBlock(cat)
                    }
                }
            }
        }
    }
}

@Composable
private fun CategoryBlock(cat: UserCategoryDto) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp)) {
            Text(
                cat.name ?: "未命名",
                style = MaterialTheme.typography.titleMedium,
            )
            val songs = cat.songs.orEmpty()
            if (songs.isEmpty()) {
                Text("暂无歌曲", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            } else {
                songs.forEach { row ->
                    SongLine(row)
                }
            }
        }
    }
}

@Composable
private fun SongLine(row: UserCategorySongDto) {
    val s = row.song
    val title = s?.name ?: row.songId ?: "未知"
    val artist = s?.artist
    Text(
        if (artist.isNullOrBlank()) title else "$title — $artist",
        style = MaterialTheme.typography.bodyMedium,
        modifier = Modifier.padding(vertical = 4.dp),
    )
}
