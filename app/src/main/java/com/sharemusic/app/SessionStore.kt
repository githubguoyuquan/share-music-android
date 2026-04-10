package com.sharemusic.app

import android.content.Context

/**
 * 持久化：Next 服务根地址（无尾斜杠）与登录后的 JWT（通过 Cookie: token= 发送，与 Web 端一致）。
 */
class SessionStore(context: Context) {

    private val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    var authToken: String?
        get() = prefs.getString(KEY_TOKEN, null)
        set(value) {
            prefs.edit().putString(KEY_TOKEN, value).apply()
        }

    /** 用户输入，如 http://192.168.1.5:3000 或 http://10.0.2.2:3000 */
    var serverBaseRaw: String
        get() = prefs.getString(KEY_BASE, DEFAULT_BASE) ?: DEFAULT_BASE
        set(value) {
            prefs.edit().putString(KEY_BASE, value.trim()).apply()
        }

    fun effectiveBaseUrl(): String {
        val raw = serverBaseRaw.trim().trimEnd('/')
        return "$raw/"
    }

    fun clearAuth() {
        authToken = null
    }

    companion object {
        private const val PREFS = "share_music_session"
        private const val KEY_TOKEN = "token"
        private const val KEY_BASE = "base_url"
        /** 模拟器访问本机 Next 默认端口 */
        private const val DEFAULT_BASE = "http://10.0.2.2:3000"
    }
}
