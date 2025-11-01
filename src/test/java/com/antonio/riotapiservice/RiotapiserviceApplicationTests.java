package com.antonio.riotapiservice;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

@SpringBootTest
@TestPropertySource(properties = {
    "RIOT_API_KEY=test-api-key",
    "REDIS_HOST=localhost"
})
class RiotapiserviceApplicationTests {

    @Test
    void contextLoads() {
    }

}
