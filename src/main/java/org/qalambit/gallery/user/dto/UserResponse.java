
package org.qalambit.gallery.user.dto;

import org.qalambit.gallery.user.Role;

public record UserResponse(Long id, String username, String email, Role role, String bio) {}
