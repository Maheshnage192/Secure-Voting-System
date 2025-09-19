package com.votingapp.service;

import com.votingapp.model.Vote;
import com.votingapp.model.Event;
import com.votingapp.model.Candidate;
import com.votingapp.model.User;
import com.votingapp.repository.VoteRepository;
import com.votingapp.repository.EventRepository;
import com.votingapp.repository.CandidateRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.Date;
import java.util.Optional;

@Service
public class VotingService {
    @Autowired
    private VoteRepository voteRepository;
    
    @Autowired
    private EventRepository eventRepository;
    
    @Autowired
    private CandidateRepository candidateRepository;
    
    public Vote castVote(Long eventId, Long candidateId, User user) {
        Optional<Event> eventOpt = eventRepository.findById(eventId);
        Optional<Candidate> candidateOpt = candidateRepository.findById(candidateId);
        
        if (eventOpt.isPresent() && candidateOpt.isPresent()) {
            Event event = eventOpt.get();
            Candidate candidate = candidateOpt.get();
            
            if (voteRepository.existsByUserIdAndEventId(user.getId(), eventId)) {
                throw new RuntimeException("User has already voted in this event");
            }
            
            if (!"VOTING".equals(event.getStatus())) {
                throw new RuntimeException("Event is not in voting phase");
            }
            
            Vote vote = new Vote();
            vote.setUser(user);
            vote.setEvent(event);
            vote.setCandidate(candidate);
            vote.setVoteTime(new Date());
            
            candidate.setVoteCount(candidate.getVoteCount() + 1);
            candidateRepository.save(candidate);
            
            return voteRepository.save(vote);
        }
        throw new RuntimeException("Event or candidate not found");
    }
    
    public int getVoteCountForCandidate(Long candidateId) {
        return voteRepository.countByCandidateId(candidateId);
    }
    
    public boolean hasUserVoted(Long userId, Long eventId) {
        return voteRepository.existsByUserIdAndEventId(userId, eventId);
    }
}