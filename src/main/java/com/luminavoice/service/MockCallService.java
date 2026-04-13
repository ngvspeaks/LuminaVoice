package com.luminavoice.service;

import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.Random;

@Service
@EnableScheduling
public class MockCallService {

    private final CallStreamingService streamingService;
    private final Random random = new Random();
    private final String[] segments = {
            "Hello?", "Yes, this is John.", "I'm calling about your bank account.",
            "There's been some suspicious activity.", "Wait, which bank?",
            "Your primary one.", "I need you to verify your SSN.",
            "I don't think I should do that over the phone.", "It's for your security.",
            "Let me call you back.", "No, this is an urgent matter."
    };

    private int segmentIndex = 0;

    public MockCallService(CallStreamingService streamingService) {
        this.streamingService = streamingService;
    }

    @Scheduled(fixedDelay = 3000)
    public void pushMockTranscript() {
        if (segmentIndex < segments.length) {
            streamingService.publishTranscript(segments[segmentIndex++]);
        } else {
            segmentIndex = 0; // Loop for demo
        }
    }

    @Scheduled(fixedDelay = 5000)
    public void updateMockTrustScore() {
        // Fluctuating trust score between 20 and 90
        int score = 20 + random.nextInt(71);
        streamingService.publishTrustScore(score);
    }
}
