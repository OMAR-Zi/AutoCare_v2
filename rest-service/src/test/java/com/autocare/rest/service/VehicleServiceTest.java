package com.autocare.rest.service;

import com.autocare.core.dao.VehicleDao;
import com.autocare.core.model.Vehicle;
import com.autocare.rest.exception.ApiException;
import org.junit.jupiter.api.Test;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class VehicleServiceTest {
    @Test
    void rejectsInvalidVehicle() {
        VehicleService service = new VehicleService(new InMemoryVehicleDao());
        Vehicle vehicle = validVehicle();
        vehicle.setMileage(-1);

        ApiException exception = assertThrows(ApiException.class, () -> service.create(vehicle));

        assertEquals(400, exception.getStatus());
    }

    @Test
    void returns404ForMissingVehicle() {
        VehicleService service = new VehicleService(new InMemoryVehicleDao());

        ApiException exception = assertThrows(ApiException.class, () -> service.findById(99));

        assertEquals(404, exception.getStatus());
    }

    private Vehicle validVehicle() {
        Vehicle vehicle = new Vehicle();
        vehicle.setBrand("Toyota");
        vehicle.setModel("Corolla");
        vehicle.setRegistrationNumber("ABC-101");
        vehicle.setYear(2021);
        vehicle.setMileage(10000);
        vehicle.setFuelType("Hybrid");
        return vehicle;
    }

    private static class InMemoryVehicleDao implements VehicleDao {
        @Override public List<Vehicle> findAll() { return List.of(); }
        @Override public Optional<Vehicle> findById(int id) { return Optional.empty(); }
        @Override public Vehicle create(Vehicle vehicle) { vehicle.setId(1); return vehicle; }
        @Override public boolean update(Vehicle vehicle) { return false; }
        @Override public boolean deleteById(int id) { return false; }
    }
}
