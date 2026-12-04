package com.autocare.desktop;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import javafx.application.Application;
import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.DialogPane;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import java.util.LinkedHashMap;
import java.util.Map;

public class AutoCareApplication extends Application {
    private final RestClient restClient = new RestClient();
    private final SoapClient soapClient = new SoapClient();
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final TextArea status = new TextArea();

    @Override
    public void start(Stage stage) {
        TabPane tabs = new TabPane();
        tabs.getTabs().addAll(createDashboardTab(), createVehiclesTab(), createMaintenanceTab(), createSoapTab());

        BorderPane root = new BorderPane(tabs);
        status.setEditable(false);
        status.setPrefHeight(90);
        root.setBottom(status);

        Scene scene = new Scene(root, 1050, 680);
        var stylesheet = getClass().getResource("/autocare.css");
        if (stylesheet != null) {
            scene.getStylesheets().add(stylesheet.toExternalForm());
        }
        stage.setTitle("AutoCare - Maintenance Management");
        stage.setScene(scene);
        stage.show();
    }

    private Tab createDashboardTab() {
        Label vehicleCount = new Label("0");
        Label maintenanceCount = new Label("0");
        Label expenseTotal = new Label("0.00");
        Button refresh = new Button("Refresh Dashboard");

        HBox cards = new HBox(15,
            dashboardCard("Registered vehicles", vehicleCount),
            dashboardCard("Maintenance operations", maintenanceCount),
            dashboardCard("Maintenance expenses", expenseTotal));

        TableView<JsonNode> recentTable = new TableView<>();
        recentTable.getColumns().add(column("Date", "maintenanceDate"));
        recentTable.getColumns().add(column("Vehicle", "vehicleId"));
        recentTable.getColumns().add(column("Category", "category"));
        recentTable.getColumns().add(column("Description", "description"));
        recentTable.getColumns().add(column("Cost", "cost"));

        TableView<JsonNode> categoryTable = new TableView<>();
        categoryTable.getColumns().add(column("Category", "category"));
        categoryTable.getColumns().add(column("Expenses", "total"));

        TableView<JsonNode> reminderTable = new TableView<>();
        reminderTable.getColumns().add(column("Vehicle", "vehicleId"));
        reminderTable.getColumns().add(column("Category", "category"));
        reminderTable.getColumns().add(column("Due date", "nextDueDate"));
        reminderTable.getColumns().add(column("Due mileage", "nextDueMileage"));

        refresh.setOnAction(event -> run(() -> {
            JsonNode vehicles = restClient.get("/vehicles");
            JsonNode maintenances = restClient.get("/maintenances");
            java.math.BigDecimal total = java.math.BigDecimal.ZERO;
            Map<String, java.math.BigDecimal> categoryTotals = new LinkedHashMap<>();
            java.util.List<JsonNode> reminders = new java.util.ArrayList<>();

            for (JsonNode record : maintenances) {
                JsonNode cost = record.get("cost");
                java.math.BigDecimal costValue = java.math.BigDecimal.ZERO;
                if (cost != null && cost.isNumber()) {
                    costValue = java.math.BigDecimal.valueOf(cost.doubleValue());
                } else if (cost != null && !cost.isNull()) {
                    try {
                        costValue = new java.math.BigDecimal(cost.asText());
                    } catch (NumberFormatException ignored) {}
                }
                total = total.add(costValue);

                String categoryName = record.path("category").asText("Other");
                categoryTotals.merge(categoryName, costValue, java.math.BigDecimal::add);

                JsonNode dueDate = record.get("nextDueDate");
                if (dueDate != null && !dueDate.isNull() && !dueDate.asText().isBlank()) {
                    reminders.add(record);
                }
            }

            reminders.sort((left, right) -> left.path("nextDueDate").asText("")
                .compareTo(right.path("nextDueDate").asText("")));

            java.math.BigDecimal finalTotal = total;
            javafx.application.Platform.runLater(() -> {
                recentTable.getItems().clear();
                maintenances.forEach(recentTable.getItems()::add);

                categoryTable.getItems().clear();
                categoryTotals.forEach((name, amount) -> {
                    var node = objectMapper.createObjectNode();
                    node.put("category", name);
                    node.put("total", amount.setScale(2, java.math.RoundingMode.HALF_UP).toPlainString());
                    categoryTable.getItems().add(node);
                });

                reminderTable.getItems().clear();
                reminders.forEach(reminderTable.getItems()::add);

                vehicleCount.setText(String.valueOf(vehicles.size()));
                maintenanceCount.setText(String.valueOf(maintenances.size()));
                expenseTotal.setText(finalTotal.setScale(2, java.math.RoundingMode.HALF_UP).toPlainString());
                setStatus("Dashboard refreshed.");
            });
        }));

        HBox lowerTables = new HBox(15,
            new VBox(8, new Label("Expenses by category"), categoryTable),
            new VBox(8, new Label("Upcoming maintenance"), reminderTable));

        VBox page = new VBox(15, cards, refresh,
            new Label("Recent maintenance"), recentTable,
            lowerTables);
        page.setPadding(new Insets(15));
        refresh.fire();
        return tab("Dashboard", page);
    }

    private VBox dashboardCard(String title, Label value) {
        Label titleLabel = new Label(title);
        value.getStyleClass().add("dashboard-value");
        VBox card = new VBox(6, titleLabel, value);
        card.getStyleClass().add("dashboard-card");
        return card;
    }

    private Tab createVehiclesTab() {
        TableView<JsonNode> table = new TableView<>();
        table.getColumns().add(column("ID", "id"));
        table.getColumns().add(column("Brand", "brand"));
        table.getColumns().add(column("Model", "model"));
        table.getColumns().add(column("Registration", "registrationNumber"));
        table.getColumns().add(column("Year", "year"));
        table.getColumns().add(column("Mileage", "mileage"));
        table.getColumns().add(column("Fuel", "fuelType"));

        Button refresh = new Button("Refresh");
        Button add = new Button("Add Vehicle");
        Button edit = new Button("Edit Selected");
        Button delete = new Button("Delete Selected");

        refresh.setOnAction(event -> run(() -> {
            JsonNode items = restClient.get("/vehicles");
            javafx.application.Platform.runLater(() -> {
                table.getItems().clear();
                items.forEach(table.getItems()::add);
                setStatus("Loaded " + items.size() + " vehicles.");
            });
        }));
        add.setOnAction(event -> promptVehicle(table, null));
        edit.setOnAction(event -> {
            JsonNode selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) {
                setStatus("Select a vehicle first.");
            } else {
                promptVehicle(table, selected);
            }
        });
        delete.setOnAction(event -> deleteVehicle(table));

        VBox page = new VBox(10, new HBox(10, refresh, add, edit, delete), table);
        page.setPadding(new Insets(15));
        refresh.fire();
        return tab("Vehicles", page);
    }

    private void promptVehicle(TableView<JsonNode> table, JsonNode existing) {
        Dialog<Map<String, Object>> dialog = new Dialog<>();
        dialog.setTitle(existing == null ? "Add Vehicle" : "Edit Vehicle");
        dialog.setHeaderText(existing == null ? "Enter vehicle information" : "Update vehicle information");

        DialogPane pane = dialog.getDialogPane();
        pane.getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        TextField brand = new TextField(existing == null ? "" : existing.path("brand").asText());
        TextField model = new TextField(existing == null ? "" : existing.path("model").asText());
        TextField registration = new TextField(existing == null ? "" : existing.path("registrationNumber").asText());
        TextField year = new TextField(existing == null ? "" : existing.path("year").asText());
        TextField mileage = new TextField(existing == null ? "" : existing.path("mileage").asText());
        ComboBox<String> fuelType = new ComboBox<>();
        fuelType.getItems().addAll("Petrol", "Diesel", "Hybrid", "Electric");
        fuelType.setValue(existing == null ? "Petrol" : existing.path("fuelType").asText("Petrol"));

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(15));
        grid.addRow(0, new Label("Brand:"), brand);
        grid.addRow(1, new Label("Model:"), model);
        grid.addRow(2, new Label("Registration:"), registration);
        grid.addRow(3, new Label("Year:"), year);
        grid.addRow(4, new Label("Mileage:"), mileage);
        grid.addRow(5, new Label("Fuel type:"), fuelType);
        pane.setContent(grid);

        dialog.setResultConverter(button -> {
            if (button != ButtonType.OK) return null;

            if (brand.getText().isBlank() || model.getText().isBlank()
                    || registration.getText().isBlank() || year.getText().isBlank()
                    || mileage.getText().isBlank()) {
                throw new IllegalArgumentException("All vehicle fields are required.");
            }

            int vehicleYear;
            int vehicleMileage;
            try {
                vehicleYear = Integer.parseInt(year.getText().trim());
                vehicleMileage = Integer.parseInt(mileage.getText().trim());
            } catch (NumberFormatException exception) {
                throw new IllegalArgumentException("Year and mileage must be numbers.");
            }
            if (vehicleYear < 1886 || vehicleYear > 2100) {
                throw new IllegalArgumentException("Year must be between 1886 and 2100.");
            }
            if (vehicleMileage < 0) {
                throw new IllegalArgumentException("Mileage must be non-negative.");
            }

            Map<String, Object> payload = new LinkedHashMap<>();
            payload.put("brand", brand.getText().trim());
            payload.put("model", model.getText().trim());
            payload.put("registrationNumber", registration.getText().trim());
            payload.put("year", vehicleYear);
            payload.put("mileage", vehicleMileage);
            payload.put("fuelType", fuelType.getValue());
            return payload;
        });

        dialog.showAndWait().ifPresent(payload -> run(() -> {
            try {
                String json = objectMapper.writeValueAsString(payload);
                if (existing == null) {
                    restClient.post("/vehicles", json);
                    setStatus("Vehicle created successfully.");
                } else {
                    restClient.put("/vehicles/" + existing.path("id").asInt(), json);
                    setStatus("Vehicle updated successfully.");
                }
                JsonNode items = restClient.get("/vehicles");
                javafx.application.Platform.runLater(() -> {
                    table.getItems().clear();
                    items.forEach(table.getItems()::add);
                });
            } catch (IllegalArgumentException exception) {
                javafx.application.Platform.runLater(() ->
                    new Alert(Alert.AlertType.ERROR, exception.getMessage()).showAndWait());
            }
        }));
    }

    private void deleteVehicle(TableView<JsonNode> table) {
        JsonNode selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            setStatus("Select a vehicle first.");
            return;
        }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
            "Delete vehicle " + selected.path("registrationNumber").asText() + "?");
        confirm.showAndWait().filter(response -> response == ButtonType.OK).ifPresent(response ->
            run(() -> {
                restClient.delete("/vehicles/" + selected.path("id").asInt());
                javafx.application.Platform.runLater(() -> {
                    table.getItems().remove(selected);
                    setStatus("Vehicle deleted successfully.");
                });
            }));
    }

    private Tab createMaintenanceTab() {
        TableView<JsonNode> table = new TableView<>();
        table.getColumns().add(column("ID", "id"));
        table.getColumns().add(column("Vehicle", "vehicleId"));
        table.getColumns().add(column("Category", "category"));
        table.getColumns().add(column("Description", "description"));
        table.getColumns().add(column("Date", "maintenanceDate"));
        table.getColumns().add(column("Mileage", "mileage"));
        table.getColumns().add(column("Cost", "cost"));

        Button refresh = new Button("Refresh");
        Button add = new Button("Add Maintenance");
        Button edit = new Button("Edit Selected");
        Button delete = new Button("Delete Selected");

        refresh.setOnAction(event -> run(() -> {
            JsonNode items = restClient.get("/maintenances");
            javafx.application.Platform.runLater(() -> {
                table.getItems().clear();
                items.forEach(table.getItems()::add);
                setStatus("Loaded " + items.size() + " maintenance records.");
            });
        }));
        add.setOnAction(event -> promptMaintenance(table, null, refresh));
        edit.setOnAction(event -> {
            JsonNode selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) {
                setStatus("Select a maintenance record first.");
            } else {
                promptMaintenance(table, selected, refresh);
            }
        });
        delete.setOnAction(event -> {
            JsonNode selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) {
                setStatus("Select a maintenance record first.");
                return;
            }
            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Delete maintenance record " + selected.path("id").asInt() + "?");
            confirm.showAndWait().filter(response -> response == ButtonType.OK).ifPresent(response ->
                run(() -> {
                    restClient.delete("/maintenances/" + selected.path("id").asInt());
                    setStatus("Maintenance deleted successfully.");
                    refresh.fire();
                }));
        });

        VBox page = new VBox(10, new HBox(10, refresh, add, edit, delete), table);
        page.setPadding(new Insets(15));
        refresh.fire();
        return tab("Maintenance", page);
    }

    private void promptMaintenance(TableView<JsonNode> table, JsonNode existing, Button refresh) {
        Dialog<Map<String, Object>> dialog = new Dialog<>();
        dialog.setTitle(existing == null ? "Add Maintenance" : "Edit Maintenance");
        dialog.setHeaderText(existing == null ? "Enter maintenance information" : "Update maintenance information");

        DialogPane pane = dialog.getDialogPane();
        pane.getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        TextField vehicleId = new TextField(existing == null ? "1" : existing.path("vehicleId").asText());
        ComboBox<String> category = new ComboBox<>();
        category.getItems().addAll("Oil change", "Tires", "Brakes", "Battery", "Engine", "Inspection", "Other");
        category.setEditable(true);
        category.setValue(existing == null ? "Oil change" : existing.path("category").asText("Oil change"));
        TextArea description = new TextArea(existing == null ? "" : existing.path("description").asText());
        description.setPrefRowCount(3);
        TextField maintenanceDate = new TextField(existing == null ? "2026-12-01" : existing.path("maintenanceDate").asText());
        TextField mileage = new TextField(existing == null ? "" : existing.path("mileage").asText());
        TextField cost = new TextField(existing == null ? "" : existing.path("cost").asText());
        TextField nextDueMileage = new TextField(existing == null ? "" : existing.path("nextDueMileage").asText());
        TextField nextDueDate = new TextField(existing == null ? "" : existing.path("nextDueDate").asText());

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(15));
        grid.addRow(0, new Label("Vehicle ID:"), vehicleId);
        grid.addRow(1, new Label("Category:"), category);
        grid.addRow(2, new Label("Description:"), description);
        grid.addRow(3, new Label("Maintenance date:"), maintenanceDate);
        grid.addRow(4, new Label("Mileage:"), mileage);
        grid.addRow(5, new Label("Cost:"), cost);
        grid.addRow(6, new Label("Next due mileage:"), nextDueMileage);
        grid.addRow(7, new Label("Next due date:"), nextDueDate);
        pane.setContent(grid);

        dialog.setResultConverter(button -> {
            if (button != ButtonType.OK) return null;

            if (vehicleId.getText().isBlank() || category.getValue() == null
                    || category.getValue().isBlank() || description.getText().isBlank()
                    || maintenanceDate.getText().isBlank() || mileage.getText().isBlank()
                    || cost.getText().isBlank()) {
                throw new IllegalArgumentException("Vehicle, category, description, date, mileage and cost are required.");
            }

            try {
                int parsedVehicleId = Integer.parseInt(vehicleId.getText().trim());
                int parsedMileage = Integer.parseInt(mileage.getText().trim());
                java.math.BigDecimal parsedCost = new java.math.BigDecimal(cost.getText().trim());
                java.time.LocalDate parsedMaintenanceDate = java.time.LocalDate.parse(maintenanceDate.getText().trim());

                if (parsedVehicleId <= 0 || parsedMileage < 0 || parsedCost.signum() < 0) {
                    throw new IllegalArgumentException("Vehicle and mileage must be positive/non-negative, and cost must be non-negative.");
                }

                Map<String, Object> payload = new LinkedHashMap<>();
                payload.put("vehicleId", parsedVehicleId);
                payload.put("category", category.getValue().trim());
                payload.put("description", description.getText().trim());
                payload.put("maintenanceDate", parsedMaintenanceDate.toString());
                payload.put("mileage", parsedMileage);
                payload.put("cost", parsedCost);

                if (!nextDueMileage.getText().isBlank()) {
                    int parsedNextMileage = Integer.parseInt(nextDueMileage.getText().trim());
                    if (parsedNextMileage < 0) {
                        throw new IllegalArgumentException("Next due mileage must be non-negative.");
                    }
                    payload.put("nextDueMileage", parsedNextMileage);
                }
                if (!nextDueDate.getText().isBlank()) {
                    payload.put("nextDueDate", java.time.LocalDate.parse(nextDueDate.getText().trim()).toString());
                }
                return payload;
            } catch (NumberFormatException exception) {
                throw new IllegalArgumentException("Vehicle ID, mileage and cost must use valid numbers.");
            } catch (java.time.format.DateTimeParseException exception) {
                throw new IllegalArgumentException("Dates must use YYYY-MM-DD format.");
            }
        });

        dialog.showAndWait().ifPresent(payload -> run(() -> {
            try {
                String json = objectMapper.writeValueAsString(payload);
                if (existing == null) {
                    restClient.post("/maintenances", json);
                    setStatus("Maintenance created successfully.");
                } else {
                    restClient.put("/maintenances/" + existing.path("id").asInt(), json);
                    setStatus("Maintenance updated successfully.");
                }
                refresh.fire();
            } catch (Exception exception) {
                javafx.application.Platform.runLater(() ->
                    new Alert(Alert.AlertType.ERROR, exception.getMessage()).showAndWait());
            }
        }));
    }

    private Tab createSoapTab() {
        TextField vehicleId = new TextField("1");
        vehicleId.setPrefWidth(70);
        TextField startDate = new TextField("2026-01-01");
        TextField endDate = new TextField("2026-12-31");
        TextArea result = new TextArea();
        result.setEditable(false);

        Button total = new Button("Total cost");
        Button period = new Button("Cost by period");
        Button summary = new Button("Maintenance summary");

        total.setOnAction(event -> run(() -> {
            int id = FormValidator.parsePositiveInt(vehicleId.getText(), "Vehicle ID");
            var value = soapClient.calculateTotalMaintenanceCost(id);
            javafx.application.Platform.runLater(() -> {
                result.setText("Vehicle ID: " + value.getVehicleId()
                    + "\nMaintenance count: " + value.getMaintenanceCount()
                    + "\nTotal cost: " + value.getTotalCost());
                setStatus("SOAP total-cost calculation completed.");
            });
        }));

        period.setOnAction(event -> run(() -> {
            int id = FormValidator.parsePositiveInt(vehicleId.getText(), "Vehicle ID");
            java.time.LocalDate start = FormValidator.parseDate(startDate.getText(), "Start date");
            java.time.LocalDate end = FormValidator.parseDate(endDate.getText(), "End date");
            if (start.isAfter(end)) throw new IllegalArgumentException("Start date must not be after end date.");
            var value = soapClient.calculateMaintenanceCostByPeriod(id, start.toString(), end.toString());
            javafx.application.Platform.runLater(() -> {
                result.setText("Vehicle ID: " + value.getVehicleId()
                    + "\nPeriod: " + value.getStartDate() + " to " + value.getEndDate()
                    + "\nMaintenance count: " + value.getMaintenanceCount()
                    + "\nTotal cost: " + value.getTotalCost());
                setStatus("SOAP period-cost calculation completed.");
            });
        }));

        summary.setOnAction(event -> run(() -> {
            int id = FormValidator.parsePositiveInt(vehicleId.getText(), "Vehicle ID");
            var value = soapClient.generateMaintenanceSummary(id);
            javafx.application.Platform.runLater(() -> {
                result.setText("Vehicle: " + value.getBrand() + " " + value.getModel()
                    + " (" + value.getRegistrationNumber() + ")"
                    + "\nMaintenance count: " + value.getMaintenanceCount()
                    + "\nTotal cost: " + value.getTotalCost()
                    + "\nMost recent date: " + value.getMostRecentMaintenanceDate()
                    + "\nMost recent category: " + value.getMostRecentMaintenanceCategory());
                setStatus("SOAP maintenance summary completed.");
            });
        }));

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.addRow(0, new Label("Vehicle ID:"), vehicleId);
        grid.addRow(1, new Label("Start date:"), startDate);
        grid.addRow(2, new Label("End date:"), endDate);

        VBox page = new VBox(10, grid, new HBox(10, total, period, summary),
            new Label("SOAP result"), result);
        page.setPadding(new Insets(15));
        return tab("SOAP Calculations", page);
    }

    private TableColumn<JsonNode, String> column(String title, String field) {
        TableColumn<JsonNode, String> column = new TableColumn<>(title);
        column.setCellValueFactory(value ->
            new SimpleStringProperty(value.getValue().path(field).asText("")));
        return column;
    }

    private Tab tab(String title, javafx.scene.Node content) {
        Tab tab = new Tab(title, content);
        tab.setClosable(false);
        return tab;
    }

    private void run(ThrowingAction action) {
        new Thread(() -> {
            try {
                action.run();
            } catch (Exception exception) {
                javafx.application.Platform.runLater(() -> setStatus("Error: " + exception.getMessage()));
            }
        }).start();
    }

    private void setStatus(String message) {
        javafx.application.Platform.runLater(() -> status.setText(message));
    }

    @FunctionalInterface
    private interface ThrowingAction {
        void run() throws Exception;
    }

    public static void main(String[] args) {
        launch(args);
    }
}
