package com.luminavoice.model;

import org.springframework.data.neo4j.core.schema.Id;
import org.springframework.data.neo4j.core.schema.Node;
import org.springframework.data.neo4j.core.schema.Relationship;

import java.util.ArrayList;
import java.util.List;

@Node("Caller")
public class CallerNode {

    @Id
    private String phoneNumber;

    private String name;

    @Relationship(type = "CALLS_TO", direction = Relationship.Direction.OUTGOING)
    private List<CallNode> calls = new ArrayList<>();

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public List<CallNode> getCalls() {
        return calls;
    }

    public void setCalls(List<CallNode> calls) {
        this.calls = calls;
    }

    public void addCall(CallerNode target, Long timestamp, Integer duration, boolean isReported, String status) {
        CallNode call = new CallNode();
        call.setTarget(target);
        call.setTimestamp(timestamp);
        call.setDuration(duration);
        call.setReported(isReported);
        call.setStatus(status);
        this.calls.add(call);
    }
}
