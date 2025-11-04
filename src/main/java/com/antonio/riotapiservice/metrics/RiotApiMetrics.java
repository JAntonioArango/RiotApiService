package com.antonio.riotapiservice.metrics;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.springframework.stereotype.Component;

@Component
public class RiotApiMetrics {
    
    private final MeterRegistry meterRegistry;
    private final Counter apiCallsCounter;
    private final Timer responseTimer;

    public RiotApiMetrics(MeterRegistry meterRegistry) {
        this.meterRegistry = meterRegistry;
        this.apiCallsCounter = Counter.builder("riot_api_calls_total")
                .description("Total number of Riot API calls")
                .register(meterRegistry);
        this.responseTimer = Timer.builder("riot_api_response_time")
                .description("Riot API response time")
                .register(meterRegistry);
    }
    
    public void recordApiCall(String endpoint, String status) {
        Counter.builder("riot_api_calls_total")
                .description("Total number of Riot API calls")
                .tags("endpoint", endpoint, "status", status)
                .register(meterRegistry)
                .increment();
    }
    
    public Timer.Sample startTimer() {
        return Timer.start(meterRegistry);
    }
    
    public void recordResponseTime(Timer.Sample sample) {
        sample.stop(responseTimer);
    }
}