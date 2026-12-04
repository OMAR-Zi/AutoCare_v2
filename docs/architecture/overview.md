# AutoCare Architecture

## Components

1. **Desktop client** — JavaFX presentation. Uses REST for resources and SOAP for calculations.
2. **REST service** — Jersey/JAX-RS resources, validation, DTO mapping, and HTTP status handling.
3. **SOAP service** — JAX-WS endpoint, WSDL, JAXB response objects, and cost calculations.
4. **Core** — vehicles and maintenance models, DAO interfaces, JDBC implementations, database configuration.
5. **XML utilities** — XSD validation and JAXP XPath independent of REST and SOAP.
6. **MySQL** — vehicle and maintenance persistence.

## Request flow

```mermaid
flowchart LR
    FX[JavaFX client] -->|HTTP JSON| REST[Jersey REST API]
    FX -->|SOAP XML / WSDL| SOAP[Maintenance calculation service]
    REST --> SERVICE[REST services]
    SOAP --> CALC[Calculation implementation]
    SERVICE --> DAO[DAO layer]
    CALC --> DAO
    DAO --> DB[(MySQL)]
```

## Concept mapping

- XML/XSD: independent maintenance document representation and validation
- XPath: queries over maintenance XML
- SOAP/WSDL/JAXB: calculation contract and XML serialization
- REST/HTTP/JSON: CRUD resource communication
- SOA: independent replaceable service modules
- JDBC: relational persistence behind service boundaries
