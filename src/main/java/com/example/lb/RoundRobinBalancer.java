package com.example.lb;

import java.util.List;
import java.util.concurrent.locks.ReentrantLock;

public class RoundRobinBalancer {
    private final List<BackendServer> backendServers;
    private final ReentrantLock lock = new ReentrantLock();
    private int currentIndex = 0;

    public RoundRobinBalancer(List<BackendServer> backendServers) {
        if(backendServers == null || backendServers.isEmpty()) {
            throw new IllegalArgumentException("Backend servers list cannot be null or empty");
        }
        this.backendServers = List.copyOf(backendServers);
    }

    public BackendServer getNextServer() {
        lock.lock();
        try {
            int total = backendServers.size();

            for(int i = 0; i < total; i++) {
                BackendServer candidate = backendServers.get(currentIndex);
                currentIndex = (currentIndex + 1) % total;

                if(candidate.isHealthy()) {
                    return candidate;
                }
            }
            return null; // No healthy servers available

        }finally {
            lock.unlock();
        }
    }
}