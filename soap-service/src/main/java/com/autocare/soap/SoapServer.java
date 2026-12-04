package com.autocare.soap;

import com.sun.net.httpserver.HttpServer;
import jakarta.xml.ws.Endpoint;
import java.net.InetSocketAddress;

public final class SoapServer {
    public static void main(String[] args) throws Exception {
        int port = Integer.parseInt(System.getProperty("soap.port", "8181"));
        HttpServer httpServer = HttpServer.create(new InetSocketAddress("0.0.0.0", port), 0);

        Endpoint endpoint = Endpoint.create(new MaintenanceCalculationServiceImpl());
        endpoint.publish(httpServer.createContext("/ws/maintenance"));

        httpServer.start();
        System.out.println("SOAP service published at http://localhost:" + port
            + "/ws/maintenance");
        System.out.println("WSDL: http://localhost:" + port
            + "/ws/maintenance?wsdl");

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            endpoint.stop();
            httpServer.stop(0);
        }));

        Thread.currentThread().join();
    }
}
