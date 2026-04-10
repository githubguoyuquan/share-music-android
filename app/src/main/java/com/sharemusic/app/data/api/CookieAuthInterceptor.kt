package com.sharemusic.app.data.api

import com.sharemusic.app.SessionStore
import okhttp3.Interceptor
import okhttp3.Response

/** 与 Next 站一致：httpOnly cookie 名 token；原生侧手动写入 Header。 */
class CookieAuthInterceptor(private val session: SessionStore) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val token = session.authToken
        val req = if (token.isNullOrBlank()) {
            chain.request()
        } else {
            chain.request().newBuilder()
                .header("Cookie", "token=$token")
                .build()
        }
        return chain.proceed(req)
    }
}
