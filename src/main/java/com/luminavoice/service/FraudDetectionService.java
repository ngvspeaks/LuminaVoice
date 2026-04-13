package com.luminavoice.service;

import com.luminavoice.model.CallerNode;
import com.luminavoice.repository.CallerRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FraudDetectionService {

    private static final Logger log = LoggerFactory.getLogger(FraudDetectionService.class);
    private final CallerRepository callerRepository;

    public FraudDetectionService(CallerRepository callerRepository) {
        this.callerRepository = callerRepository;
    }

    /**
     * Identifies callers involved in potential fraud rings.
     */
    public List<CallerNode> identifyFraudRings() {
        log.info("Identifying potential fraud rings in the network...");
        return callerRepository.findFraudRings();
    }

    /**
     * Checks if a phone number is connected to known malicious nodes within 3 hops.
     */
    public boolean isConnectedToScamNetwork(String phoneNumber) {
        log.info("Checking 3-hop connections for phone number: {} to blacklisted entities", phoneNumber);
        return callerRepository.hasConnectionToBlacklist(phoneNumber);
    }

    /**
     * Calculates a 'Trust Score' based on interactions with trusted entities.
     */
    public Long getTrustScore(String phoneNumber) {
        log.info("Calculating trust score for phone number: {}", phoneNumber);
        return callerRepository.calculateTrustScore(phoneNumber);
    }
}
