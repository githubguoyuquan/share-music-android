package com.sharemusic.app

import android.app.Application
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.sharemusic.app.data.api.CookieAuthInterceptor
import com.sharemusic.app.data.api.ShareMusicApi
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

class ShareMusicApplication : Application() {

    lateinit var session: SessionStore
        private set

    private var cachedBase: String? = null
    private var apiInstance: ShareMusicApi? = null

    private val gson: Gson = GsonBuilder().serializeNulls().create()

    override fun onCreate() {
        super.onCreate()
        session = SessionStore(this)
    }

    fun api(): ShareMusicApi {
        val base = session.effectiveBaseUrl()
        if (apiInstance == null || cachedBase != base) {
            cachedBase = base
            apiInstance = buildRetrofit(base).create(ShareMusicApi::class.java)
        }
        return apiInstance!!
    }

    /** 修改服务器地址后调用，强制重建 Retrofit */
    fun invalidateApi() {
        cachedBase = null
        apiInstance = null
    }

    private fun buildRetrofit(baseUrl: String): Retrofit {
        val log = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
        }
        val client = OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .addInterceptor(CookieAuthInterceptor(session))
            .addInterceptor(log)
            .build()

        return Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
    }
}
