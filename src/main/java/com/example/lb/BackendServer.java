package com.example.lb;

public class BackendServer {
   private final String host;
   private final int port;
   private volatile boolean healthy = true;


    public BackendServer(String host, int port) {
        this.host = host;
        this.port = port;
    }

    public String getHost() {
        return host;
    }

    public int getPort() {
        return port;
    }

    public boolean isHealthy() {
        return healthy;
    }
    public void setHealthy(boolean healthy) {
        this.healthy = healthy;
    }

    @Override
    public String toString() {
        return host + ":" + port;
    }
}