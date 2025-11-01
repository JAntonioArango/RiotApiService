package com.antonio.riotapiservice.services;

import com.antonio.riotapiservice.exceptions.RiotApiException;
import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.function.Supplier;

@Service
public class RateLimitService {

    private static final Logger logger = LoggerFactory.getLogger(RateLimitService.class);
    private final Bucket bucket;

    public RateLimitService(@Value("${riot.api.rate-limit.requests-per-second}")int requestsPerSecond,
                            @Value("${riot.api.rate-limit.requests-per-two-minutes}")int requestsPerTwoMinutes)
    {
        Bandwidth perSecondLimit = Bandwidth.simple(requestsPerSecond, java.time.Duration.ofSeconds(1));

        Bandwidth perTwoMinutesLimit = Bandwidth.simple(requestsPerTwoMinutes, java.time.Duration.ofMinutes(2));

        this.bucket = Bucket.builder()
                .addLimit(perSecondLimit)
                .addLimit(perTwoMinutesLimit)
                .build();

        logger.info("Rate limit initialized with {} req/sec and {} req/min", requestsPerSecond, requestsPerTwoMinutes);

    }


    public <T> Mono<T> executeWithRateLimit(Supplier<Mono<T>> operation) {
        return checkRateLimit()
                .flatMap(allowed -> allowed ? operation.get() : createRateLimitError());
    }

    private Mono<Boolean> checkRateLimit() {
        return Mono.fromCallable(() -> {
            boolean allowed = bucket.tryConsume(1);
            if (allowed) {
                logger.info("Rate limit check passed, executing operation");
            } else {
                logger.warn("Rate limit exceeded, blocking operation");
            }
            return allowed;
        });
    }

    private <T> Mono<T> createRateLimitError() {
        return Mono.error(new RiotApiException("Rate limit exceeded"));
    }
}
