package com.autocare.desktop;

import org.junit.jupiter.api.Test;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class FormValidatorTest {
    @Test
    void parsesPositiveVehicleId() {
        assertEquals(12, FormValidator.parsePositiveInt("12", "Vehicle ID"));
        assertThrows(IllegalArgumentException.class,
            () -> FormValidator.parsePositiveInt("0", "Vehicle ID"));
    }

    @Test
    void parsesNonNegativeMileage() {
        assertEquals(18500, FormValidator.parseNonNegativeInt("18500", "Mileage"));
        assertThrows(IllegalArgumentException.class,
            () -> FormValidator.parseNonNegativeInt("-1", "Mileage"));
    }

    @Test
    void parsesIsoDates() {
        assertEquals(LocalDate.of(2026, 12, 4),
            FormValidator.parseDate("2026-12-04", "Maintenance date"));
        assertThrows(IllegalArgumentException.class,
            () -> FormValidator.parseDate("04/12/2026", "Maintenance date"));
    }
}
