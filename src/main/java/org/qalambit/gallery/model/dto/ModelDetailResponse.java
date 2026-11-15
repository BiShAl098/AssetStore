package org.qalambit.gallery.model.dto;

import org.qalambit.gallery.model.Visibility;

import java.time.LocalDateTime;

public record ModelDetailResponse(
        Long id,
        String title,
        String description,
        String fileUrl,
        String thumbnailUrl,
        Visibility visibility,
        OwnerInfo owner,
        LocalDateTime createdAt
) {
    public record OwnerInfo(Long id, String username) {}
}
