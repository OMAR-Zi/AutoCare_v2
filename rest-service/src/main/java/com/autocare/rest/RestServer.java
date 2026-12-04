package com.autocare.rest;

import java.net.URI;
import org.glassfish.grizzly.http.server.HttpServer;
import org.glassfish.jersey.grizzly2.httpserver.GrizzlyHttpServerFactory;

public final class RestServer {
    public static void main(String[] args) throws Exception {
        String port = System.getProperty("rest.port", "8080");
        URI baseUri = URI.create("http://0.0.0.0:" + port + "/");

        HttpServer server = GrizzlyHttpServerFactory.createHttpServer(baseUri, new RestApplication());
        Runtime.getRuntime().addShutdownHook(new Thread(server::shutdownNow));

        try {
            server.start();
            System.out.println("AutoCare REST API is running at http://localhost:" + port + "/api");
            Thread.currentThread().join();
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
        } finally {
            server.shutdownNow();
        }
    }
}
