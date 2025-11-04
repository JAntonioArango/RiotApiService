package com.antonio.riotapiservice.services;

import com.antonio.riotapiservice.exceptions.RiotApiException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

class RateLimitServiceTest {

    private RateLimitService rateLimitService;

    @BeforeEach
    void setUp() {
        rateLimitService = new RateLimitService(2, 10);
    }

    @Test
    void shouldAllowOperationWhenWithinRateLimit() {
        Mono<String> operation = Mono.just("success");

        StepVerifier.create(rateLimitService.executeWithRateLimit(() -> operation))
                .expectNext("success")
                .verifyComplete();
    }

    @Test
    void shouldAllowMultipleOperationsWithinLimit() {
        Mono<String> operation = Mono.just("success");

        StepVerifier.create(rateLimitService.executeWithRateLimit(() -> operation))
                .expectNext("success")
                .verifyComplete();

        StepVerifier.create(rateLimitService.executeWithRateLimit(() -> operation))
                .expectNext("success")
                .verifyComplete();
    }

    @Test
    void shouldRejectOperationWhenRateLimitExceeded() {
        Mono<String> operation = Mono.just("success");

        rateLimitService.executeWithRateLimit(() -> operation).block();
        rateLimitService.executeWithRateLimit(() -> operation).block();

        StepVerifier.create(rateLimitService.executeWithRateLimit(() -> operation))
                .expectError(RiotApiException.class)
                .verify();
    }

    @Test
    void shouldHandleOperationFailure() {
        Mono<String> failingOperation = Mono.error(new RuntimeException("Operation failed"));

        StepVerifier.create(rateLimitService.executeWithRateLimit(() -> failingOperation))
                .expectError(RuntimeException.class)
                .verify();
    }

    @Test
    void shouldPropagateCorrectErrorMessage() {
        Mono<String> operation = Mono.just("success");

        rateLimitService.executeWithRateLimit(() -> operation).block();
        rateLimitService.executeWithRateLimit(() -> operation).block();

        StepVerifier.create(rateLimitService.executeWithRateLimit(() -> operation))
                .expectErrorMatches(throwable -> 
                    throwable instanceof RiotApiException && 
                    throwable.getMessage().equals("Rate limit exceeded"))
                .verify();
    }

    @Test
    void shouldAllowOperationAfterTokenRefresh() throws InterruptedException {
        Mono<String> operation = Mono.just("success");

        rateLimitService.executeWithRateLimit(() -> operation).block();
        rateLimitService.executeWithRateLimit(() -> operation).block();

        Thread.sleep(1100);

        StepVerifier.create(rateLimitService.executeWithRateLimit(() -> operation))
                .expectNext("success")
                .verifyComplete();
    }
}