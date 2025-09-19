package com.votingapp.dto;

public class CandidateDTO {
    private Long id;
    private String name;
    private String description;
    private Integer voteCount;
    
    // Constructors
    public CandidateDTO() {}
    
    public CandidateDTO(String name) {
        this.name = name;
    }
    
    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    
    public Integer getVoteCount() { return voteCount; }
    public void setVoteCount(Integer voteCount) { this.voteCount = voteCount; }
}