package com.votingapp.controller;

import com.votingapp.dto.EventDTO;
import com.votingapp.model.Event;
import com.votingapp.model.User;
import com.votingapp.repository.EventRepository;
import com.votingapp.repository.UserRepository;
import com.votingapp.security.UserPrincipal;
import com.votingapp.service.EventService;
import com.votingapp.dto.ApiResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Optional;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/events")
public class EventController {
    @Autowired
    private EventService eventService;
    
    @Autowired
    private EventRepository eventRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @GetMapping
    public ResponseEntity<?> getAllEvents() {
        List<EventDTO> events = eventService.getAllEvents();
        return ResponseEntity.ok(new ApiResponse(true, "Events retrieved successfully", events));
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<?> getEventById(@PathVariable Long id) {
        try {
            EventDTO event = eventService.getEventById(id);
            return ResponseEntity.ok(new ApiResponse(true, "Event retrieved successfully", event));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, "Event not found"));
        }
    }
    
    @GetMapping("/code/{eventCode}")
    public ResponseEntity<?> getEventByCode(@PathVariable String eventCode) {
        try {
            EventDTO event = eventService.getEventByCode(eventCode);
            return ResponseEntity.ok(new ApiResponse(true, "Event retrieved successfully", event));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, "Event not found"));
        }
    }
    
    @PostMapping
    public ResponseEntity<?> createEvent(@RequestBody EventDTO eventDTO, Authentication authentication) {
        try {
            EventDTO createdEvent = eventService.createEvent(eventDTO);
            return ResponseEntity.ok(new ApiResponse(true, "Event created successfully", createdEvent));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
        }
    }
    
    @PostMapping("/{eventCode}/join")
    public ResponseEntity<?> joinEvent(@PathVariable String eventCode, Authentication authentication) {
        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
        Optional<User> currentUser = userRepository.findByUsername(userPrincipal.getUsername());
        
        if (currentUser.isPresent()) {
            try {
                Event event = eventService.addParticipantToEvent(eventCode, currentUser.get());
                return ResponseEntity.ok(new ApiResponse(true, "Joined event successfully", event));
            } catch (RuntimeException e) {
                return ResponseEntity.badRequest().body(new ApiResponse(false, e.getMessage()));
            }
        }
        return ResponseEntity.badRequest().body(new ApiResponse(false, "User not found"));
    }
}