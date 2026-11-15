package org.qalambit.gallery.model.dto;

import org.qalambit.gallery.model.Visibility;

import java.time.LocalDateTime;

public record ModelSummaryResponse(
        Long id,
        String title,
        String thumbnailUrl,
        Visibility visibility,
        String ownerUsername,
        LocalDateTime createdAt
) {}