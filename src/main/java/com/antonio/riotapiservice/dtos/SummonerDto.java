package com.antonio.riotapiservice.dtos;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

@Data
@Schema(description = "Summoner information from Riot API")
public class SummonerDto implements Serializable {

    @Schema(description = "Summoner ID", example = "wildcard123")
    private String id;

    @Schema(description = "Account ID", example = "acc123")
    private String accountId;

    @Schema(description = "PUUID", example = "puuid123")
    private String puuid;

    @Schema(description = "Summoner name", example = "Player123")
    private String name;

    @Schema(description = "Summoner level", example = "30")
    private int summonerLevel;

    @Schema(description = "Profile icon ID", example = "123")
    private int profileIconId;

    @Schema(description = "Last revision date")
    private long revisionDate;
}
