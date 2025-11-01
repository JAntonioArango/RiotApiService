package com.antonio.riotapiservice.services;


import com.antonio.riotapiservice.dtos.RankDto;
import com.antonio.riotapiservice.dtos.SummonerDto;
import com.antonio.riotapiservice.exceptions.RiotApiException;
import com.antonio.riotapiservice.exceptions.SummonerNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.List;

@Service
public class RiotApiService {

    private static final Logger logger = LoggerFactory.getLogger(RiotApiService.class);

    private final WebClient webClient;
    private final String apiKey;
    private final RateLimitService rateLimitService;

    public RiotApiService(@Value("${riot.api.key}")String apiKey,
                          @Value("${riot.api.base-url}")String baseUrl,
                          RateLimitService rateLimitService) {
        this.apiKey = apiKey;
        this.rateLimitService = rateLimitService;
        this.webClient = WebClient.builder()
                .baseUrl(baseUrl)
                .defaultHeader("X-Riot-Token", apiKey)
                .build();
    }

    @Cacheable(value = "summoner", key = "#summonerName")
    public Mono<SummonerDto> getSummonerByName(String summonerName) {

        logger.debug("Fetching summoner data for: {}", summonerName);

        return rateLimitService.executeWithRateLimit(() ->
                webClient.get()
                .uri("/lol/summoner/v4/summoners/by-name/{summonerName}", summonerName)
                .retrieve()
                        .bodyToMono(SummonerDto.class)
                        .timeout(Duration.ofSeconds(10))
                        .onErrorMap(WebClientResponseException.class, this::mapWebClientException));
    }

    @Cacheable(value="ranks",key="#summonerId")
    public Mono<List<RankDto>> getSummonerRank(String summonerId) {
        logger.debug("Fetching rank data for summoner ID: {}", summonerId);

        return rateLimitService.executeWithRateLimit(() ->
                webClient.get()
                .uri("/lol/league/v4/entries/by-summoner/{summonerId}", summonerId)
                .retrieve()
                        .bodyToMono(new ParameterizedTypeReference<List<RankDto>>() {})
                        .timeout(Duration.ofSeconds(10))
                        .onErrorMap(WebClientResponseException.class, this::mapWebClientException)
        );
    }

    public Mono<Boolean> isPlayerInGame(String summonerId) {

        logger.debug("Checking if summoner {} is in game", summonerId);

        return rateLimitService.executeWithRateLimit(() ->
                webClient.get()
                .uri("/lol/spectator/v4/active-games/by-summoner/{summonerId}", summonerId)
                .retrieve()
                        .bodyToMono(String.class)
                        .map(response -> true)
                        .onErrorReturn(WebClientResponseException.NotFound.class, false)
                        .timeout(Duration.ofSeconds(10))
                        .onErrorMap(WebClientResponseException.class, ex -> {
                            if (ex.getStatusCode() == HttpStatus.NOT_FOUND) {
                                return ex;
                            } else {
                                return mapWebClientException(ex);
                            }
                        })
        );
    }

    private RuntimeException  mapWebClientException(WebClientResponseException ex) {

        logger.error("Riot API error: {} - {}", ex.getStatusCode(), ex.getResponseBodyAsString());

        return switch (ex.getStatusCode()) {
            case HttpStatus.NOT_FOUND -> new SummonerNotFoundException("Summoner not found");
            case HttpStatus.FORBIDDEN -> new RiotApiException("Invalid API key or forbidden access");
            case HttpStatus.TOO_MANY_REQUESTS -> new RiotApiException("Rate limit exceeded");
            case HttpStatus.INTERNAL_SERVER_ERROR -> new RiotApiException("Internal server error");
            case HttpStatus.SERVICE_UNAVAILABLE -> new RiotApiException("Service unavailable");
            default -> new RiotApiException("Riot Api error: " + ex.getMessage());
        };
    }



}

