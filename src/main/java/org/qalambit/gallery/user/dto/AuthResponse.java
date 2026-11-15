package org.qalambit.gallery.user.dto;

public record AuthResponse(String token, UserResponse user) {}