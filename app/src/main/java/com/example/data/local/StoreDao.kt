package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface StoreDao {
    // Store Apps CRUD
    @Query("SELECT * FROM store_apps ORDER BY updatedAt DESC")
    fun observeAllApps(): Flow<List<StoreAppEntity>>

    @Query("SELECT * FROM store_apps WHERE id = :id LIMIT 1")
    suspend fun getAppById(id: String): StoreAppEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertApp(entity: StoreAppEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertApps(entities: List<StoreAppEntity>)

    @Query("DELETE FROM store_apps WHERE id = :id")
    suspend fun deleteAppById(id: String)

    // Installed state
    @Query("SELECT * FROM installed_apps ORDER BY installedAt DESC")
    fun observeInstalledApps(): Flow<List<InstalledAppEntity>>

    @Query("SELECT * FROM installed_apps WHERE appId = :appId LIMIT 1")
    suspend fun getInstalledApp(appId: String): InstalledAppEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertInstalledApp(entity: InstalledAppEntity)

    @Query("DELETE FROM installed_apps WHERE appId = :appId")
    suspend fun deleteInstalledApp(appId: String)

    // Reviews
    @Query("SELECT * FROM user_reviews ORDER BY createdAt DESC")
    fun observeAllReviews(): Flow<List<UserReviewEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReview(entity: UserReviewEntity)

    @Query("DELETE FROM user_reviews WHERE appId = :appId")
    suspend fun deleteReviewsForApp(appId: String)

    // Search history
    @Query("SELECT * FROM search_history ORDER BY searchedAt DESC LIMIT 12")
    fun observeSearchHistory(): Flow<List<SearchHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSearchQuery(entity: SearchHistoryEntity)

    @Query("DELETE FROM search_history WHERE query = :query")
    suspend fun deleteSearchQuery(query: String)

    @Query("DELETE FROM search_history")
    suspend fun clearSearchHistory()
}
