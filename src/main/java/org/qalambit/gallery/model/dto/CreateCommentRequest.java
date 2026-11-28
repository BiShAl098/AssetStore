package org.qalambit.gallery.model.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public record CreateCommentRequest(@NotBlank @Size(max = 1000) String content) {}

