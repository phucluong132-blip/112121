package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "store_apps")
data class StoreAppEntity(
    @PrimaryKey val id: String,
    val name: String,
    val developer: String,
    val type: String,
    val category: String,
    val packageName: String,
    val version: String,
    val versionCode: Int = 1,
    val sizeMb: Float,
    val description: String,
    val whatsNew: String,
    val downloadUrl: String,
    val iconUri: String,
    val screenshotUrisJson: String,
    val isFeaturedBanner: Boolean,
    val accentColorIndex: Int,
    val source: String = "MANUAL",
    val createdAt: Long,
    val updatedAt: Long
)

@Entity(tableName = "installed_apps")
data class InstalledAppEntity(
    @PrimaryKey val appId: String,
    val installedVersion: String,
    val hasUpdate: Boolean,
    val installedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "user_reviews")
data class UserReviewEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val appId: String,
    val author: String,
    val rating: Int,
    val comment: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "search_history")
data class SearchHistoryEntity(
    @PrimaryKey val query: String,
    val searchedAt: Long = System.currentTimeMillis()
)
