package org.qalambit.gallery.user.dto;

import java.time.LocalDateTime;

public record PublicUserResponse(Long id, String username, String bio, LocalDateTime createdAt) {}
