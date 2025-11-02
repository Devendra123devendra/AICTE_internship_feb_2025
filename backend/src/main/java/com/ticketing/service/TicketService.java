package com.ticketing.service;

import com.ticketing.dto.*;
import com.ticketing.model.Ticket;
import com.ticketing.model.User;
import com.ticketing.repository.TicketRepository;
import com.ticketing.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TicketService {
    private final TicketRepository ticketRepository;
    private final UserRepository userRepository;

    @Transactional
    public TicketResponse createTicket(TicketRequest request, User currentUser) {
        Ticket ticket = new Ticket();
        ticket.setSubject(request.getSubject());
        ticket.setDescription(request.getDescription());
        ticket.setPriority(request.getPriority());
        ticket.setStatus(Ticket.Status.OPEN);
        ticket.setCreatedBy(currentUser);

        if (request.getAssignedToId() != null) {
            User assignedUser = userRepository.findById(request.getAssignedToId())
                    .orElseThrow(() -> new RuntimeException("Assigned user not found"));
            ticket.setAssignedTo(assignedUser);
        }

        ticket = ticketRepository.save(ticket);
        return mapToResponse(ticket);
    }

    public List<TicketResponse> getAllTickets() {
        return ticketRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public List<TicketResponse> getMyTickets(User currentUser) {
        return ticketRepository.findByCreatedBy(currentUser).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public List<TicketResponse> getAssignedTickets(User currentUser) {
        return ticketRepository.findByAssignedTo(currentUser).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public TicketResponse getTicketById(Long id, User currentUser) {
        Ticket ticket = ticketRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Ticket not found"));

        if (!canAccessTicket(ticket, currentUser)) {
            throw new RuntimeException("Access denied");
        }

        return mapToResponse(ticket);
    }

    @Transactional
    public TicketResponse updateTicket(Long id, TicketRequest request, User currentUser) {
        Ticket ticket = ticketRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Ticket not found"));

        if (!canModifyTicket(ticket, currentUser)) {
            throw new RuntimeException("Access denied");
        }

        ticket.setSubject(request.getSubject());
        ticket.setDescription(request.getDescription());
        ticket.setPriority(request.getPriority());

        if (request.getAssignedToId() != null) {
            User assignedUser = userRepository.findById(request.getAssignedToId())
                    .orElseThrow(() -> new RuntimeException("Assigned user not found"));
            ticket.setAssignedTo(assignedUser);
        }

        ticket = ticketRepository.save(ticket);
        return mapToResponse(ticket);
    }

    @Transactional
    public TicketResponse updateTicketStatus(Long id, Ticket.Status status, User currentUser) {
        Ticket ticket = ticketRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Ticket not found"));

        if (!canModifyTicket(ticket, currentUser)) {
            throw new RuntimeException("Access denied");
        }

        ticket.setStatus(status);
        ticket = ticketRepository.save(ticket);
        return mapToResponse(ticket);
    }

    @Transactional
    public void deleteTicket(Long id, User currentUser) {
        Ticket ticket = ticketRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Ticket not found"));

        if (!isAdmin(currentUser) && !ticket.getCreatedBy().getId().equals(currentUser.getId())) {
            throw new RuntimeException("Access denied");
        }

        ticketRepository.delete(ticket);
    }

    public List<TicketResponse> searchTickets(String keyword) {
        return ticketRepository.searchByKeyword(keyword).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public List<TicketResponse> filterByStatus(Ticket.Status status) {
        return ticketRepository.findByStatus(status).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public List<TicketResponse> filterByPriority(Ticket.Priority priority) {
        return ticketRepository.findByPriority(priority).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private boolean canAccessTicket(Ticket ticket, User user) {
        return isAdmin(user) || 
               ticket.getCreatedBy().getId().equals(user.getId()) ||
               (ticket.getAssignedTo() != null && ticket.getAssignedTo().getId().equals(user.getId()));
    }

    private boolean canModifyTicket(Ticket ticket, User user) {
        return isAdmin(user) || 
               isSupportAgent(user) ||
               ticket.getCreatedBy().getId().equals(user.getId());
    }

    private boolean isAdmin(User user) {
        return user.getRole() == User.Role.ADMIN;
    }

    private boolean isSupportAgent(User user) {
        return user.getRole() == User.Role.SUPPORT_AGENT;
    }

    private TicketResponse mapToResponse(Ticket ticket) {
        TicketResponse response = new TicketResponse();
        response.setId(ticket.getId());
        response.setSubject(ticket.getSubject());
        response.setDescription(ticket.getDescription());
        response.setStatus(ticket.getStatus());
        response.setPriority(ticket.getPriority());
        response.setCreatedBy(mapUserToResponse(ticket.getCreatedBy()));
        response.setAssignedTo(ticket.getAssignedTo() != null ? mapUserToResponse(ticket.getAssignedTo()) : null);
        response.setCreatedAt(ticket.getCreatedAt());
        response.setUpdatedAt(ticket.getUpdatedAt());
        response.setCommentsCount(ticket.getComments().size());
        response.setAttachmentsCount(ticket.getAttachments().size());
        response.setRating(ticket.getRating() != null ? mapRatingToResponse(ticket.getRating()) : null);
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

    private RatingResponse mapRatingToResponse(com.ticketing.model.Rating rating) {
        RatingResponse response = new RatingResponse();
        response.setId(rating.getId());
        response.setRating(rating.getRating());
        response.setFeedback(rating.getFeedback());
        response.setUser(mapUserToResponse(rating.getUser()));
        response.setCreatedAt(rating.getCreatedAt());
        return response;
    }
}
