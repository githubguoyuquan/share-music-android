package com.sharemusic.app.data.model

import com.google.gson.annotations.SerializedName

data class LoginBody(val phone: String, val password: String)

data class LoginResponse(
    val success: Boolean,
    val data: LoginData? = null,
    val error: String? = null,
)

data class LoginData(val user: UserPreview? = null)

data class UserPreview(
    val id: String? = null,
    val phone: String? = null,
    val role: String? = null,
)

data class MeResponse(
    val success: Boolean,
    val data: MeUser? = null,
)

data class MeUser(
    val id: String? = null,
    val phone: String? = null,
    val nickname: String? = null,
    val role: String? = null,
)

data class SimpleSuccess(
    val success: Boolean = false,
    val error: String? = null,
)

data class HomeApiResponse(
    val success: Boolean,
    val data: HomePayload? = null,
    val error: String? = null,
)

data class HomePayload(
    val songs: List<SongDto>? = null,
    val categories: List<GlobalCategoryDto>? = null,
    val total: Int? = null,
    val page: Int? = null,
    @SerializedName("pageSize") val pageSize: Int? = null,
    val totalPages: Int? = null,
    val favoriteSongIds: List<String>? = null,
)

data class GlobalCategoryDto(
    val id: String,
    val name: String? = null,
    val parentId: String? = null,
    val color: String? = null,
)

data class SongDto(
    val id: String,
    val name: String? = null,
    val artist: String? = null,
    val album: String? = null,
    val coverUrl: String? = null,
    val genre: String? = null,
    val durationSec: Int? = null,
    val releaseDate: String? = null,
    val categories: List<SongCategoryRefWrapper>? = null,
)

data class SongCategoryRefWrapper(
    val category: CategoryRef? = null,
)

data class CategoryRef(
    val id: String? = null,
    val name: String? = null,
    val parentId: String? = null,
)

data class UserCategoriesResponse(
    val success: Boolean,
    val data: List<UserCategoryDto>? = null,
    val error: String? = null,
)

data class UserCategoryDto(
    val id: String,
    val name: String? = null,
    val isSystem: Boolean = false,
    val songs: List<UserCategorySongDto>? = null,
)

data class UserCategorySongDto(
    val id: String? = null,
    @SerializedName("songId") val songId: String? = null,
    val song: SongDto? = null,
)
