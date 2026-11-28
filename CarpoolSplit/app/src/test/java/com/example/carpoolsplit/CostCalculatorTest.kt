package com.example.carpoolsplit // keep YOUR package line

import org.junit.Assert.assertEquals
import org.junit.Test
import java.math.BigDecimal

class CostCalculatorTest {

    @Test fun normal_oneWaySedan() {
        val r = CostCalculator.calculate(20.0, 2.05, 0.0, VehicleType.SEDAN, false, 4)
        assertEquals(BigDecimal("5.28"), r.total)
        assertEquals(BigDecimal("1.40"), r.perPerson)
    }

    @Test fun normal_returnCompactWithToll() {
        val r = CostCalculator.calculate(30.0, 2.05, 5.0, VehicleType.COMPACT, true, 3)
        assertEquals(BigDecimal("19.00"), r.total)
        assertEquals(BigDecimal("6.40"), r.perPerson)
        assertEquals("Fair share.", r.recommendation)
    }

    @Test fun boundary_oneKmTwoPeople() {
        val r = CostCalculator.calculate(1.0, 2.05, 0.0, VehicleType.COMPACT, false, 2)
        assertEquals(BigDecimal("0.23"), r.total)
        assertEquals(BigDecimal("0.20"), r.perPerson)
        assertEquals("Add a passenger to lower each share.", r.recommendation)
    }

    @Test fun normal_returnMpvWithToll() {
        val r = CostCalculator.calculate(15.0, 2.05, 3.0, VehicleType.MPV_SUV, true, 4)
        assertEquals(BigDecimal("12.46"), r.total)
        assertEquals(BigDecimal("3.20"), r.perPerson)
    }

    @Test fun boundary_maxDistanceMaxPeople() {
        val r = CostCalculator.calculate(1000.0, 2.05, 0.0, VehicleType.COMPACT, false, 6)
        assertEquals(BigDecimal("233.25"), r.total)
        assertEquals(BigDecimal("38.90"), r.perPerson)
    }
}