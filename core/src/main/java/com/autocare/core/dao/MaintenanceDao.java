package com.autocare.core.dao;

import com.autocare.core.model.Maintenance;

import java.util.List;
import java.util.Optional;

public interface MaintenanceDao {
    List<Maintenance> findAll();
    Optional<Maintenance> findById(int id);
    List<Maintenance> findByVehicleId(int vehicleId);
    Maintenance create(Maintenance maintenance);
    boolean update(Maintenance maintenance);
    boolean deleteById(int id);
}
