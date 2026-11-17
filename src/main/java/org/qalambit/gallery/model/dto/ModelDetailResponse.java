package org.qalambit.gallery.model.dto;

import org.qalambit.gallery.model.Visibility;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

public record ModelDetailResponse(
        Long id,
        String title,
        String description,
        String fileUrl,
        String thumbnailUrl,
        Visibility visibility,
        OwnerInfo owner,
        LocalDateTime createdAt,
        List<String> tags
) {
    public record OwnerInfo(Long id, String username) {}
}
