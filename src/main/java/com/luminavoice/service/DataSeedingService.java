package com.luminavoice.service;

import com.luminavoice.model.CallerNode;
import com.luminavoice.repository.CallerRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.data.neo4j.core.Neo4jClient;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class DataSeedingService implements CommandLineRunner {

    private final CallerRepository callerRepository;
    private final Neo4jClient neo4jClient;

    public DataSeedingService(CallerRepository callerRepository, Neo4jClient neo4jClient) {
        this.callerRepository = callerRepository;
        this.neo4jClient = neo4jClient;
    }

    @Override
    @Transactional
    public void run(String... args) throws Exception {
        // Clear existing data for a fresh start
        neo4jClient.query("MATCH (n) DETACH DELETE n").run();

        // 1. Create a Fraud Ring (A -> B -> C -> A)
        CallerNode a = createCaller("111", "Fraudster A");
        CallerNode b = createCaller("222", "Fraudster B");
        CallerNode c = createCaller("333", "Fraudster C");

        a.addCall(b, System.currentTimeMillis(), 120, false, "SUCCESS");
        b.addCall(c, System.currentTimeMillis(), 120, false, "SUCCESS");
        c.addCall(a, System.currentTimeMillis(), 120, false, "SUCCESS");

        callerRepository.save(a);
        callerRepository.save(b);
        callerRepository.save(c);

        // 2. Create a 3-hop connection to a Scam Center
        // Path: 444 -> 555 -> 666 -> 777 (Scam Center)
        CallerNode sc = createCaller("777", "Scam Center");
        callerRepository.save(sc);
        // Add Scam_Center label
        neo4jClient.query("MATCH (c:Caller {phoneNumber: '777'}) SET c:Scam_Center").run();

        CallerNode x = createCaller("444", "Victim Target");
        CallerNode y = createCaller("555", "Intermediate 1");
        CallerNode z = createCaller("666", "Intermediate 2");

        x.addCall(y, System.currentTimeMillis(), 30, false, "SUCCESS");
        y.addCall(z, System.currentTimeMillis(), 30, false, "SUCCESS");
        z.addCall(sc, System.currentTimeMillis(), 30, false, "SUCCESS");

        callerRepository.save(x);
        callerRepository.save(y);
        callerRepository.save(z);

        // 3. Create Trusted Path
        CallerNode trusted = createCaller("888", "Trusted Bank");
        callerRepository.save(trusted);
        neo4jClient.query("MATCH (c:Caller {phoneNumber: '888'}) SET c:Trusted").run();

        CallerNode user = createCaller("999", "Legit User");
        user.addCall(trusted, System.currentTimeMillis(), 300, false, "SUCCESS");
        callerRepository.save(user);

        System.out.println("Neo4j Test Data Seeded Successfully.");
    }

    private CallerNode createCaller(String phone, String name) {
        CallerNode node = new CallerNode();
        node.setPhoneNumber(phone);
        node.setName(name);
        return node;
    }
}
