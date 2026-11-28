package org.qalambit.gallery.user;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.qalambit.gallery.model.ModelService;
import org.qalambit.gallery.model.dto.ModelSummaryResponse;
import org.qalambit.gallery.user.dto.PublicUserResponse;
import org.qalambit.gallery.user.dto.UpdateProfileRequest;
import org.qalambit.gallery.user.dto.UserResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final ModelService modelService;

    @GetMapping("/me")
    public UserResponse me(@AuthenticationPrincipal Jwt jwt) {
        return userService.getById(Long.valueOf(jwt.getSubject()));
    }

    @GetMapping("/{username}")
    public PublicUserResponse profile(@PathVariable String username) {
        return userService.getPublicProfile(username);
    }

    @GetMapping("/{username}/models")
    public Page<ModelSummaryResponse> models(
            @PathVariable String username,
            @AuthenticationPrincipal Jwt jwt,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC)
            Pageable pageable) {
        Long ownerId = userService.getPublicProfile(username).id();
        Long viewerId = jwt == null ? null : Long.valueOf(jwt.getSubject());
        return modelService.listByOwner(ownerId, viewerId, pageable);
    }

    @PatchMapping("/me")
    public UserResponse updateMe(@AuthenticationPrincipal Jwt jwt,
                                 @Valid @RequestBody UpdateProfileRequest request) {
        return userService.updateProfile(Long.valueOf(jwt.getSubject()), request);
    }

}
