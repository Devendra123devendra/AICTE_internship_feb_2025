package com.ticketing.controller;

import com.ticketing.dto.AttachmentResponse;
import com.ticketing.model.Attachment;
import com.ticketing.model.User;
import com.ticketing.repository.UserRepository;
import com.ticketing.security.UserDetailsImpl;
import com.ticketing.service.FileStorageService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/tickets/{ticketId}/attachments")
@RequiredArgsConstructor
public class FileController {
    private final FileStorageService fileStorageService;
    private final UserRepository userRepository;

    @PostMapping
    public ResponseEntity<AttachmentResponse> uploadFile(
            @PathVariable Long ticketId,
            @RequestParam("file") MultipartFile file,
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        User currentUser = userRepository.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));
        return ResponseEntity.ok(fileStorageService.uploadFile(ticketId, file, currentUser));
    }

    @GetMapping
    public ResponseEntity<List<AttachmentResponse>> getAttachments(@PathVariable Long ticketId) {
        return ResponseEntity.ok(fileStorageService.getAttachmentsByTicket(ticketId));
    }

    @GetMapping("/{attachmentId}/download")
    public ResponseEntity<Resource> downloadFile(@PathVariable Long ticketId, @PathVariable Long attachmentId) {
        Resource resource = fileStorageService.loadFileAsResource(attachmentId);
        Attachment attachment = fileStorageService.getAttachment(attachmentId);

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(attachment.getContentType()))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + attachment.getFilename() + "\"")
                .body(resource);
    }

    @DeleteMapping("/{attachmentId}")
    public ResponseEntity<Void> deleteAttachment(
            @PathVariable Long ticketId,
            @PathVariable Long attachmentId,
            @AuthenticationPrincipal UserDetailsImpl userDetails) {
        User currentUser = userRepository.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));
        fileStorageService.deleteAttachment(attachmentId, currentUser);
        return ResponseEntity.noContent().build();
    }
}
