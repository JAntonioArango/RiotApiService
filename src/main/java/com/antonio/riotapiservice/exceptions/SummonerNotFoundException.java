package com.antonio.riotapiservice.exceptions;

public class SummonerNotFoundException extends RuntimeException{

    public SummonerNotFoundException(String message) {
        super(message);
    }
}
