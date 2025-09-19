package com.votingapp.controller;

import com.votingapp.dto.VoteRequest;
import com.votingapp.model.User;
import com.votingapp.model.Vote; // <-- NEW IMPORT
import com.votingapp.repository.UserRepository;
import com.votingapp.security.UserPrincipal;
import com.votingapp.service.VotingService;
import com.votingapp.dto.ApiResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.Optional;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/voting")
public class VotingController {
    @Autowired
    private VotingService votingService;
    
    @Autowired
    private UserRepository userRepository;
    
    @PostMapping("/vote")
    public ResponseEntity<?> castVote(@RequestBody VoteRequest voteRequest, Authentication authentication) {
        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
        Optional<User> user = userRepository.findByUsername(userPrincipal.getUsername());
        
        if (user.isPresent()) {
            try {
                Vote vote = votingService.castVote(
                    voteRequest.getEventId(), 
                    voteRequest.getCandidateId(), 
                    user.get()
                );
                return ResponseEntity.ok(new ApiResponse(true, "Vote cast successfully", vote));
            } catch (RuntimeException e) {
                return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
            }
        }
        return ResponseEntity.badRequest().body(new ApiResponse(false, "User not found"));
    }
    
    @GetMapping("/hasVoted/{eventId}")
    public ResponseEntity<?> hasUserVoted(@PathVariable Long eventId, Authentication authentication) {
        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
        boolean hasVoted = votingService.hasUserVoted(userPrincipal.getId(), eventId);
        return ResponseEntity.ok(new ApiResponse(true, "Vote status retrieved", hasVoted));
    }
}