package com.sharemusic.app.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.sharemusic.app.ShareMusicApplication
import com.sharemusic.app.data.model.MeUser
import kotlinx.coroutines.launch

@Composable
fun ProfileScreen(
    app: ShareMusicApplication,
    onNeedLogin: () -> Unit,
) {
    if (app.session.authToken.isNullOrBlank()) {
        Column(Modifier.fillMaxSize().padding(16.dp)) {
            Text("登录后查看账户信息", style = MaterialTheme.typography.titleMedium)
            Button(onClick = onNeedLogin, modifier = Modifier.padding(top = 12.dp)) {
                Text("去登录")
            }
        }
        return
    }

    var loading by remember { mutableStateOf(true) }
    var user by remember { mutableStateOf<MeUser?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(app.session.authToken, app.session.effectiveBaseUrl()) {
        loading = true
        error = null
        try {
            val r = app.api().me()
            val b = r.body()
            if (r.isSuccessful && b?.success == true && b.data != null) {
                user = b.data
            } else {
                if (r.code() == 401) {
                    app.session.clearAuth()
                    onNeedLogin()
                } else {
                    error = "加载失败 (${r.code()})"
                }
            }
        } catch (e: Exception) {
            error = e.message ?: "网络错误"
        }
        loading = false
    }

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("我的", style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(16.dp))
        when {
            loading -> CircularProgressIndicator()
            error != null -> Text(error!!, color = MaterialTheme.colorScheme.error)
            user != null -> {
                Text("手机：${user!!.phone ?: "—"}", style = MaterialTheme.typography.bodyLarge)
                Spacer(Modifier.height(4.dp))
                Text("昵称：${user!!.nickname ?: "—"}", style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(4.dp))
                Text("角色：${user!!.role ?: "—"}", style = MaterialTheme.typography.bodySmall)
                Spacer(Modifier.height(24.dp))
                Button(
                    onClick = {
                        scope.launch {
                            try {
                                app.api().logoutPost()
                            } catch (_: Exception) { }
                            app.session.clearAuth()
                            user = null
                        }
                    },
                ) {
                    Text("退出登录")
                }
            }
        }
    }
}
