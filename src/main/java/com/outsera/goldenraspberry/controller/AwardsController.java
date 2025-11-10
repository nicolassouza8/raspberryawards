package com.outsera.goldenraspberry.controller;

import com.outsera.goldenraspberry.dto.AwardsIntervalResponse;
import com.outsera.goldenraspberry.service.AwardsService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/awards")
public class AwardsController {

    private final AwardsService awardsService;

    public AwardsController(AwardsService awardsService) {
        this.awardsService = awardsService;
    }

    @GetMapping("/producer-intervals")
    public ResponseEntity<AwardsIntervalResponse> getProducerIntervals() {
        AwardsIntervalResponse response = awardsService.getProducerIntervals();
        return ResponseEntity.ok(response);
    }
}
