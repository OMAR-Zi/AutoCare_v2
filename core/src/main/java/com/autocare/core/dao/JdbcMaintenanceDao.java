package com.autocare.core.dao;

import com.autocare.core.db.DatabaseConnection;
import com.autocare.core.model.Maintenance;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class JdbcMaintenanceDao implements MaintenanceDao {
    private static final String SELECT_COLUMNS =
        "SELECT id, vehicle_id, category, description, maintenance_date, mileage, cost, "
      + "next_due_mileage, next_due_date FROM maintenance";

    @Override
    public List<Maintenance> findAll() {
        String sql = SELECT_COLUMNS + " ORDER BY maintenance_date DESC, id DESC";
        List<Maintenance> records = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            while (result.next()) {
                records.add(mapMaintenance(result));
            }
            return records;
        } catch (SQLException exception) {
            throw new DataAccessException("Unable to retrieve maintenance records", exception);
        }
    }

    @Override
    public Optional<Maintenance> findById(int id) {
        String sql = SELECT_COLUMNS + " WHERE id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? Optional.of(mapMaintenance(result)) : Optional.empty();
            }
        } catch (SQLException exception) {
            throw new DataAccessException("Unable to retrieve maintenance record " + id, exception);
        }
    }

    @Override
    public List<Maintenance> findByVehicleId(int vehicleId) {
        String sql = SELECT_COLUMNS
                   + " WHERE vehicle_id = ? ORDER BY maintenance_date DESC, id DESC";
        List<Maintenance> records = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, vehicleId);
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    records.add(mapMaintenance(result));
                }
            }
            return records;
        } catch (SQLException exception) {
            throw new DataAccessException(
                "Unable to retrieve maintenance records for vehicle " + vehicleId,
                exception
            );
        }
    }

    @Override
    public Maintenance create(Maintenance maintenance) {
        String sql = "INSERT INTO maintenance (vehicle_id, category, description, maintenance_date, "
                   + "mileage, cost, next_due_mileage, next_due_date) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            setMaintenanceParameters(statement, maintenance);
            statement.executeUpdate();

            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    maintenance.setId(keys.getInt(1));
                }
            }
            return maintenance;
        } catch (SQLException exception) {
            throw new DataAccessException("Unable to create maintenance record", exception);
        }
    }

    @Override
    public boolean update(Maintenance maintenance) {
        if (maintenance.getId() == null) {
            throw new IllegalArgumentException("Maintenance ID is required for update");
        }

        String sql = "UPDATE maintenance SET vehicle_id = ?, category = ?, description = ?, "
                   + "maintenance_date = ?, mileage = ?, cost = ?, next_due_mileage = ?, next_due_date = ? "
                   + "WHERE id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            setMaintenanceParameters(statement, maintenance);
            statement.setInt(9, maintenance.getId());
            return statement.executeUpdate() == 1;
        } catch (SQLException exception) {
            throw new DataAccessException(
                "Unable to update maintenance record " + maintenance.getId(),
                exception
            );
        }
    }

    @Override
    public boolean deleteById(int id) {
        String sql = "DELETE FROM maintenance WHERE id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);
            return statement.executeUpdate() == 1;
        } catch (SQLException exception) {
            throw new DataAccessException("Unable to delete maintenance record " + id, exception);
        }
    }

    private void setMaintenanceParameters(PreparedStatement statement, Maintenance maintenance)
            throws SQLException {
        statement.setInt(1, maintenance.getVehicleId());
        statement.setString(2, maintenance.getCategory());
        statement.setString(3, maintenance.getDescription());
        statement.setDate(4, Date.valueOf(maintenance.getMaintenanceDate()));
        statement.setInt(5, maintenance.getMileage());
        statement.setBigDecimal(6, maintenance.getCost());

        if (maintenance.getNextDueMileage() == null) {
            statement.setNull(7, Types.INTEGER);
        } else {
            statement.setInt(7, maintenance.getNextDueMileage());
        }

        if (maintenance.getNextDueDate() == null) {
            statement.setNull(8, Types.DATE);
        } else {
            statement.setDate(8, Date.valueOf(maintenance.getNextDueDate()));
        }
    }

    private Maintenance mapMaintenance(ResultSet result) throws SQLException {
        Maintenance maintenance = new Maintenance();
        maintenance.setId(result.getInt("id"));
        maintenance.setVehicleId(result.getInt("vehicle_id"));
        maintenance.setCategory(result.getString("category"));
        maintenance.setDescription(result.getString("description"));

        Date maintenanceDate = result.getDate("maintenance_date");
        if (maintenanceDate != null) {
            maintenance.setMaintenanceDate(maintenanceDate.toLocalDate());
        }

        maintenance.setMileage(result.getInt("mileage"));
        maintenance.setCost(result.getBigDecimal("cost"));

        int nextDueMileage = result.getInt("next_due_mileage");
        maintenance.setNextDueMileage(result.wasNull() ? null : nextDueMileage);

        Date nextDueDate = result.getDate("next_due_date");
        maintenance.setNextDueDate(nextDueDate == null ? null : nextDueDate.toLocalDate());
        return maintenance;
    }
}
