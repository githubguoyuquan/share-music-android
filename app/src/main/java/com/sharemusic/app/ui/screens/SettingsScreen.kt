package com.sharemusic.app.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.sharemusic.app.ShareMusicApplication

@Composable
fun SettingsScreen(app: ShareMusicApplication) {
    var base by remember { mutableStateOf(app.session.serverBaseRaw) }
    var savedHint by remember { mutableStateOf<String?>(null) }

    Column(Modifier.padding(16.dp)) {
        Text("设置", style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(12.dp))
        Text(
            "填写 Next 服务根地址（无末尾斜杠）。真机请用电脑局域网 IP，例如 http://192.168.1.10:3000；模拟器可用 http://10.0.2.2:3000。",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = base,
            onValueChange = { base = it; savedHint = null },
            label = { Text("服务器地址") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        savedHint?.let {
            Spacer(Modifier.height(8.dp))
            Text(it, color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.bodySmall)
        }
        Spacer(Modifier.height(16.dp))
        Button(
            onClick = {
                app.session.serverBaseRaw = base.trim()
                app.invalidateApi()
                app.session.clearAuth()
                savedHint = "已保存。因地址变更已清除本地登录，请重新登录。"
            },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("保存并重建连接")
        }
    }
}
