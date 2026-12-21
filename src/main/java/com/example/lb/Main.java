package com.example.lb;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.List;

public class Main {
    // create once, shared by every client thread/connection
    private static final BackendServer server1 = new BackendServer("localhost", 8081);
    private static final BackendServer server2 = new BackendServer("localhost", 8082);
    private static final RoundRobinBalancer balancer = new RoundRobinBalancer(List.of(server1, server2));

    public static void main(String[] args) {

        try (ServerSocket server = new ServerSocket(8000)) {

            System.out.println("Load Balancer started on port 8000");

            while (true) {
                Socket client = server.accept();
                new Thread(() -> handleClient(client)).start();
            }

        } catch (IOException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void handleClient(Socket client) {
        // try with resources to ensure socket is closed

        try (
                client;
                InputStream input = client.getInputStream();
                OutputStream output = client.getOutputStream();) {
                System.out.println("Client connected: " + client.getInetAddress());

                HttpRequestParser.ParsedRequest request = HttpRequestParser.parse(input);
                System.out.println("Parsed: " + request.method() + " " + request.path());

                BackendServer targetServer = balancer.getNextServer();

                if(targetServer == null) {
                    String err = "HTTP/1.1 503 Service Unavailable\r\n" +
                             "Content-Length: 19\r\n" +
                             "Connection: close\r\n\r\n" +
                             "No healthy backends";
                output.write(err.getBytes(StandardCharsets.US_ASCII));
                return;
                }
                System.out.println("Routing: " + request.method() + " " + request.path() + " -> " + targetServer);

                //Forward request to the backend server


        } catch (Exception e) {
            System.err.println("Error handling client: " + e.getMessage());
        }
    }
}