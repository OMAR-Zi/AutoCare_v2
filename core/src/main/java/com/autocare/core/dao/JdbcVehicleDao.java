package com.autocare.core.dao;

import com.autocare.core.db.DatabaseConnection;
import com.autocare.core.model.Vehicle;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JdbcVehicleDao implements VehicleDao {
    @Override
    public List<Vehicle> findAll() {
        String sql = "SELECT id, brand, model, registration_number, year, mileage, fuel_type, created_at "
                   + "FROM vehicle ORDER BY id";
        List<Vehicle> vehicles = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            while (result.next()) {
                vehicles.add(mapVehicle(result));
            }
            return vehicles;
        } catch (SQLException exception) {
            throw new DataAccessException("Unable to retrieve vehicles", exception);
        }
    }

    @Override
    public Optional<Vehicle> findById(int id) {
        String sql = "SELECT id, brand, model, registration_number, year, mileage, fuel_type, created_at "
                   + "FROM vehicle WHERE id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? Optional.of(mapVehicle(result)) : Optional.empty();
            }
        } catch (SQLException exception) {
            throw new DataAccessException("Unable to retrieve vehicle " + id, exception);
        }
    }

    @Override
    public Vehicle create(Vehicle vehicle) {
        String sql = "INSERT INTO vehicle (brand, model, registration_number, year, mileage, fuel_type) "
                   + "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            setVehicleParameters(statement, vehicle);
            statement.executeUpdate();

            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    vehicle.setId(keys.getInt(1));
                }
            }
            return vehicle;
        } catch (SQLException exception) {
            throw new DataAccessException("Unable to create vehicle", exception);
        }
    }

    @Override
    public boolean update(Vehicle vehicle) {
        if (vehicle.getId() == null) {
            throw new IllegalArgumentException("Vehicle ID is required for update");
        }

        String sql = "UPDATE vehicle SET brand = ?, model = ?, registration_number = ?, year = ?, "
                   + "mileage = ?, fuel_type = ? WHERE id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            setVehicleParameters(statement, vehicle);
            statement.setInt(7, vehicle.getId());
            return statement.executeUpdate() == 1;
        } catch (SQLException exception) {
            throw new DataAccessException("Unable to update vehicle " + vehicle.getId(), exception);
        }
    }

    @Override
    public boolean deleteById(int id) {
        String sql = "DELETE FROM vehicle WHERE id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            return statement.executeUpdate() == 1;
        } catch (SQLException exception) {
            throw new DataAccessException("Unable to delete vehicle " + id, exception);
        }
    }

    private void setVehicleParameters(PreparedStatement statement, Vehicle vehicle) throws SQLException {
        statement.setString(1, vehicle.getBrand());
        statement.setString(2, vehicle.getModel());
        statement.setString(3, vehicle.getRegistrationNumber());
        statement.setInt(4, vehicle.getYear());
        statement.setInt(5, vehicle.getMileage());
        statement.setString(6, vehicle.getFuelType());
    }

    private Vehicle mapVehicle(ResultSet result) throws SQLException {
        Vehicle vehicle = new Vehicle();
        vehicle.setId(result.getInt("id"));
        vehicle.setBrand(result.getString("brand"));
        vehicle.setModel(result.getString("model"));
        vehicle.setRegistrationNumber(result.getString("registration_number"));
        vehicle.setYear(result.getInt("year"));
        vehicle.setMileage(result.getInt("mileage"));
        vehicle.setFuelType(result.getString("fuel_type"));

        Timestamp createdAt = result.getTimestamp("created_at");
        if (createdAt != null) {
            vehicle.setCreatedAt(createdAt.toLocalDateTime());
        }
        return vehicle;
    }
}
