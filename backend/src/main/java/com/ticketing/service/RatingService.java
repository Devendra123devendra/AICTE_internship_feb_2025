package com.ticketing.service;

import com.ticketing.dto.RatingRequest;
import com.ticketing.dto.RatingResponse;
import com.ticketing.dto.UserResponse;
import com.ticketing.model.Rating;
import com.ticketing.model.Ticket;
import com.ticketing.model.User;
import com.ticketing.repository.RatingRepository;
import com.ticketing.repository.TicketRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class RatingService {
    private final RatingRepository ratingRepository;
    private final TicketRepository ticketRepository;

    @Transactional
    public RatingResponse addRating(Long ticketId, RatingRequest request, User currentUser) {
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new RuntimeException("Ticket not found"));

        if (!ticket.getCreatedBy().getId().equals(currentUser.getId())) {
            throw new RuntimeException("Only ticket creator can rate");
        }

        if (ticket.getStatus() != Ticket.Status.RESOLVED && ticket.getStatus() != Ticket.Status.CLOSED) {
            throw new RuntimeException("Can only rate resolved or closed tickets");
        }

        if (ratingRepository.existsByTicketId(ticketId)) {
            throw new RuntimeException("Ticket already rated");
        }

        Rating rating = new Rating();
        rating.setRating(request.getRating());
        rating.setFeedback(request.getFeedback());
        rating.setTicket(ticket);
        rating.setUser(currentUser);

        rating = ratingRepository.save(rating);
        return mapToResponse(rating);
    }

    public RatingResponse getRatingByTicket(Long ticketId) {
        Rating rating = ratingRepository.findByTicketId(ticketId)
                .orElseThrow(() -> new RuntimeException("Rating not found"));
        return mapToResponse(rating);
    }

    private RatingResponse mapToResponse(Rating rating) {
        RatingResponse response = new RatingResponse();
        response.setId(rating.getId());
        response.setRating(rating.getRating());
        response.setFeedback(rating.getFeedback());
        response.setUser(mapUserToResponse(rating.getUser()));
        response.setCreatedAt(rating.getCreatedAt());
        return response;
    }

    private UserResponse mapUserToResponse(User user) {
        UserResponse response = new UserResponse();
        response.setId(user.getId());
        response.setUsername(user.getUsername());
        response.setEmail(user.getEmail());
        response.setRole(user.getRole().name());
        response.setEnabled(user.getEnabled());
        return response;
    }
}
