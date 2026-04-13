package com.luminavoice.repository;

import com.luminavoice.model.CallerNode;
import org.springframework.data.neo4j.repository.Neo4jRepository;
import org.springframework.data.neo4j.repository.query.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CallerRepository extends Neo4jRepository<CallerNode, String> {

    /**
     * Identifies 'Fraud Rings' by finding callers that are part of a closed cycle
     * of calls (length 3 to 5).
     */
    @Query("MATCH path = (c:Caller)-[:CALLS_TO*3..5]->(c) " +
            "RETURN DISTINCT c")
    List<CallerNode> findFraudRings();

    /**
     * Identifies if a phone number has a 3-hop connection to a known
     * 'Blacklisted_Entity' or 'Scam_Center'.
     */
    @Query("MATCH (c:Caller {phoneNumber: $phoneNumber})-[:CALLS_TO*1..3]->(target) " +
            "WHERE target:Blacklisted_Entity OR target:Scam_Center " +
            "RETURN count(target) > 0")
    boolean hasConnectionToBlacklist(String phoneNumber);

    /**
     * Calculates trust score: count of successful, non-reported calls to trusted
     * nodes.
     */
    @Query("MATCH (c:Caller {phoneNumber: $phoneNumber})-[r:CALLS_TO]->(trusted) " +
            "WHERE (trusted:Trusted OR trusted.isTrusted = true) " +
            "AND r.isReported = false " +
            "AND r.status = 'SUCCESS' " +
            "RETURN count(r)")
    Long calculateTrustScore(String phoneNumber);
}
