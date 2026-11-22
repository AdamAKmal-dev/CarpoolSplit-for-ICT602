package com.example.carpoolsplit

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class InputValidatorTest {

    @Test fun invalid_blankDistance() {
        val r = InputValidator.validate("", "2.05", "0", VehicleType.SEDAN, 3)
        assertTrue(r is ValidationResult.Failure)
        assertEquals(
            "Enter a distance between 1 and 1000 km.",
            (r as ValidationResult.Failure).errors[InputValidator.FIELD_DISTANCE]
        )
    }

    @Test fun invalid_fuelPriceTooHigh() {
        val r = InputValidator.validate("20", "15", "0", VehicleType.SEDAN, 3)
        assertTrue(r is ValidationResult.Failure)
        assertEquals(
            "Fuel price must be between RM0.50 and RM10.00 per litre.",
            (r as ValidationResult.Failure).errors[InputValidator.FIELD_FUEL]
        )
    }

    @Test fun normal_blankTollTreatedAsZero() {
        val r = InputValidator.validate("20", "2.05", "", VehicleType.SEDAN, 4)
        assertTrue(r is ValidationResult.Success)
        assertEquals(0.0, (r as ValidationResult.Success).input.toll, 0.0)
    }
}