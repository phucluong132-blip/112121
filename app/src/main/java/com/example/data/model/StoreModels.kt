package com.example.data.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.SportsSoccer
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

enum class AppType(val labelVi: String) {
    APP("Ứng dụng"),
    GAME("Trò chơi")
}

enum class AppCategory(val labelVi: String, val type: AppType, val defaultIcon: ImageVector) {
    UTILITIES("Tiện ích", AppType.APP, Icons.Rounded.Widgets),
    SOCIAL("Mạng xã hội", AppType.APP, Icons.Rounded.Forum),
    ENTERTAINMENT("Giải trí", AppType.APP, Icons.Rounded.Movie),
    EDUCATION("Học tập", AppType.APP, Icons.Rounded.School),
    TOOLS("Công cụ", AppType.APP, Icons.Rounded.Build),
    DEV("Lập trình", AppType.APP, Icons.Rounded.Code),
    ACTION("Hành động", AppType.GAME, Icons.Rounded.Bolt),
    PUZZLE("Giải đố", AppType.GAME, Icons.Rounded.Extension),
    ADVENTURE("Phiêu lưu", AppType.GAME, Icons.Rounded.Explore),
    STRATEGY("Chiến thuật", AppType.GAME, Icons.Rounded.AutoAwesome),
    SPORTS("Thể thao", AppType.GAME, Icons.Rounded.SportsSoccer),
    ARCADE("Arcade", AppType.GAME, Icons.Rounded.SportsEsports)
}

enum class SortOption(val labelVi: String) {
    NEWEST("Mới nhất"),
    NAME_ASC("Tên A–Z"),
    TOP_RATED("Đánh giá cao")
}

enum class RatingFilter(val labelVi: String, val minRating: Float) {
    ALL("Tất cả", 0f),
    FOUR_PLUS("4.0+ sao", 4.0f),
    FOUR_FIVE_PLUS("4.5+ sao", 4.5f)
}

enum class LibraryTab(val labelVi: String) {
    DOWNLOADING("Đang tải"),
    INSTALLED("Đã cài"),
    UPDATES("Cập nhật")
}

enum class InstallPhase {
    NOT_INSTALLED,
    DOWNLOADING,
    PAUSED,
    DOWNLOADED,
    INSTALLED,
    UPDATE_AVAILABLE
}

sealed class RemoteSyncStatus {
    data object Idle : RemoteSyncStatus()
    data object Syncing : RemoteSyncStatus()
    data class Success(
        val addedCount: Int,
        val updatedCount: Int,
        val totalRemote: Int,
        val timestamp: Long
    ) : RemoteSyncStatus()
    data class Error(val message: String) : RemoteSyncStatus()
}

@Immutable
data class AppAccentPair(
    val start: Color,
    val end: Color
)

val StoreAccentPalettes: List<AppAccentPair> = listOf(
    AppAccentPair(Color(0xFF0A4CC4), Color(0xFF14E0EE)),
    AppAccentPair(Color(0xFF5D4BDB), Color(0xFFA799FF)),
    AppAccentPair(Color(0xFF007D8F), Color(0xFF10B981)),
    AppAccentPair(Color(0xFF2B7CFF), Color(0xFF8B7BFF)),
    AppAccentPair(Color(0xFF0096C7), Color(0xFF48CAE4)),
    AppAccentPair(Color(0xFF0E6BA8), Color(0xFF7B61FF))
)

@Immutable
data class InstalledDeviceInfo(
    val packageName: String,
    val versionCode: Long,
    val versionName: String
)

@Immutable
data class AppDownloadState(
    val phase: InstallPhase = InstallPhase.NOT_INSTALLED,
    val progress: Float = 0f,
    val speedLabel: String = "",
    val downloadedMb: Float = 0f,
    val totalMb: Float = 0f,
    val installedVersion: String? = null,
    val installedVersionCode: Long? = null,
    val isDetectedOnDevice: Boolean = false,
    val downloadedFilePath: String? = null,
    val errorMessage: String? = null
)

@Immutable
data class AppReview(
    val id: String,
    val appId: String,
    val author: String,
    val rating: Int,
    val comment: String,
    val dateLabel: String
)

@Immutable
data class StoreApp(
    val id: String,
    val name: String,
    val developer: String,
    val type: AppType,
    val category: AppCategory,
    val packageName: String,
    val version: String,
    val versionCode: Int = 1,
    val sizeMb: Float,
    val description: String,
    val whatsNew: String,
    val downloadUrl: String,
    val iconUri: String,
    val screenshotUris: List<String>,
    val isFeaturedBanner: Boolean,
    val accentColorIndex: Int,
    val isRemote: Boolean = false,
    val createdAt: Long,
    val updatedAt: Long
) {
    val accentPair: AppAccentPair
        get() = StoreAccentPalettes.getOrElse(accentColorIndex.mod(StoreAccentPalettes.size)) {
            StoreAccentPalettes.first()
        }
    val fallbackIcon: ImageVector
        get() = category.defaultIcon ?: Icons.Rounded.Apps
}

@Immutable
data class StorePreferences(
    val darkMode: Boolean = true,
    val autoUpdate: Boolean = true,
    val reduceBlur: Boolean = false,
    val remoteFeedUrl: String = "",
    val lastSyncTime: Long = 0L
)
