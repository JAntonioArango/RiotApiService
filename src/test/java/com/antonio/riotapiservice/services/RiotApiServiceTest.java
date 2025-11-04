package com.antonio.riotapiservice.services;

import com.antonio.riotapiservice.exceptions.RiotApiException;
import com.antonio.riotapiservice.exceptions.SummonerNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.lang.reflect.Field;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RiotApiServiceTest {

    @Mock
    private RateLimitService rateLimitService;

    @Mock
    private WebClient webClient;

    @Mock
    private WebClient.RequestHeadersUriSpec requestHeadersUriSpec;

    @Mock
    private WebClient.RequestHeadersSpec requestHeadersSpec;

    @Mock
    private WebClient.ResponseSpec responseSpec;

    private RiotApiService riotApiService;

    @BeforeEach
    void setUp() throws Exception {
        riotApiService = new RiotApiService("test-api-key", "https://test.api.com", rateLimitService);

        Field webClientField = RiotApiService.class.getDeclaredField("webClient");
        webClientField.setAccessible(true);
        webClientField.set(riotApiService, webClient);
    }

    @Test
    void shouldReturnSummonerWhenValidNameProvided() {
        String summonerName = "TestPlayer";
        String mockResponse = """
            {
                "id": "test-id",
                "name": "TestPlayer",
                "summonerLevel": 100
            }
            """;

        setupMockWebClient();
        when(responseSpec.bodyToMono(any(Class.class))).thenReturn(Mono.just(mockResponse));
        when(rateLimitService.executeWithRateLimit(any())).thenAnswer(invocation -> 
            invocation.getArgument(0, java.util.function.Supplier.class).get());

        StepVerifier.create(riotApiService.getSummonerByName(summonerName))
                .expectNextCount(1)
                .verifyComplete();

        verify(rateLimitService).executeWithRateLimit(any());
    }

    @Test
    void shouldThrowSummonerNotFoundExceptionWhenSummonerDoesNotExist() {
        String summonerName = "NonExistentPlayer";
        WebClientResponseException notFoundException = 
            WebClientResponseException.create(404, "Not Found", null, null, null);

        setupMockWebClient();
        when(responseSpec.bodyToMono(any(Class.class)))
            .thenReturn(Mono.error(notFoundException));
        when(rateLimitService.executeWithRateLimit(any())).thenAnswer(invocation -> 
            invocation.getArgument(0, java.util.function.Supplier.class).get());

        StepVerifier.create(riotApiService.getSummonerByName(summonerName))
                .expectError(SummonerNotFoundException.class)
                .verify();
    }

    @Test
    void shouldThrowRiotApiExceptionWhenForbiddenResponse() {
        String summonerName = "TestPlayer";
        WebClientResponseException forbiddenException = 
            WebClientResponseException.create(403, "Forbidden", null, null, null);

        setupMockWebClient();
        when(responseSpec.bodyToMono(any(Class.class)))
            .thenReturn(Mono.error(forbiddenException));
        when(rateLimitService.executeWithRateLimit(any())).thenAnswer(invocation -> 
            invocation.getArgument(0, java.util.function.Supplier.class).get());

        StepVerifier.create(riotApiService.getSummonerByName(summonerName))
                .expectErrorMatches(throwable -> 
                    throwable instanceof RiotApiException && 
                    throwable.getMessage().contains("Invalid API key"))
                .verify();
    }

    @Test
    void shouldThrowRiotApiExceptionWhenRateLimitExceeded() {
        String summonerName = "TestPlayer";
        WebClientResponseException rateLimitException = 
            WebClientResponseException.create(429, "Too Many Requests", null, null, null);

        setupMockWebClient();
        when(responseSpec.bodyToMono(any(Class.class)))
            .thenReturn(Mono.error(rateLimitException));
        when(rateLimitService.executeWithRateLimit(any())).thenAnswer(invocation -> 
            invocation.getArgument(0, java.util.function.Supplier.class).get());

        StepVerifier.create(riotApiService.getSummonerByName(summonerName))
                .expectErrorMatches(throwable -> 
                    throwable instanceof RiotApiException && 
                    throwable.getMessage().contains("Rate limit exceeded"))
                .verify();
    }

    @Test
    void shouldReturnRankDataWhenValidSummonerIdProvided() {
        String summonerId = "test-summoner-id";

        setupMockWebClient();
        when(responseSpec.bodyToMono(any(ParameterizedTypeReference.class)))
            .thenReturn(Mono.just(List.of()));
        when(rateLimitService.executeWithRateLimit(any())).thenAnswer(invocation -> 
            invocation.getArgument(0, java.util.function.Supplier.class).get());

        StepVerifier.create(riotApiService.getSummonerRank(summonerId))
                .expectNextCount(1)
                .verifyComplete();

        verify(rateLimitService).executeWithRateLimit(any());
    }

    @Test
    void shouldReturnTrueWhenPlayerIsInGame() {
        String summonerId = "test-summoner-id";

        setupMockWebClient();
        when(responseSpec.bodyToMono(String.class)).thenReturn(Mono.just("game-data"));
        when(rateLimitService.executeWithRateLimit(any())).thenAnswer(invocation -> 
            invocation.getArgument(0, java.util.function.Supplier.class).get());

        StepVerifier.create(riotApiService.isPlayerInGame(summonerId))
                .expectNext(true)
                .verifyComplete();
    }

    @Test
    void shouldReturnFalseWhenPlayerIsNotInGame() {
        String summonerId = "test-summoner-id";
        WebClientResponseException notFoundException = 
            WebClientResponseException.create(404, "Not Found", null, null, null);

        setupMockWebClient();
        when(responseSpec.bodyToMono(String.class))
            .thenReturn(Mono.error(notFoundException));
        when(rateLimitService.executeWithRateLimit(any())).thenAnswer(invocation -> 
            invocation.getArgument(0, java.util.function.Supplier.class).get());

        StepVerifier.create(riotApiService.isPlayerInGame(summonerId))
                .expectNext(false)
                .verifyComplete();
    }

    @Test
    void shouldHandleInternalServerError() {
        String summonerName = "TestPlayer";
        WebClientResponseException serverException = 
            WebClientResponseException.create(500, "Internal Server Error", null, null, null);

        setupMockWebClient();
        when(responseSpec.bodyToMono(any(Class.class)))
            .thenReturn(Mono.error(serverException));
        when(rateLimitService.executeWithRateLimit(any())).thenAnswer(invocation -> 
            invocation.getArgument(0, java.util.function.Supplier.class).get());

        StepVerifier.create(riotApiService.getSummonerByName(summonerName))
                .expectErrorMatches(throwable -> 
                    throwable instanceof RiotApiException && 
                    throwable.getMessage().contains("Internal server error"))
                .verify();
    }

    @Test
    void shouldHandleServiceUnavailable() {
        String summonerName = "TestPlayer";
        WebClientResponseException serviceException = 
            WebClientResponseException.create(503, "Service Unavailable", null, null, null);

        setupMockWebClient();
        when(responseSpec.bodyToMono(any(Class.class)))
            .thenReturn(Mono.error(serviceException));
        when(rateLimitService.executeWithRateLimit(any())).thenAnswer(invocation -> 
            invocation.getArgument(0, java.util.function.Supplier.class).get());

        StepVerifier.create(riotApiService.getSummonerByName(summonerName))
                .expectErrorMatches(throwable -> 
                    throwable instanceof RiotApiException && 
                    throwable.getMessage().contains("Service unavailable"))
                .verify();
    }

    private void setupMockWebClient() {
        when(webClient.get()).thenReturn(requestHeadersUriSpec);
        when(requestHeadersUriSpec.uri(anyString(), any(Object.class))).thenReturn(requestHeadersSpec);
        when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);
    }
}