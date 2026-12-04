# Car Maintenance Management System

A Java 17 SOA mini-project for vehicle and maintenance management. The system separates database persistence, REST resource management, SOAP calculations, XML processing, and a JavaFX desktop client.

## Features

- Vehicle and maintenance CRUD through REST
- Vehicle maintenance history and cost totals
- SOAP calculations by vehicle and date period
- JAXB-annotated SOAP response objects and WSDL contract
- XSD validation and JAXP XPath queries
- JavaFX dashboard-style desktop client
- MariaDB persistence using JDBC and prepared statements

## Architecture

```text
JavaFX desktop client
  ├── REST (Jersey/JAX-RS) → REST resources → services → DAO → MariaDB
  └── SOAP (JAX-WS)        → calculation endpoint → DAO → MariaDB

XML document → XSD validation and XPath (independent of REST/JSON)
```

Modules:

- `core`: models, database configuration, JDBC DAOs
- `rest-service`: Jersey REST API
- `soap-service`: Jakarta JAX-WS SOAP service
- `desktop-client`: JavaFX application
- `xml`: XML document and XSD
- `database`: MariaDB-compatible SQL schema and sample data

## Requirements

- Java 17
- Maven 3.8+
- MariaDB 10.3+
- JavaFX runtime

The system was designed for Java 17 with Jakarta APIs; do not mix `javax.*` JAX-RS/JAX-WS APIs with Jakarta APIs.

## Database setup

Create the database and sample data:

```bash
sudo systemctl unmask mariadb
sudo systemctl start mariadb
sudo mysql < database/schema.sql
sudo mysql autocare_db < database/sample_data.sql
sudo mysql -e "CREATE USER IF NOT EXISTS 'autocare_app'@'localhost' IDENTIFIED BY 'autocare_app_pass'; GRANT ALL PRIVILEGES ON autocare_db.* TO 'autocare_app'@'localhost'; FLUSH PRIVILEGES;"
```

Copy the example properties or use environment variables:

```bash
cp core/src/main/resources/application.properties.example core/src/main/resources/application.properties
```

Set these environment variables before starting REST or SOAP:

```bash
export DB_URL='jdbc:mariadb://localhost:3306/autocare_db?useSSL=false&serverTimezone=UTC'
export DB_USER='autocare_app'
export DB_PASSWORD='autocare_app_pass'
export JAVA_HOME=/usr/lib/jvm/java-17-openjdk-17.0.6.0.9-0.3.ea.el8.x86_64
export PATH="$JAVA_HOME/bin:$PATH"
```

## Build and test

```bash
mvn clean test
```

## Run services

REST:

```bash
mvn -pl rest-service -am package
java -jar rest-service/target/rest-service-1.0.0-SNAPSHOT.jar
```

REST base URL: `http://localhost:8080/api`

SOAP:

```bash
mvn -pl soap-service -am package
java -jar soap-service/target/soap-service-1.0.0-SNAPSHOT.jar
```

SOAP endpoint: `http://localhost:8181/ws/maintenance`

WSDL: `http://localhost:8181/ws/maintenance?wsdl`

## REST endpoints

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/vehicles` | List vehicles |
| GET | `/api/vehicles/{id}` | Get a vehicle |
| POST | `/api/vehicles` | Create a vehicle |
| PUT | `/api/vehicles/{id}` | Update a vehicle |
| DELETE | `/api/vehicles/{id}` | Delete a vehicle |
| GET | `/api/maintenances` | List maintenance records |
| GET | `/api/maintenances/{id}` | Get a maintenance record |
| GET | `/api/vehicles/{id}/maintenances` | Vehicle maintenance history |
| POST | `/api/maintenances` | Create a maintenance record |
| PUT | `/api/maintenances/{id}` | Update a maintenance record |
| DELETE | `/api/maintenances/{id}` | Delete a maintenance record |

## SOAP operations

- `calculateTotalMaintenanceCost(vehicleId)`
- `calculateMaintenanceCostByPeriod(vehicleId, startDate, endDate)`
- `generateMaintenanceSummary(vehicleId)`

Generate a client proxy after starting the SOAP server:

```bash
wsimport -keep -p com.autocare.soap.client \
  -s soap-service/src/main/java \
  http://localhost:8181/ws/maintenance?wsdl
```

Generate the desktop SOAP proxy:

```bash
mvn -pl desktop-client generate-sources
```

The Maven JAX-WS plugin reads `desktop-client/src/main/resources/wsdl/maintenance.wsdl` and `maintenance.xsd`, then generates classes under `com.autocare.desktop.soap.client`. The JavaFX SOAP tab uses this proxy for:

- Total maintenance cost
- Maintenance cost by date period
- Maintenance summary

The endpoint also supports manual testing with SoapUI. The proxy package should then be used by SOAP-aware desktop code instead of calling implementation classes directly.

## XML

Validate and execute XPath queries:

```bash
java -cp core/target/classes com.autocare.core.xml.VehicleXmlUtility xml/vehicle.xml xml/vehicle.xsd
```

The utility:

1. validates `xml/vehicle.xml` against `xml/vehicle.xsd`
2. prints the brand
3. prints maintenance categories
4. finds maintenance costing more than 100
5. finds operations for a category
6. prints the most recent maintenance operation

## JavaFX client

```bash
mvn -pl desktop-client org.openjfx:javafx-maven-plugin:0.0.8:run
```

The desktop client never connects directly to MariaDB. It uses REST for CRUD and SOAP for calculations.

## Test tools

- Postman: test REST CRUD and HTTP status codes
- SoapUI: test WSDL operations and SOAP faults
- JUnit: unit-test REST, SOAP, XML, configuration and desktop form validation behavior

## SOAP/REST and middleware concepts

SOA separates capabilities into network-exposed services. REST uses HTTP resources and verbs, while SOAP uses XML envelopes and a formal WSDL contract. REST is generally simpler and supports JSON, whereas SOAP provides a strongly described contract and standardized message/fault structure. RMI is Java-specific and exposes Java object methods, while CORBA is language-independent and uses IDL and an ORB; both differ from HTTP-oriented REST and SOAP service interoperability.
