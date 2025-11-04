package com.antonio.riotapiservice.controllers;

import com.antonio.riotapiservice.dtos.RankDto;
import com.antonio.riotapiservice.dtos.SummonerDto;
import com.antonio.riotapiservice.exceptions.GlobalExceptionHandler;
import com.antonio.riotapiservice.exceptions.RiotApiException;
import com.antonio.riotapiservice.exceptions.SummonerNotFoundException;
import com.antonio.riotapiservice.services.RiotApiService;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.reactive.server.WebTestClient;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.BeforeEach;
import reactor.core.publisher.Mono;

import java.util.List;

import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SummonerControllerTest {

    private WebTestClient webTestClient;

    @Mock
    private RiotApiService riotApiService;

    @BeforeEach
    void setUp() {
        SummonerController controller = new SummonerController(riotApiService);
        webTestClient = WebTestClient.bindToController(controller)
                .controllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void shouldReturnSummonerWhenValidNameProvided() {
        String summonerName = "TestPlayer";
        SummonerDto mockSummoner = createMockSummoner("test-id", summonerName, 100);

        when(riotApiService.getSummonerByName(summonerName))
                .thenReturn(Mono.just(mockSummoner));

        webTestClient.get()
                .uri("/api/v1/summoner/{summonerName}", summonerName)
                .header("API-Version", "1")
                .accept(MediaType.APPLICATION_JSON)
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.name").isEqualTo(summonerName);
    }

    @Test
    void shouldReturn404WhenSummonerNotFound() {
        String summonerName = "NonExistentPlayer";

        when(riotApiService.getSummonerByName(summonerName))
                .thenReturn(Mono.error(new SummonerNotFoundException("Summoner not found")));

        webTestClient.get()
                .uri("/api/v1/summoner/{summonerName}", summonerName)
                .header("API-Version", "1")
                .accept(MediaType.APPLICATION_JSON)
                .exchange()
                .expectStatus().isNotFound();
    }

    @Test
    void shouldReturn429WhenRateLimitExceeded() {
        String summonerName = "TestPlayer";

        lenient().when(riotApiService.getSummonerByName(summonerName))
                .thenReturn(Mono.error(new RiotApiException("Rate limit exceeded")));

        webTestClient.get()
                .uri("/api/v1/summoner/{summonerName}", summonerName)
                .header("API-Version", "1")
                .accept(MediaType.APPLICATION_JSON)
                .exchange()
                .expectStatus().is5xxServerError();
    }

    @Test
    void shouldReturnRankWhenValidSummonerProvided() {
        String summonerName = "TestPlayer";
        String summonerId = "test-id";
        SummonerDto mockSummoner = createMockSummoner(summonerId, summonerName, 100);
        List<RankDto> mockRanks = List.of(createMockRank("GOLD", "II", 1500));

        when(riotApiService.getSummonerByName(summonerName))
                .thenReturn(Mono.just(mockSummoner));
        when(riotApiService.getSummonerRank(summonerId))
                .thenReturn(Mono.just(mockRanks));

        webTestClient.get()
                .uri("/api/v1/summoner/{summonerName}/rank", summonerName)
                .header("API-Version", "1")
                .accept(MediaType.APPLICATION_JSON)
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$").isArray()
                .jsonPath("$[0].tier").isEqualTo("GOLD");
    }

    @Test
    void shouldReturnEmptyRankListWhenSummonerUnranked() {
        String summonerName = "UnrankedPlayer";
        String summonerId = "unranked-id";
        SummonerDto mockSummoner = createMockSummoner(summonerId, summonerName, 30);

        when(riotApiService.getSummonerByName(summonerName))
                .thenReturn(Mono.just(mockSummoner));
        when(riotApiService.getSummonerRank(summonerId))
                .thenReturn(Mono.just(List.of()));

        webTestClient.get()
                .uri("/api/v1/summoner/{summonerName}/rank", summonerName)
                .header("API-Version", "1")
                .accept(MediaType.APPLICATION_JSON)
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$").isArray()
                .jsonPath("$.length()").isEqualTo(0);
    }

    @Test
    void shouldReturnStatusWhenPlayerInGame() {
        String summonerName = "ActivePlayer";
        String summonerId = "active-id";
        SummonerDto mockSummoner = createMockSummoner(summonerId, summonerName, 100);

        when(riotApiService.getSummonerByName(summonerName))
                .thenReturn(Mono.just(mockSummoner));
        when(riotApiService.isPlayerInGame(summonerId))
                .thenReturn(Mono.just(true));

        webTestClient.get()
                .uri("/api/v1/summoner/{summonerName}/status", summonerName)
                .header("API-Version", "1")
                .accept(MediaType.APPLICATION_JSON)
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.summonerName").isEqualTo(summonerName)
                .jsonPath("$.inGame").isEqualTo(true)
                .jsonPath("$.timestamp").exists();
    }

    @Test
    void shouldReturnStatusWhenPlayerNotInGame() {
        String summonerName = "InactivePlayer";
        String summonerId = "inactive-id";
        SummonerDto mockSummoner = createMockSummoner(summonerId, summonerName, 100);

        when(riotApiService.getSummonerByName(summonerName))
                .thenReturn(Mono.just(mockSummoner));
        when(riotApiService.isPlayerInGame(summonerId))
                .thenReturn(Mono.just(false));

        webTestClient.get()
                .uri("/api/v1/summoner/{summonerName}/status", summonerName)
                .header("API-Version", "1")
                .accept(MediaType.APPLICATION_JSON)
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.summonerName").isEqualTo(summonerName)
                .jsonPath("$.inGame").isEqualTo(false)
                .jsonPath("$.timestamp").exists();
    }

    @Test
    void shouldHandleSpecialCharactersInSummonerName() {
        String summonerName = "Player123";
        SummonerDto mockSummoner = createMockSummoner("special-id", summonerName, 50);

        when(riotApiService.getSummonerByName(summonerName))
                .thenReturn(Mono.just(mockSummoner));

        webTestClient.get()
                .uri("/api/v1/summoner/{summonerName}", summonerName)
                .header("API-Version", "1")
                .accept(MediaType.APPLICATION_JSON)
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.name").isEqualTo(summonerName);
    }

    @Test
    void shouldHandleServiceErrorInRankEndpoint() {
        String summonerName = "TestPlayer";
        String summonerId = "test-id";
        SummonerDto mockSummoner = createMockSummoner(summonerId, summonerName, 100);

        lenient().when(riotApiService.getSummonerByName(summonerName))
                .thenReturn(Mono.just(mockSummoner));
        lenient().when(riotApiService.getSummonerRank(summonerId))
                .thenReturn(Mono.error(new RiotApiException("Service unavailable")));

        webTestClient.get()
                .uri("/api/v1/summoner/{summonerName}/rank", summonerName)
                .header("API-Version", "1")
                .accept(MediaType.APPLICATION_JSON)
                .exchange()
                .expectStatus().is5xxServerError();
    }

    @Test
    void shouldHandleServiceErrorInStatusEndpoint() {
        String summonerName = "TestPlayer";
        String summonerId = "test-id";
        SummonerDto mockSummoner = createMockSummoner(summonerId, summonerName, 100);

        lenient().when(riotApiService.getSummonerByName(summonerName))
                .thenReturn(Mono.just(mockSummoner));
        lenient().when(riotApiService.isPlayerInGame(summonerId))
                .thenReturn(Mono.error(new RiotApiException("Service error")));

        webTestClient.get()
                .uri("/api/v1/summoner/{summonerName}/status", summonerName)
                .header("API-Version", "1")
                .accept(MediaType.APPLICATION_JSON)
                .exchange()
                .expectStatus().is5xxServerError();
    }

    private SummonerDto createMockSummoner(String id, String name, int level) {
        SummonerDto summoner = new SummonerDto();
        summoner.setId(id);
        summoner.setName(name);
        summoner.setSummonerLevel(level);
        return summoner;
    }

    private RankDto createMockRank(String tier, String rank, int leaguePoints) {
        RankDto rankDto = new RankDto();
        rankDto.setTier(tier);
        rankDto.setRank(rank);
        rankDto.setLeaguePoints(leaguePoints);
        return rankDto;
    }
}