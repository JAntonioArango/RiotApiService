package com.antonio.riotapiservice.exceptions;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ExceptionTest {

    @Test
    void shouldCreateRiotApiExceptionWithMessage() {
        String message = "API error occurred";
        RiotApiException exception = new RiotApiException(message);

        assertThat(exception.getMessage()).isEqualTo(message);
        assertThat(exception.getCause()).isNull();
    }

    @Test
    void shouldCreateRiotApiExceptionWithMessageAndCause() {
        String message = "API error occurred";
        Throwable cause = new RuntimeException("Root cause");
        RiotApiException exception = new RiotApiException(message, cause);

        assertThat(exception.getMessage()).isEqualTo(message);
        assertThat(exception.getCause()).isEqualTo(cause);
    }

    @Test
    void shouldCreateSummonerNotFoundExceptionWithMessage() {
        String message = "Summoner not found";
        SummonerNotFoundException exception = new SummonerNotFoundException(message);

        assertThat(exception.getMessage()).isEqualTo(message);
        assertThat(exception).isInstanceOf(RuntimeException.class);
    }

    @Test
    void shouldInheritFromRuntimeException() {
        RiotApiException riotException = new RiotApiException("test");
        SummonerNotFoundException summonerException = new SummonerNotFoundException("test");

        assertThat(riotException).isInstanceOf(RuntimeException.class);
        assertThat(summonerException).isInstanceOf(RuntimeException.class);
    }
}