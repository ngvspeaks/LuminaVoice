package com.luminavoice.service;

import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Sinks;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class CallStreamingService {

    private final Sinks.Many<String> transcriptSink = Sinks.many().multicast().directBestEffort();
    private final Sinks.Many<Integer> trustScoreSink = Sinks.many().multicast().directBestEffort();

    /**
     * Publishes a new transcript segment.
     */
    public void publishTranscript(String text) {
        transcriptSink.tryEmitNext(text);
    }

    /**
     * Publishes a new trust score (0-100).
     */
    public void publishTrustScore(Integer score) {
        trustScoreSink.tryEmitNext(score);
    }

    public Flux<String> getTranscriptStream() {
        return transcriptSink.asFlux();
    }

    public Flux<Integer> getTrustScoreStream() {
        return trustScoreSink.asFlux();
    }
}
