package com.autocare.soap;

import com.autocare.core.dao.MaintenanceDao;
import com.autocare.core.dao.VehicleDao;
import com.autocare.core.model.Maintenance;
import com.autocare.core.model.Vehicle;
import com.autocare.soap.dto.CostSummary;
import com.autocare.soap.dto.PeriodCostSummary;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class MaintenanceCalculationServiceTest {
    @Test
    void calculatesTotalCost() {
        MaintenanceCalculationServiceImpl service = serviceWithData();

        CostSummary summary = service.calculateTotalMaintenanceCost(1);

        assertEquals(2, summary.getMaintenanceCount());
        assertEquals(new BigDecimal("130.00"), summary.getTotalCost());
    }

    @Test
    void calculatesPeriodCost() {
        MaintenanceCalculationServiceImpl service = serviceWithData();

        PeriodCostSummary summary = service.calculateMaintenanceCostByPeriod(
            1, "2026-06-01", "2026-12-31");

        assertEquals(1, summary.getMaintenanceCount());
        assertEquals(new BigDecimal("100.00"), summary.getTotalCost());
    }

    @Test
    void rejectsInvalidVehicleAndDateRange() {
        MaintenanceCalculationServiceImpl service = serviceWithData();

        assertThrows(IllegalArgumentException.class, () -> service.calculateTotalMaintenanceCost(99));
        assertThrows(IllegalArgumentException.class, () ->
            service.calculateMaintenanceCostByPeriod(1, "2026-12-31", "2026-01-01"));
    }

    private MaintenanceCalculationServiceImpl serviceWithData() {
        Vehicle vehicle = new Vehicle();
        vehicle.setId(1);
        vehicle.setBrand("Toyota");
        vehicle.setModel("Corolla");
        vehicle.setRegistrationNumber("ABC-101");

        VehicleDao vehicleDao = new VehicleDao() {
            public List<Vehicle> findAll() { return List.of(vehicle); }
            public Optional<Vehicle> findById(int id) { return id == 1 ? Optional.of(vehicle) : Optional.empty(); }
            public Vehicle create(Vehicle value) { return value; }
            public boolean update(Vehicle value) { return true; }
            public boolean deleteById(int id) { return true; }
        };

        Maintenance first = maintenance(1, "2026-01-15", "30.00");
        Maintenance second = maintenance(2, "2026-08-20", "100.00");
        MaintenanceDao maintenanceDao = new MaintenanceDao() {
            public List<Maintenance> findAll() { return List.of(first, second); }
            public Optional<Maintenance> findById(int id) { return Optional.empty(); }
            public List<Maintenance> findByVehicleId(int vehicleId) { return List.of(first, second); }
            public Maintenance create(Maintenance value) { return value; }
            public boolean update(Maintenance value) { return true; }
            public boolean deleteById(int id) { return true; }
        };

        return new MaintenanceCalculationServiceImpl(maintenanceDao, vehicleDao);
    }

    private Maintenance maintenance(int id, String date, String cost) {
        Maintenance maintenance = new Maintenance();
        maintenance.setId(id);
        maintenance.setVehicleId(1);
        maintenance.setCategory("Oil change");
        maintenance.setMaintenanceDate(LocalDate.parse(date));
        maintenance.setCost(new BigDecimal(cost));
        return maintenance;
    }
}
