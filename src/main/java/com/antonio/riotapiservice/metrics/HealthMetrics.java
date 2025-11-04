package com.antonio.riotapiservice.metrics;

import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.stereotype.Component;

import java.util.concurrent.atomic.AtomicInteger;

@Component
public class HealthMetrics {
    
    private final AtomicInteger healthStatus;
    
    public HealthMetrics(MeterRegistry meterRegistry) {
        this.healthStatus = new AtomicInteger(1);
        meterRegistry.gauge("riot_api_health", this, HealthMetrics::getHealthStatus);
    }
    
    private double getHealthStatus() {
        return healthStatus.get();
    }
    
    public void recordHealthy() {
        healthStatus.set(1);
    }
    
    public void recordUnhealthy() {
        healthStatus.set(0);
    }
}