package com.example.carpoolsplit

import java.math.BigDecimal
import java.math.RoundingMode

enum class VehicleType(val litresPer100Km: String) {
    COMPACT("6.5"),
    SEDAN("8.0"),
    MPV_SUV("10.5")
}

data class TripResult(
    val distanceKm: BigDecimal,   // after return-trip doubling
    val fuelCost: BigDecimal,
    val wearCost: BigDecimal,
    val total: BigDecimal,
    val perPerson: BigDecimal,
    val perKmPerPerson: BigDecimal,
    val recommendation: String
)

object CostCalculator {

    private val WEAR_PER_KM = BigDecimal("0.10")
    private val HIGH_COST_PER_KM = BigDecimal("0.15")
    private val TEN_SEN = BigDecimal("0.10")

    fun calculate(
        distanceKm: Double,
        fuelPrice: Double,
        toll: Double,
        vehicle: VehicleType,
        isReturn: Boolean,
        people: Int
    ): TripResult {
        var distance = BigDecimal.valueOf(distanceKm)
        if (isReturn) distance = distance.multiply(BigDecimal(2))           // Rule 1

        val fuel = distance
            .multiply(BigDecimal(vehicle.litresPer100Km))
            .divide(BigDecimal(100))
            .multiply(BigDecimal.valueOf(fuelPrice))                         // Rule 2

        val wear = distance.multiply(WEAR_PER_KM)                            // Rule 3

        val total = fuel.add(wear).add(BigDecimal.valueOf(toll))
            .setScale(2, RoundingMode.HALF_UP)                               // Rule 4

        val perPerson = total
            .divide(BigDecimal(people), 10, RoundingMode.HALF_UP)
            .divide(TEN_SEN, 0, RoundingMode.CEILING)
            .multiply(TEN_SEN)
            .setScale(2, RoundingMode.HALF_UP)                               // Rule 5

        val perKm = perPerson.divide(distance, 4, RoundingMode.HALF_UP)

        val tip = if (perKm > HIGH_COST_PER_KM)                              // Rule 6
            "Add a passenger to lower each share." else "Fair share."

        return TripResult(
            distance.setScale(1, RoundingMode.HALF_UP),
            fuel.setScale(2, RoundingMode.HALF_UP),
            wear.setScale(2, RoundingMode.HALF_UP),
            total, perPerson, perKm, tip
        )
    }
}