package mn.runclaim.controller;

import jakarta.validation.Valid;
import mn.runclaim.dto.ApiDtos.AuthResponse;
import mn.runclaim.dto.ApiDtos.LoginRequest;
import mn.runclaim.dto.ApiDtos.MessageResponse;
import mn.runclaim.dto.ApiDtos.RegisterRequest;
import mn.runclaim.dto.ApiDtos.UserResponse;
import mn.runclaim.model.User;
import mn.runclaim.service.AuthService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public AuthResponse register(@Valid @RequestBody RegisterRequest request) {
        return authService.register(request);
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @PostMapping("/logout")
    public MessageResponse logout(@RequestHeader("Authorization") String token) {
        authService.logout(token);
        return new MessageResponse("Logged out.");
    }

    @GetMapping("/profile")
    public UserResponse profile(@RequestHeader("Authorization") String token) {
        User user = authService.requireUser(token);
        return authService.toResponse(user);
    }
}
