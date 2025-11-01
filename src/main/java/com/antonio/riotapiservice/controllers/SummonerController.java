package com.antonio.riotapiservice.controllers;

import com.antonio.riotapiservice.dtos.RankDto;
import com.antonio.riotapiservice.dtos.SummonerDto;
import com.antonio.riotapiservice.services.RiotApiService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/summoner")
@Validated
@Tag(name = "Summoner", description = "Summoner information and statistics")
public class SummonerController {

    private static final Logger logger = LoggerFactory.getLogger(SummonerController.class);

    private final RiotApiService riotApiService;

    public SummonerController(RiotApiService riotApiService) {
        this.riotApiService = riotApiService;
    }

    @GetMapping(value = "/{summonerName}", headers = "API-Version=1")
    @Operation(summary = "Get summoner information by name", description="Retrieve summoner information by summoner name")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Summoner information retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "Summoner not found"),
            @ApiResponse(responseCode = "429", description = "Rate limit exceeded"),
            @ApiResponse(responseCode = "500", description = "Internal server error")})
    public Mono<ResponseEntity<SummonerDto>> getSummonerByName(
            @PathVariable
            @NotBlank(message = "Summoner name cannot be blank")
            @Size(min = 3, max = 16, message = "Summoner name must be between 3 and 16 characters")
            @Pattern(regexp = "^[a-zA-Z0-9 ]+$", message = "Summoner name contains invalid characters")
            String summonerName) {

        logger.info("Request received for summoner: {}", summonerName);

        return riotApiService.getSummonerByName(summonerName)
                .map(ResponseEntity::ok)
                .doOnSuccess(response -> logger.info("Successfully retrieved summoner: {}", summonerName))
                .doOnError(error -> logger.error("Error retrieving summoner {}: {}", summonerName, error.getMessage()));
    }

    @GetMapping(value = "/{summonerName}/rank", headers = "API-Version=1")
    @Operation(summary = "Get summoner rank", description = "Retrieve summoner rank information by summoner name")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Summoner rank information retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "Summoner not found"),
            @ApiResponse(responseCode = "429", description = "Rate limit exceeded"),
            @ApiResponse(responseCode = "500", description = "Internal server error")})
    public Mono<ResponseEntity<List<RankDto>>> getSummonerRank(
            @Parameter(description = "Summoner name", example = "Player123")
            @PathVariable @NotBlank String summonerName) {

        logger.info("Request received for rank of summoner: {}", summonerName);

        return riotApiService.getSummonerByName(summonerName)
                .flatMap(summoner -> riotApiService.getSummonerRank(summoner.getId())
                        .map(ResponseEntity::ok)
                        .doOnSuccess(response -> logger.info("Successfully retrieved rank for summoner: {}", summonerName))
                        .doOnError(error -> logger.error("Error retrieving rank for summoner {}: {}", summonerName, error.getMessage()))
                );
    }

    @GetMapping(value = "/{summonerName}/status", headers = "API-Version=1")
    @Operation(summary = "Check summoner game status", description = "Check if the summoner is currently in a game")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Summoner status retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "Summoner not found"),
            @ApiResponse(responseCode = "429", description = "Rate limit exceeded"),
            @ApiResponse(responseCode = "500", description = "Internal server error")})
    public Mono<ResponseEntity<Map<String,Object>>> getSummonerStatus(
            @Parameter(description = "Summoner name", example = "Player123")
            @PathVariable @NotBlank String summonerName) {

        logger.info("Request received for summoner status: {}", summonerName);

        return riotApiService.getSummonerByName(summonerName)
                .flatMap(summoner -> riotApiService.isPlayerInGame(summoner.getId())
                        .map(inGame -> Map.<String, Object>of(
                                "summonerName", summonerName,
                                "inGame", inGame,
                                "timestamp", System.currentTimeMillis()
                        )))
                .map(ResponseEntity::ok)
                .doOnSuccess(response -> logger.info("Successfully retrieved summoner status for: {}", summonerName))
                .doOnError(error -> logger.error("Error retrieving summoner status for {}: {}", summonerName, error.getMessage()));
    }

}
