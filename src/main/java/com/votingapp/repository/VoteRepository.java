package com.votingapp.repository;

import com.votingapp.model.Vote;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface VoteRepository extends JpaRepository<Vote, Long> {
    List<Vote> findByEventId(Long eventId);
    boolean existsByUserIdAndEventId(Long userId, Long eventId);
    int countByCandidateId(Long candidateId);
}