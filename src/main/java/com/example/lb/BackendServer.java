package com.example.lb;

import java.util.Objects;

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

    @Override 
    public boolean equals(Object o) {
        if(this == o) {
            return true; //same object
        }
        if(o == null || getClass() != o.getClass()) {
            return false;
        }
        BackendServer other = (BackendServer) o;
        return port == other.port && host.equals(other.host);
    }   

    @Override
    public int hashCode() {
        return Objects.hash(host, port);
    }
}