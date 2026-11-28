package org.qalambit.gallery.model.dto;

import java.time.LocalDateTime;

public record CommentResponse(Long id, String content, AuthorInfo author, LocalDateTime createdAt) {
    public record AuthorInfo(Long id, String username) {}
}