package com.votingapp.dto;

public class VoteRequest {
    private Long eventId;
    private Long candidateId;
    
    public VoteRequest() {}
    
    public Long getEventId() { return eventId; }
    public void setEventId(Long eventId) { this.eventId = eventId; }
    
    public Long getCandidateId() { return candidateId; }
    public void setCandidateId(Long candidateId) { this.candidateId = candidateId; }
}