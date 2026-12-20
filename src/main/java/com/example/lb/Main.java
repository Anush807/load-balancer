package com.example.lb;

import java.io.IOException;
import java.io.InputStream;
import java.net.ServerSocket;
import java.net.Socket;

public class Main {

    public static void main(String[] args) {

        try (ServerSocket server = new ServerSocket(8000)) {

            System.out.println("Load Balancer started on port 8000");

            while (true) {

                // Accept incoming client connection
                Socket client = server.accept();

                System.out.println("Client connected: "
                        + client.getInetAddress());

                // Get raw HTTP input
                InputStream in = client.getInputStream();

                // Pass input to Parser
                HttpRequestParser.ParsedRequest request = HttpRequestParser.parse(in);
                System.out.println("Parsed: " + request.method() + " " + request.path());
                System.out.println("Headers: " + request.headers());

                client.close();
            }

        } catch (IOException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}