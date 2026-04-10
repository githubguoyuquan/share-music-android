package com.sharemusic.app.data.api

import com.sharemusic.app.data.model.HomeApiResponse
import com.sharemusic.app.data.model.LoginBody
import com.sharemusic.app.data.model.LoginResponse
import com.sharemusic.app.data.model.MeResponse
import com.sharemusic.app.data.model.SimpleSuccess
import com.sharemusic.app.data.model.UserCategoriesResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.HTTP
import retrofit2.http.POST
import retrofit2.http.Query

interface ShareMusicApi {

    @POST("api/auth/login")
    suspend fun login(@Body body: LoginBody): Response<LoginResponse>

    @GET("api/auth/me")
    suspend fun me(): Response<MeResponse>

    @POST("api/auth/me")
    suspend fun logoutPost(): Response<SimpleSuccess>

    @GET("api/client/home")
    suspend fun home(
        @Query("page") page: Int,
        @Query("pageSize") pageSize: Int,
    ): Response<HomeApiResponse>

    @GET("api/client/user-categories")
    suspend fun userCategories(): Response<UserCategoriesResponse>

    @POST("api/client/favorites")
    suspend fun addFavorite(@Body body: Map<String, @JvmSuppressWildcards String>): Response<SimpleSuccess>

    @HTTP(method = "DELETE", path = "api/client/favorites", hasBody = true)
    suspend fun removeFavorite(@Body body: Map<String, @JvmSuppressWildcards String>): Response<SimpleSuccess>
}
