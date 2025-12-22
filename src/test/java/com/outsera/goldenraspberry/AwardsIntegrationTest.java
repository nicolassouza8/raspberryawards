package com.outsera.goldenraspberry;

import com.outsera.goldenraspberry.dto.AwardsIntervalResponse;
import com.outsera.goldenraspberry.dto.ProducerIntervalDTO;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class AwardsIntegrationTest {

    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    void testGetProducerIntervals() {
        ResponseEntity<AwardsIntervalResponse> response = restTemplate.getForEntity(
                "/api/awards/producer-intervals",
                AwardsIntervalResponse.class
        );

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());

        AwardsIntervalResponse result = response.getBody();

        assertNotNull(result.getMin());
        assertNotNull(result.getMax());

        assertEquals(1, result.getMin().size(), "Should have exactly 1 producer with minimum interval");
        assertEquals(1, result.getMax().size(), "Should have exactly 1 producer with maximum interval");

        ProducerIntervalDTO minInterval = result.getMin().get(0);
        assertEquals(1, minInterval.getInterval(), "Minimum interval should be 1");
        assertEquals("Joel Silver", minInterval.getProducer(), "Min interval producer should be Joel Silver");
        assertEquals(1990, minInterval.getPreviousWin(), "Min interval previous win should be 1990");
        assertEquals(1991, minInterval.getFollowingWin(), "Min interval following win should be 1991");

        ProducerIntervalDTO maxInterval = result.getMax().get(0);
        assertEquals(13, maxInterval.getInterval(), "Maximum interval should be 13");
        assertEquals("Matthew Vaughn", maxInterval.getProducer(), "Max interval producer should be Matthew Vaughn");
        assertEquals(2002, maxInterval.getPreviousWin(), "Max interval previous win should be 2002");
        assertEquals(2015, maxInterval.getFollowingWin(), "Max interval following win should be 2015");
    }

    @Test
    void testApiResponseStructure() {
        ResponseEntity<AwardsIntervalResponse> response = restTemplate.getForEntity(
                "/api/awards/producer-intervals",
                AwardsIntervalResponse.class
        );

        assertEquals(HttpStatus.OK, response.getStatusCode());
        AwardsIntervalResponse result = response.getBody();
        assertNotNull(result);

        for (ProducerIntervalDTO dto : result.getMin()) {
            assertNotNull(dto.getProducer(), "Producer should not be null");
            assertNotNull(dto.getInterval(), "Interval should not be null");
            assertNotNull(dto.getPreviousWin(), "Previous win should not be null");
            assertNotNull(dto.getFollowingWin(), "Following win should not be null");
            assertTrue(dto.getInterval() > 0, "Interval should be positive");
            assertTrue(dto.getFollowingWin() > dto.getPreviousWin(),
                    "Following win should be after previous win");
        }

        for (ProducerIntervalDTO dto : result.getMax()) {
            assertNotNull(dto.getProducer(), "Producer should not be null");
            assertNotNull(dto.getInterval(), "Interval should not be null");
            assertNotNull(dto.getPreviousWin(), "Previous win should not be null");
            assertNotNull(dto.getFollowingWin(), "Following win should not be null");
            assertTrue(dto.getInterval() > 0, "Interval should be positive");
            assertTrue(dto.getFollowingWin() > dto.getPreviousWin(),
                    "Following win should be after previous win");
        }
    }

    @Test
    void testIntervalCalculation() {
        ResponseEntity<AwardsIntervalResponse> response = restTemplate.getForEntity(
                "/api/awards/producer-intervals",
                AwardsIntervalResponse.class
        );

        AwardsIntervalResponse result = response.getBody();
        assertNotNull(result);

        for (ProducerIntervalDTO dto : result.getMin()) {
            int calculatedInterval = dto.getFollowingWin() - dto.getPreviousWin();
            assertEquals(dto.getInterval(), calculatedInterval,
                    "Interval should match the difference between wins");
        }

        for (ProducerIntervalDTO dto : result.getMax()) {
            int calculatedInterval = dto.getFollowingWin() - dto.getPreviousWin();
            assertEquals(dto.getInterval(), calculatedInterval,
                    "Interval should match the difference between wins");
        }
    }
}
