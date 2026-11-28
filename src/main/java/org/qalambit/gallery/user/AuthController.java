package org.qalambit.gallery.user;


import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.qalambit.gallery.security.service.JwtService;
import org.qalambit.gallery.security.service.TokenBlocklist;
import org.qalambit.gallery.user.dto.AuthResponse;
import org.qalambit.gallery.user.dto.LoginRequest;
import org.qalambit.gallery.user.dto.RegisterRequest;
import org.qalambit.gallery.user.dto.UserResponse;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;
    private final TokenBlocklist tokenBlocklist;

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse register(@Valid @RequestBody RegisterRequest request) {
        return userService.register(request);
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return userService.login(request);
    }

    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(@AuthenticationPrincipal Jwt jwt) {
        tokenBlocklist.block(jwt.getId(), jwt.getExpiresAt());
    }

}