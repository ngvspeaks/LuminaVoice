package com.luminavoice.controller;

import com.luminavoice.model.CallerNode;
import com.luminavoice.service.FraudDetectionService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/fraud")
public class TestFraudController {

    private final FraudDetectionService fraudDetectionService;

    public TestFraudController(FraudDetectionService fraudDetectionService) {
        this.fraudDetectionService = fraudDetectionService;
    }

    @GetMapping("/rings")
    public List<CallerNode> getRings() {
        return fraudDetectionService.identifyFraudRings();
    }

    @GetMapping("/check-scam/{phone}")
    public boolean checkScam(@PathVariable String phone) {
        return fraudDetectionService.isConnectedToScamNetwork(phone);
    }

    @GetMapping("/trust-score/{phone}")
    public Long getTrustScore(@PathVariable String phone) {
        return fraudDetectionService.getTrustScore(phone);
    }
}
