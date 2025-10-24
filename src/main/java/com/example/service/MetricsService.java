package com.example.service;

import io.micronaut.context.annotation.Bean;
import io.micronaut.context.annotation.Factory;
import io.micronaut.core.annotation.Introspected;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Singleton
public class MetricsService {
    
    private static final Logger logger = LoggerFactory.getLogger(MetricsService.class);
    
    private final MeterRegistry meterRegistry;
    private final Counter userCreatedCounter;
    private final Counter userDeletedCounter;
    private final Timer userOperationTimer;
    
    @Inject
    public MetricsService(MeterRegistry meterRegistry) {
        this.meterRegistry = meterRegistry;
        
        // Initialize custom metrics
        this.userCreatedCounter = Counter.builder("users.created")
            .description("Total number of users created")
            .register(meterRegistry);
            
        this.userDeletedCounter = Counter.builder("users.deleted")
            .description("Total number of users deleted")
            .register(meterRegistry);
            
        this.userOperationTimer = Timer.builder("users.operation.duration")
            .description("Duration of user operations")
            .register(meterRegistry);
            
        logger.info("Metrics service initialized with custom metrics");
    }
    
    public void incrementUserCreated() {
        userCreatedCounter.increment();
        logger.debug("Incremented user created counter");
    }
    
    public void incrementUserDeleted() {
        userDeletedCounter.increment();
        logger.debug("Incremented user deleted counter");
    }
    
    public Timer.Sample startTimer() {
        return Timer.start(meterRegistry);
    }
    
    public void recordTimer(Timer.Sample sample, String operation) {
        sample.stop(Timer.builder("users.operation.duration")
            .tag("operation", operation)
            .register(meterRegistry));
        logger.debug("Recorded timer for operation: {}", operation);
    }
}
