package org.qalambit.gallery.model.dto;

import org.qalambit.gallery.model.Visibility;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

public record ModelSummaryResponse(
        Long id,
        String title,
        String thumbnailUrl,
        Visibility visibility,
        String ownerUsername,
        LocalDateTime createdAt,
        List<String> tags,
        long likeCount
) implements Serializable {}