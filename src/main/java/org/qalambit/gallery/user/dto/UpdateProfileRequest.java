package org.qalambit.gallery.user.dto;

import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public record UpdateProfileRequest(@Size(max = 500) String bio) {}
