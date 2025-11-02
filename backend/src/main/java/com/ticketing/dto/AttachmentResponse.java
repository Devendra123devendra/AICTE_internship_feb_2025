package com.ticketing.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class AttachmentResponse {
    private Long id;
    private String filename;
    private String contentType;
    private Long fileSize;
    private UserResponse uploadedBy;
    private LocalDateTime uploadedAt;
}
