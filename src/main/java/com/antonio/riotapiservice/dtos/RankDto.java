package com.antonio.riotapiservice.dtos;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;

@Data
@Schema(description = "Ranked information from a summoner")
public class RankDto implements Serializable {

    @Schema(description = "Queue type", example = "RANKED_SOLO_5x5")
    @JsonProperty("queueType")
    private String queueType;

    @Schema(description = "Tier", example = "MASTER")
    private String tier;

    @Schema(description = "Rank", example = "I")
    private String rank;

    @Schema(description = "League points", example = "100")
    private int leaguePoints;

    @Schema(description = "Wins", example = "10")
    private int wins;

    @Schema(description = "Losses", example = "8")
    private int losses;

    @Schema(description = "Hot streak indicator", example = "true")
    private boolean hotStreak;

    @Schema(description= "Win rate percentage")
    public double getWinRate() {
        return wins + losses > 0 ? (double) wins / (wins + losses) * 100 : 0;
    }

}
