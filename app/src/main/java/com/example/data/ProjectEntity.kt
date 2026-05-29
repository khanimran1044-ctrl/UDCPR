package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "projects")
data class Project(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val authorityClass: String, // "Pune/Thane", "MMR/Nagpur/CitySuite", "Other MCs", "Councils/RP"
    val isCongested: Boolean,
    val plotArea: Double,
    val roadWidth: Double,
    val zone: String, // "Residential R-1", "Residential R-2 with ShopLine", "Commercial", "Industrial"
    val buildingHeight: Double,
    val numberOfUnits: Int, // Number of residential tenements or total units
    val unitCarpetArea: Double, // Average carpet area per unit (in sq.m., for parking calculation)
    
    // Outputs calculated at save-time or view-time
    val basicFsi: Double,
    val premiumFsi: Double,
    val tdrLoading: Double,
    val maxFsi: Double,
    val builtUpLimit: Double,
    val setbackFront: Double,
    val setbackSide: Double,
    val setbackRear: Double,
    val parkingCarsRequired: Int,
    val parkingScootersRequired: Int,
    
    // Open space / Amenity space
    val openSpaceRequired: Boolean,
    val openSpaceArea: Double,
    val amenitySpaceRequired: Boolean,
    val amenitySpaceArea: Double,
    
    val timestamp: Long = System.currentTimeMillis()
)
