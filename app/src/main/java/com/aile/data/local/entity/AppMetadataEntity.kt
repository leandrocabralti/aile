package com.aile.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "app_metadata")
data class AppMetadataEntity(
    @PrimaryKey
    @ColumnInfo(name = "metadata_key")
    val key: String,
    @ColumnInfo(name = "metadata_value")
    val value: String,
    @ColumnInfo(name = "updated_at")
    val updatedAt: Long,
)
