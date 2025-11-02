package com.ticketing.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class RatingResponse {
    private Long id;
    private Integer rating;
    private String feedback;
    private UserResponse user;
    private LocalDateTime createdAt;
}
