package com.votingapp.repository;

import com.votingapp.model.Event;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface EventRepository extends JpaRepository<Event, Long> {
    Optional<Event> findByEventCode(String eventCode);
    Optional<Event> findByIdAndAdminId(Long eventId, Long adminId);
    boolean existsByEventCode(String eventCode);
}