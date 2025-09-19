package com.votingapp.service;

import com.votingapp.dto.EventDTO;
import com.votingapp.dto.CandidateDTO;
import com.votingapp.model.Event;
import com.votingapp.model.Candidate;
import com.votingapp.model.User;
import com.votingapp.repository.EventRepository;
import com.votingapp.repository.CandidateRepository;
import com.votingapp.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class EventService {
    
    @Autowired
    private EventRepository eventRepository;
    
    @Autowired
    private CandidateRepository candidateRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    public EventDTO createEvent(EventDTO eventDTO) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        User adminUser = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        Event createdEvent = createEventWithAdmin(eventDTO, adminUser);
        return convertToDTO(createdEvent);
    }
    
    public Event createEventWithAdmin(EventDTO eventDTO, User adminUser) {
        Event event = new Event();
        event.setTitle(eventDTO.getTitle());
        event.setDescription(eventDTO.getDescription());
        event.setStartTime(convertToDate(eventDTO.getStartTime()));
        event.setEndTime(convertToDate(eventDTO.getEndTime()));
        event.setAdmin(adminUser);
        event.setStatus("ACTIVE");
        event.setEventCode(generateEventCode());
        
        Event savedEvent = eventRepository.save(event);
        
        if (eventDTO.getCandidates() != null) {
            for (CandidateDTO candidateDTO : eventDTO.getCandidates()) {
                Candidate candidate = new Candidate();
                candidate.setName(candidateDTO.getName());
                candidate.setDescription(candidateDTO.getDescription());
                candidate.setEvent(savedEvent);
                candidate.setVoteCount(candidateDTO.getVoteCount() != null ? candidateDTO.getVoteCount() : 0);
                candidateRepository.save(candidate);
            }
        }
        
        return savedEvent;
    }
    
    public List<EventDTO> getAllEvents() {
        return eventRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    public EventDTO getEventById(Long id) {
        Event event = eventRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Event not found"));
        return convertToDTO(event);
    }
    
    public EventDTO getEventByCode(String eventCode) {
        Event event = eventRepository.findByEventCode(eventCode)
                .orElseThrow(() -> new RuntimeException("Event not found"));
        return convertToDTO(event);
    }
    
    public Event addParticipantToEvent(String eventCode, User user) {
        Event event = eventRepository.findByEventCode(eventCode)
                .orElseThrow(() -> new RuntimeException("Event not found"));
        
        event.getParticipants().add(user);
        return eventRepository.save(event);
    }
    
    private Date convertToDate(LocalDateTime localDateTime) {
        if (localDateTime == null) {
            return null;
        }
        return Date.from(localDateTime.atZone(ZoneId.systemDefault()).toInstant());
    }
    
    private LocalDateTime convertToLocalDateTime(Date date) {
        if (date == null) {
            return null;
        }
        return date.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime();
    }
    
    private String generateEventCode() {
        return UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
    
    private EventDTO convertToDTO(Event event) {
        EventDTO dto = new EventDTO();
        dto.setId(event.getId());
        dto.setTitle(event.getTitle());
        dto.setDescription(event.getDescription());
        dto.setEventCode(event.getEventCode());
        dto.setStatus(event.getStatus());
        dto.setStartTime(convertToLocalDateTime(event.getStartTime()));
        dto.setEndTime(convertToLocalDateTime(event.getEndTime()));
        
        if (event.getCandidates() != null) {
            List<CandidateDTO> candidateDTOs = event.getCandidates().stream()
                    .map(candidate -> {
                        CandidateDTO candidateDTO = new CandidateDTO();
                        candidateDTO.setId(candidate.getId());
                        candidateDTO.setName(candidate.getName());
                        candidateDTO.setDescription(candidate.getDescription());
                        candidateDTO.setVoteCount(candidate.getVoteCount());
                        return candidateDTO;
                    })
                    .collect(Collectors.toList());
            dto.setCandidates(candidateDTOs);
        }
        
        return dto;
    }
}