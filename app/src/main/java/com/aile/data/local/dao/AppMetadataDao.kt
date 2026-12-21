package com.aile.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.aile.data.local.entity.AppMetadataEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AppMetadataDao {

    @Upsert
    suspend fun upsert(metadata: AppMetadataEntity)

    @Query("SELECT * FROM app_metadata WHERE metadata_key = :key LIMIT 1")
    suspend fun getByKey(key: String): AppMetadataEntity?

    @Query("SELECT * FROM app_metadata WHERE metadata_key = :key LIMIT 1")
    fun observeByKey(key: String): Flow<AppMetadataEntity?>

    @Query("SELECT * FROM app_metadata ORDER BY metadata_key ASC")
    fun observeAll(): Flow<List<AppMetadataEntity>>

    @Query("DELETE FROM app_metadata WHERE metadata_key = :key")
    suspend fun deleteByKey(key: String)

    @Query("DELETE FROM app_metadata")
    suspend fun clearAll()
}
