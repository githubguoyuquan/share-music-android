package com.sharemusic.app.data.api

import retrofit2.Response

/** 从 Next 登录响应的 Set-Cookie 解析 token= */
fun Response<*>.extractSessionToken(): String? {
    val raw = raw()
    for (line in raw.headers("Set-Cookie")) {
        val first = line.split(";").firstOrNull()?.trim() ?: continue
        if (first.startsWith("token=")) {
            return first.removePrefix("token=").trim()
        }
    }
    return null
}
