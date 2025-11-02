package com.ticketing.dto;

import com.ticketing.model.Ticket;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class TicketResponse {
    private Long id;
    private String subject;
    private String description;
    private Ticket.Status status;
    private Ticket.Priority priority;
    private UserResponse createdBy;
    private UserResponse assignedTo;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Integer commentsCount;
    private Integer attachmentsCount;
    private RatingResponse rating;
}
