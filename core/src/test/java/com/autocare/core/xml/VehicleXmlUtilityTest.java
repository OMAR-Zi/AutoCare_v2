package com.autocare.core.xml;

import org.junit.jupiter.api.Test;
import org.w3c.dom.Document;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class VehicleXmlUtilityTest {
    @Test
    void validatesVehicleXmlAndExecutesXPathQueries() throws Exception {
        Path xml = Path.of("../xml/vehicle.xml");
        Path xsd = Path.of("../xml/vehicle.xsd");
        if (!Files.exists(xml)) {
            xml = Path.of("xml/vehicle.xml");
            xsd = Path.of("xml/vehicle.xsd");
        }

        List<String> errors = new ArrayList<>();
        assertTrue(VehicleXmlUtility.validate(xml.toFile(), xsd.toFile(), errors), errors.toString());

        Document document = VehicleXmlUtility.load(xml.toFile());
        assertTrue(VehicleXmlUtility.getMaintenanceCategories(document).contains("Brakes"));
        assertFalse(VehicleXmlUtility.getExpensiveMaintenance(document).isEmpty());
    }

    @Test
    void rejectsInvalidFuelType() throws Exception {
        Path xsd = Path.of("../xml/vehicle.xsd");
        if (!Files.exists(xsd)) {
            xsd = Path.of("xml/vehicle.xsd");
        }
        Path xml = Files.createTempFile("invalid-vehicle", ".xml");
        Files.writeString(xml, """
            <?xml version="1.0"?>
            <vehicle id="1">
              <brand>Toyota</brand><model>Corolla</model>
              <registrationNumber>ABC-101</registrationNumber><year>2021</year>
              <mileage>1000</mileage><fuelType>Nuclear</fuelType>
              <maintenances>
                <maintenance id="1"><category>Tires</category><description>Rotation</description>
                <maintenanceDate>2026-12-01</maintenanceDate><mileage>1000</mileage><cost>50.00</cost>
                </maintenance>
              </maintenances>
            </vehicle>
            """);

        List<String> errors = new ArrayList<>();
        assertFalse(VehicleXmlUtility.validate(xml.toFile(), xsd.toFile(), errors));
        Files.deleteIfExists(xml);
    }
}
