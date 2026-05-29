package com.example.utils

import kotlin.math.ceil
import kotlin.math.max

object UdcoprEngine {

    data class FsiResult(
        val basic: Double,
        val premium: Double,
        val tdr: Double,
        val total: Double
    )

    fun calculateFsi(
        authorityClass: String,
        isCongested: Boolean,
        roadWidth: Double
    ): FsiResult {
        val isCorporation = authorityClass != "Councils/RP"

        return if (isCongested) {
            if (isCorporation) {
                when {
                    roadWidth < 9.0 -> FsiResult(1.50, 0.00, 0.00, 1.50)
                    roadWidth in 9.0..17.99 -> FsiResult(2.00, 0.30, 0.30, 2.60)
                    roadWidth in 18.0..29.99 -> FsiResult(2.00, 0.30, 0.50, 2.80)
                    else -> FsiResult(2.00, 0.30, 0.70, 3.00)
                }
            } else {
                when {
                    roadWidth < 9.0 -> FsiResult(1.50, 0.00, 0.00, 1.50)
                    roadWidth in 9.0..17.99 -> FsiResult(2.00, 0.30, 0.10, 2.40)
                    roadWidth in 18.0..29.99 -> FsiResult(2.00, 0.30, 0.20, 2.50)
                    else -> FsiResult(2.00, 0.30, 0.20, 2.50)
                }
            }
        } else {
            if (isCorporation) {
                when {
                    roadWidth < 9.0 -> FsiResult(1.10, 0.00, 0.00, 1.10)
                    roadWidth in 9.0..11.99 -> FsiResult(1.10, 0.50, 0.40, 2.00)
                    roadWidth in 12.0..14.99 -> FsiResult(1.10, 0.50, 0.65, 2.25)
                    roadWidth in 15.0..23.99 -> FsiResult(1.10, 0.50, 0.90, 2.50)
                    roadWidth in 24.0..29.99 -> FsiResult(1.10, 0.50, 1.15, 2.75)
                    else -> FsiResult(1.10, 0.50, 1.40, 3.00)
                }
            } else {
                when {
                    roadWidth < 9.0 -> FsiResult(1.10, 0.00, 0.00, 1.10)
                    roadWidth in 9.0..11.99 -> FsiResult(1.10, 0.30, 0.30, 1.70)
                    roadWidth in 12.0..14.99 -> FsiResult(1.10, 0.30, 0.60, 2.00)
                    roadWidth in 15.0..23.99 -> FsiResult(1.10, 0.30, 0.70, 2.10)
                    roadWidth in 24.0..29.99 -> FsiResult(1.10, 0.30, 0.90, 2.30)
                    else -> FsiResult(1.10, 0.30, 1.10, 2.50)
                }
            }
        }
    }

    data class SetbackResult(
        val front: Double,
        val side: Double,
        val rear: Double
    )

    fun calculateSetbacks(
        isCongested: Boolean,
        roadWidth: Double,
        plotArea: Double,
        buildingHeight: Double
    ): SetbackResult {
        var frontMargin: Double
        var sideMargin: Double
        var rearMargin: Double

        if (isCongested) {
            frontMargin = when {
                roadWidth < 4.5 -> 1.15
                roadWidth in 4.5..5.99 -> 0.00
                roadWidth in 6.0..11.99 -> 1.00
                else -> 2.00
            }
            if (plotArea <= 1000.0) {
                sideMargin = 0.00
                rearMargin = 0.00
            } else if (plotArea <= 4000.0) {
                sideMargin = 1.00
                rearMargin = 1.00
            } else {
                sideMargin = 2.00
                rearMargin = 2.00
            }
        } else {
            frontMargin = when {
                roadWidth >= 30.0 -> 6.00
                roadWidth >= 18.0 -> 4.50
                roadWidth >= 12.0 -> 3.00
                else -> 2.25
            }
            when {
                plotArea < 80.0 -> {
                    sideMargin = 0.00
                    rearMargin = 1.00
                }
                plotArea <= 199.99 -> {
                    sideMargin = 1.00
                    rearMargin = 1.50
                }
                plotArea <= 249.99 -> {
                    sideMargin = 1.50
                    rearMargin = 1.50
                }
                plotArea <= 449.99 -> {
                    sideMargin = 2.00
                    rearMargin = 2.00
                }
                else -> {
                    sideMargin = 3.00
                    rearMargin = 3.00
                }
            }
        }

        // Adaptive building height setback increase logic page 136 (setbacks increase for height > 15m)
        if (!isCongested && buildingHeight > 15.0) {
            val increase = (buildingHeight - 15.0) / 5.0
            sideMargin = (sideMargin + increase).coerceAtMost(12.0)
            rearMargin = (rearMargin + increase).coerceAtMost(12.0)
        }

        return SetbackResult(frontMargin, sideMargin, rearMargin)
    }

    data class ParkingResult(
        val cars: Int,
        val scooters: Int
    )

    fun calculateParking(
        numberOfUnits: Int,
        unitCarpetArea: Double,
        zone: String
    ): ParkingResult {
        if (numberOfUnits <= 0) return ParkingResult(0, 0)
        
        var carsPerUnit = 0.0
        var scootersPerUnit = 0.0

        if (zone.contains("Industrial")) {
            // General industrial rates
            carsPerUnit = 0.1
            scootersPerUnit = 0.3
        } else if (zone.contains("Commercial")) {
            // Office / Commercial rates
            carsPerUnit = 0.3
            scootersPerUnit = 1.2
        } else {
            // Residential
            when {
                unitCarpetArea >= 150.0 -> {
                    carsPerUnit = 2.0
                    scootersPerUnit = 1.0
                }
                unitCarpetArea >= 80.0 -> {
                    carsPerUnit = 1.0
                    scootersPerUnit = 1.0
                }
                unitCarpetArea >= 40.0 -> {
                    carsPerUnit = 0.5
                    scootersPerUnit = 1.0
                }
                else -> {
                    carsPerUnit = 0.0
                    scootersPerUnit = 1.0
                }
            }
        }

        return ParkingResult(
            cars = ceil(numberOfUnits * carsPerUnit).toInt(),
            scooters = ceil(numberOfUnits * scootersPerUnit).toInt()
        )
    }

    data class OpenSpaceResult(
        val recreationalRequired: Boolean,
        val recreationalArea: Double,
        val amenityRequired: Boolean,
        val amenityArea: Double
    )

    fun calculateOpenSpaces(plotArea: Double): OpenSpaceResult {
        val recOS = plotArea >= 4000.0 // >= 0.4 ha (4000 sq.m.)
        val recOSArea = if (recOS) plotArea * 0.1 else 0.0

        val amenity = plotArea >= 20000.0 // >= 2.0 ha (20000 sq.m.)
        val amenityArea = if (amenity) plotArea * 0.05 else 0.0

        return OpenSpaceResult(recOS, recOSArea, amenity, amenityArea)
    }
}
