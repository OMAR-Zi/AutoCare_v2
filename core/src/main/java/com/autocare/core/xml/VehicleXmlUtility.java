package com.autocare.core.xml;

import org.w3c.dom.Document;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;
import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.stream.StreamSource;
import javax.xml.validation.Schema;
import javax.xml.validation.SchemaFactory;
import javax.xml.xpath.XPath;
import javax.xml.xpath.XPathConstants;
import javax.xml.xpath.XPathFactory;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

public final class VehicleXmlUtility {
    private VehicleXmlUtility() {}

    public static boolean validate(File xmlFile, File xsdFile, List<String> errors)
            throws Exception {
        SchemaFactory factory = SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI);
        Schema schema = factory.newSchema(xsdFile);
        List<SAXException> violations = new ArrayList<>();
        javax.xml.validation.Validator validator = schema.newValidator();
        validator.setErrorHandler(new org.xml.sax.helpers.DefaultHandler() {
            @Override
            public void error(org.xml.sax.SAXParseException exception) throws SAXException {
                violations.add(exception);
            }
            @Override
            public void fatalError(org.xml.sax.SAXParseException exception) throws SAXException {
                violations.add(exception);
            }
        });
        try {
            validator.validate(new StreamSource(xmlFile));
        } catch (SAXException exception) {
            violations.add(exception);
        }
        for (SAXException violation : violations) {
            errors.add(violation.getMessage());
        }
        return violations.isEmpty();
    }

    public static Document load(File xmlFile) throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setNamespaceAware(true);
        return factory.newDocumentBuilder().parse(xmlFile);
    }

    public static String getBrand(Document document) throws Exception {
        return evaluate(document, "string(/vehicle/brand)");
    }

    public static List<String> getMaintenanceCategories(Document document) throws Exception {
        return nodeValues(document, "/vehicle/maintenances/maintenance/category");
    }

    public static List<String> getExpensiveMaintenance(Document document) throws Exception {
        return nodeValues(document,
            "/vehicle/maintenances/maintenance[cost > 100]/category | "
            + "/vehicle/maintenances/maintenance[cost > 100]/cost");
    }

    public static List<String> getMaintenanceForCategory(Document document, String category)
            throws Exception {
        XPath xpath = XPathFactory.newInstance().newXPath();
        String expression = "/vehicle/maintenances/maintenance[category='"
            + category.replace("'", "&apos;") + "']";
        NodeList nodes = (NodeList) xpath.evaluate(expression, document, XPathConstants.NODESET);
        List<String> values = new ArrayList<>();
        for (int i = 0; i < nodes.getLength(); i++) {
            values.add(nodes.item(i).getTextContent().replaceAll("\\s+", " ").trim());
        }
        return values;
    }

    public static String getMostRecentMaintenance(Document document) throws Exception {
        XPath xpath = XPathFactory.newInstance().newXPath();
        NodeList nodes = (NodeList) xpath.evaluate(
            "/vehicle/maintenances/maintenance", document, XPathConstants.NODESET);
        org.w3c.dom.Node latest = null;
        String latestDate = "";
        for (int i = 0; i < nodes.getLength(); i++) {
            org.w3c.dom.Node node = nodes.item(i);
            String date = xpath.evaluate("maintenanceDate", node);
            if (date.compareTo(latestDate) > 0) {
                latestDate = date;
                latest = node;
            }
        }
        return latest == null ? "" : latest.getTextContent().replaceAll("\\s+", " ").trim();
    }

    public static void printXPathResults(Document document) throws Exception {
        System.out.println("Vehicle brand: " + getBrand(document));
        System.out.println("Maintenance categories: " + getMaintenanceCategories(document));
        System.out.println("Maintenance over 100: " + getExpensiveMaintenance(document));
        System.out.println("Oil change operations: " + getMaintenanceForCategory(document, "Oil change"));
        System.out.println("Most recent maintenance: " + getMostRecentMaintenance(document));
    }

    private static String evaluate(Document document, String expression) throws Exception {
        XPath xpath = XPathFactory.newInstance().newXPath();
        return xpath.evaluate(expression, document);
    }

    private static List<String> nodeValues(Document document, String expression) throws Exception {
        XPath xpath = XPathFactory.newInstance().newXPath();
        NodeList nodes = (NodeList) xpath.evaluate(expression, document, XPathConstants.NODESET);
        List<String> values = new ArrayList<>();
        for (int i = 0; i < nodes.getLength(); i++) {
            values.add(nodes.item(i).getTextContent().trim());
        }
        return values;
    }

    public static void main(String[] args) throws Exception {
        File xml = new File(args.length > 0 ? args[0] : "xml/vehicle.xml");
        File xsd = new File(args.length > 1 ? args[1] : "xml/vehicle.xsd");
        List<String> errors = new ArrayList<>();
        boolean valid = validate(xml, xsd, errors);
        System.out.println("XML validation: " + (valid ? "VALID" : "INVALID"));
        if (!valid) {
            errors.forEach(error -> System.out.println("Validation error: " + error));
            return;
        }
        printXPathResults(load(xml));
    }
}
