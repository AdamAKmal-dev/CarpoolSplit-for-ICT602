package com.example.carpoolsplit

data class ValidInput(
    val distanceKm: Double,
    val fuelPrice: Double,
    val toll: Double,
    val vehicle: VehicleType,
    val people: Int
)

sealed class ValidationResult {
    data class Success(val input: ValidInput) : ValidationResult()
    // field name -> message, so the UI can show each error on the right widget
    data class Failure(val errors: Map<String, String>) : ValidationResult()
}

object InputValidator {

    const val FIELD_DISTANCE = "distance"
    const val FIELD_FUEL = "fuel"
    const val FIELD_TOLL = "toll"
    const val FIELD_VEHICLE = "vehicle"
    const val FIELD_PEOPLE = "people"

    private fun parse(text: String?): Double? =
        text?.trim()?.toDoubleOrNull()?.takeIf { it.isFinite() }  // rejects "NaN"/"Infinity"

    fun validate(
        distanceText: String?,
        fuelText: String?,
        tollText: String?,
        vehicle: VehicleType?,
        people: Int
    ): ValidationResult {
        val errors = mutableMapOf<String, String>()

        // Distance: 1-1000 km
        val distance = parse(distanceText)
        if (distanceText.isNullOrBlank()) {
            errors[FIELD_DISTANCE] = "Enter a distance between 1 and 1000 km."
        } else if (distance == null) {
            errors[FIELD_DISTANCE] = "Distance must be a number, e.g. 20 or 12.5."
        } else if (distance < 1.0 || distance > 1000.0) {
            errors[FIELD_DISTANCE] = "Enter a distance between 1 and 1000 km."
        }

        // Fuel price: RM0.50-10.00 per litre
        val fuel = parse(fuelText)
        if (fuelText.isNullOrBlank()) {
            errors[FIELD_FUEL] = "Enter the fuel price per litre, e.g. 2.05."
        } else if (fuel == null) {
            errors[FIELD_FUEL] = "Fuel price must be a number, e.g. 2.05."
        } else if (fuel < 0.50 || fuel > 10.00) {
            errors[FIELD_FUEL] = "Fuel price must be between RM0.50 and RM10.00 per litre."
        }

        // Toll: optional, blank = 0, max RM200
        val toll = if (tollText.isNullOrBlank()) 0.0 else parse(tollText)
        if (toll == null) {
            errors[FIELD_TOLL] = "Toll must be a number, e.g. 5.50, or leave it blank."
        } else if (toll < 0.0 || toll > 200.0) {
            errors[FIELD_TOLL] = "Toll must be between RM0 and RM200."
        }

        if (vehicle == null) errors[FIELD_VEHICLE] = "Select a vehicle type."

        if (people < 2 || people > 6) {
            errors[FIELD_PEOPLE] = "Choose between 2 and 6 people, including the driver."
        }

        return if (errors.isEmpty()) {
            ValidationResult.Success(ValidInput(distance!!, fuel!!, toll!!, vehicle!!, people))
        } else {
            ValidationResult.Failure(errors)
        }
    }
}