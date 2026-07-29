package com.elitefairway.golf.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey


@Entity(tableName = "courses")
data class GolfCourse(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val name: String,
    val location: String,
    val rating: Double,
    @ColumnInfo(name = "review_count")
    val reviewCount: Int,
    @ColumnInfo(name = "price_per_hour")
    val pricePerHour: Int,
    val description: String,
    @ColumnInfo(name = "image_url")
    val imageUrl: String,
    @ColumnInfo(name = "is_available")
    val isAvailable: Boolean,
    @ColumnInfo(name = "distance_km")
    val distanceKm: Double,
    val facilities: List<String>
)
