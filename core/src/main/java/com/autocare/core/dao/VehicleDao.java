package com.autocare.core.dao;

import com.autocare.core.model.Vehicle;

import java.util.List;
import java.util.Optional;

public interface VehicleDao {
    List<Vehicle> findAll();
    Optional<Vehicle> findById(int id);
    Vehicle create(Vehicle vehicle);
    boolean update(Vehicle vehicle);
    boolean deleteById(int id);
}
