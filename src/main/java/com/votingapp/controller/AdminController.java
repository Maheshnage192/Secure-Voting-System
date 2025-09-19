package com.votingapp.controller;

import com.votingapp.model.User;
import com.votingapp.model.Event;
import com.votingapp.dto.EventDTO;
import com.votingapp.service.UserService;
import com.votingapp.service.EventService;
import com.votingapp.dto.ApiResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.time.ZoneId;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/admin")
public class AdminController {
    @Autowired
    private UserService userService;
    
    @Autowired
    private EventService eventService;
    
    @PostMapping("/events")
    public ResponseEntity<?> createEvent(@RequestBody EventDTO eventDTO) {
        try {
            // Get the currently authenticated admin user from SecurityContext
            Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
            User currentUser;
            
            if (principal instanceof UserDetails) {
                String username = ((UserDetails) principal).getUsername();
                currentUser = userService.getUserByUsername(username)
                    .orElseThrow(() -> new RuntimeException("User not found in database"));
            } else {
                throw new RuntimeException("User not authenticated properly");
            }
            
            // Call the service method with both DTO and User
            Event createdEvent = eventService.createEventWithAdmin(eventDTO, currentUser);
            
            // Convert the returned Event back to DTO for response
            EventDTO responseDTO = new EventDTO();
            responseDTO.setId(createdEvent.getId());
            responseDTO.setTitle(createdEvent.getTitle());
            responseDTO.setDescription(createdEvent.getDescription());
            responseDTO.setStartTime(convertToLocalDateTime(createdEvent.getStartTime()));
            responseDTO.setEndTime(convertToLocalDateTime(createdEvent.getEndTime()));
            responseDTO.setEventCode(createdEvent.getEventCode());
            responseDTO.setStatus(createdEvent.getStatus());
            
            return ResponseEntity.ok(new ApiResponse(true, "Event created successfully", responseDTO));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(new ApiResponse(false, "Error creating event: " + e.getMessage()));
        }
    }
    
    @GetMapping("/users/unverified")
    public ResponseEntity<?> getUnverifiedUsers() {
        List<User> unverifiedUsers = userService.getUnverifiedUsers();
        return ResponseEntity.ok(new ApiResponse(true, "Unverified users retrieved", unverifiedUsers));
    }
    
    @PostMapping("/users/{userId}/verify")
    public ResponseEntity<?> verifyUser(@PathVariable Long userId) {
        User verifiedUser = userService.verifyUser(userId);
        if (verifiedUser != null) {
            return ResponseEntity.ok(new ApiResponse(true, "User verified successfully", verifiedUser));
        }
        return ResponseEntity.badRequest().body(new ApiResponse(false, "User not found"));
    }
    
    @GetMapping("/users")
    public ResponseEntity<?> getAllUsers() {
        List<User> users = userService.getAllUsers();
        return ResponseEntity.ok(new ApiResponse(true, "Users retrieved successfully", users));
    }
    
    // Helper method to convert Date to LocalDateTime
    private java.time.LocalDateTime convertToLocalDateTime(java.util.Date date) {
        if (date == null) {
            return null;
        }
        return date.toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalDateTime();
    }
}