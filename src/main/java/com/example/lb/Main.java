package com.example.lb;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

public class Main {
    // create once, shared by every client thread/connection
    private static final BackendServer server1 = new BackendServer("localhost", 8081);
    private static final BackendServer server2 = new BackendServer("localhost", 8083);
    private static final RoundRobinBalancer balancer = new RoundRobinBalancer(List.of(server1, server2));

    public static void main(String[] args) {

        boolean add = balancer.addServer(new BackendServer("localhost", 8082));
        System.out.println(add);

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

            if (targetServer == null) {
                String err = "HTTP/1.1 503 Service Unavailable\r\n" +
                        "Content-Length: 19\r\n" +
                        "Connection: close\r\n\r\n" +
                        "No healthy backends";
                output.write(err.getBytes(StandardCharsets.US_ASCII));
                return;
            }
            System.out.println("Routing: " + request.method() + " " + request.path() + " -> " + targetServer);

            // Forward request to the backend server
            String clientIp = client.getInetAddress().getHostAddress();
            forward(request, targetServer, input, output, clientIp);

        } catch (Exception e) {
            System.err.println("Error handling client: " + e.getMessage());
        }
    }

    private static void forward(HttpRequestParser.ParsedRequest request, BackendServer targetServer,
            InputStream clientInput, OutputStream clientOutput, String clientIp) throws IOException {
        // connect to the target server
        try (
                Socket server = new Socket(targetServer.getHost(), targetServer.getPort());
                InputStream serverInput = server.getInputStream();
                OutputStream serverOutput = server.getOutputStream();) {

            // rebuild the request
            StringBuilder requestBuilder = new StringBuilder();
            requestBuilder.append(request.method()).append(" ").append(request.path()).append(" ")
                    .append(request.version()).append("\r\n");

            int contentLength = 0;
            for (Map.Entry<String, String> header : request.headers().entrySet()) {
                String name = header.getKey();
                String value = header.getValue();

                if (name.equalsIgnoreCase("Connection")) {
                    continue; // build oue=r own connection header
                }
                if (name.equalsIgnoreCase("Content-Length")) {
                    contentLength = Integer.parseInt(value);
                }
                requestBuilder.append(name).append(": ").append(value).append("\r\n");
            }

            requestBuilder.append("X-Forwarded-For: ").append(clientIp).append("\r\n");
            requestBuilder.append("Connection: close\r\n");
            requestBuilder.append("\r\n");

            serverOutput.write(requestBuilder.toString().getBytes(StandardCharsets.US_ASCII));

            // copy the request body for POST/PUT
            byte[] buffer = new byte[8192];
            int remaining = contentLength;

            while (remaining > 0) {
                int read = clientInput.read(buffer, 0, Math.min(buffer.length, remaining));
                if (read == -1) {
                    break;
                }
                serverOutput.write(buffer, 0, read);
                remaining -= read;
            }
            serverOutput.flush(); // to dump the remaining buffer data to the server

            // read the response back from the server
            serverInput.transferTo(clientOutput);
            clientOutput.flush();
        }
    }
}