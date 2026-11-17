package org.qalambit.gallery.model.dto;

import jakarta.validation.constraints.Size;
import org.qalambit.gallery.model.Visibility;

import java.util.List;
import java.util.Set;

public record UpdateModelRequest(
        @Size(min = 1, max = 100) String title,
        String description,
        Visibility  visibility,
        List<String> tags
) {
}
