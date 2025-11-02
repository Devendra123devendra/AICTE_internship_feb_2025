package com.ticketing.controller;

import com.ticketing.dto.RatingRequest;
import com.ticketing.dto.RatingResponse;
import com.ticketing.model.User;
import com.ticketing.repository.UserRepository;
import com.ticketing.security.UserDetailsImpl;
import com.ticketing.service.RatingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tickets/{ticketId}/rating")
@RequiredArgsConstructor
public class RatingController {
    private final RatingService ratingService;
    private final UserRepository userRepository;

    @PostMapping
    public ResponseEntity<RatingResponse> addRating(
            @PathVariable Long ticketId,
            @Valid @RequestBody RatingRequest request,
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        User currentUser = userRepository.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));
        return ResponseEntity.ok(ratingService.addRating(ticketId, request, currentUser));
    }

    @GetMapping
    public ResponseEntity<RatingResponse> getRating(@PathVariable Long ticketId) {
        return ResponseEntity.ok(ratingService.getRatingByTicket(ticketId));
    }
}
