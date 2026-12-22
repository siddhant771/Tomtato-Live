
package com.tomato.live.auth;

import com.tomato.live.auth.dto.LoginRequest;
import com.tomato.live.auth.dto.LoginResponse;
import com.tomato.live.auth.dto.RegisterRequest;
import com.tomato.live.auth.entity.User;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Object> register(
            @Valid @RequestBody RegisterRequest request
    ) {

        User user = authService.register(request);

        return Map.of(
                "id", user.getId(),
                "name", user.getName(),
                "email", user.getEmail(),
                "role", user.getRole()
        );
    }
    @PostMapping("/login")
    public LoginResponse login(
            @Valid @RequestBody LoginRequest request
    ) {
        return authService.login(request);
    }
    @GetMapping("/me")
    public Map<String, Object> getCurrentUser(
            org.springframework.security.core.Authentication authentication
    ) {
        return Map.of(
                "email", authentication.getName(),
                "role", authentication.getAuthorities()
                        .iterator()
                        .next()
                        .getAuthority()
        );
    }
}
