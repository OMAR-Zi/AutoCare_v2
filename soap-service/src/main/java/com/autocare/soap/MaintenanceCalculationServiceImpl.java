package com.autocare.soap;

import com.autocare.core.dao.JdbcMaintenanceDao;
import com.autocare.core.dao.JdbcVehicleDao;
import com.autocare.core.dao.MaintenanceDao;
import com.autocare.core.dao.VehicleDao;
import com.autocare.core.model.Maintenance;
import com.autocare.core.model.Vehicle;
import com.autocare.soap.dto.CostSummary;
import com.autocare.soap.dto.MaintenanceSummary;
import com.autocare.soap.dto.PeriodCostSummary;
import jakarta.jws.WebService;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

@WebService(
    serviceName = "MaintenanceCalculationService",
    portName = "MaintenanceCalculationServicePort",
    targetNamespace = "http://soap.autocare.com/",
    endpointInterface = "com.autocare.soap.MaintenanceCalculationService"
)
public class MaintenanceCalculationServiceImpl implements MaintenanceCalculationService {
    private final MaintenanceDao maintenanceDao;
    private final VehicleDao vehicleDao;

    public MaintenanceCalculationServiceImpl() {
        this(new JdbcMaintenanceDao(), new JdbcVehicleDao());
    }

    public MaintenanceCalculationServiceImpl(MaintenanceDao maintenanceDao, VehicleDao vehicleDao) {
        this.maintenanceDao = maintenanceDao;
        this.vehicleDao = vehicleDao;
    }

    @Override
    public CostSummary calculateTotalMaintenanceCost(int vehicleId) {
        Vehicle vehicle = requireVehicle(vehicleId);
        List<Maintenance> records = maintenanceDao.findByVehicleId(vehicle.getId());
        return new CostSummary(vehicleId, records.size(), sumCosts(records));
    }

    @Override
    public PeriodCostSummary calculateMaintenanceCostByPeriod(int vehicleId, String startDate, String endDate) {
        requireVehicle(vehicleId);
        LocalDate start;
        LocalDate end;
        try {
            start = LocalDate.parse(startDate);
            end = LocalDate.parse(endDate);
        } catch (DateTimeParseException | NullPointerException exception) {
            throw new IllegalArgumentException("Dates must use YYYY-MM-DD format");
        }
        if (start.isAfter(end)) {
            throw new IllegalArgumentException("Start date must not be after end date");
        }

        List<Maintenance> records = maintenanceDao.findByVehicleId(vehicleId).stream()
            .filter(record -> !record.getMaintenanceDate().isBefore(start)
                           && !record.getMaintenanceDate().isAfter(end))
            .toList();
        return new PeriodCostSummary(vehicleId, start.toString(), end.toString(),
                                     records.size(), sumCosts(records));
    }

    @Override
    public MaintenanceSummary generateMaintenanceSummary(int vehicleId) {
        Vehicle vehicle = requireVehicle(vehicleId);
        List<Maintenance> records = maintenanceDao.findByVehicleId(vehicleId);
        Maintenance latest = records.stream()
            .filter(record -> record.getMaintenanceDate() != null)
            .max((left, right) -> left.getMaintenanceDate().compareTo(right.getMaintenanceDate()))
            .orElse(null);

        return new MaintenanceSummary(
            vehicleId,
            vehicle.getBrand(),
            vehicle.getModel(),
            vehicle.getRegistrationNumber(),
            records.size(),
            sumCosts(records),
            latest == null ? null : latest.getMaintenanceDate().toString(),
            latest == null ? null : latest.getCategory()
        );
    }

    private Vehicle requireVehicle(int vehicleId) {
        if (vehicleId <= 0) {
            throw new IllegalArgumentException("Vehicle ID must be positive");
        }
        return vehicleDao.findById(vehicleId).orElseThrow(() ->
            new IllegalArgumentException("Vehicle not found: " + vehicleId));
    }

    private BigDecimal sumCosts(List<Maintenance> records) {
        return records.stream()
            .map(Maintenance::getCost)
            .filter(cost -> cost != null)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
