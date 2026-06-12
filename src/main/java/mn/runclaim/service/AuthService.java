package mn.runclaim.service;

import mn.runclaim.dto.ApiDtos.AuthResponse;
import mn.runclaim.dto.ApiDtos.LoginRequest;
import mn.runclaim.dto.ApiDtos.RegisterRequest;
import mn.runclaim.dto.ApiDtos.UserResponse;
import mn.runclaim.model.User;
import mn.runclaim.repository.UserRepository;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final Map<String, Long> activeTokens = new ConcurrentHashMap<>();

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByUsername(request.username())) {
            throw new IllegalArgumentException("Username is already taken.");
        }
        if (userRepository.existsByEmail(request.email())) {
            throw new IllegalArgumentException("Email is already registered.");
        }

        User user = new User();
        user.setUsername(request.username().trim());
        user.setEmail(request.email().trim().toLowerCase());
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setColor(generateColor(request.username()));
        User saved = userRepository.save(user);
        return issueToken(saved);
    }

    public AuthResponse login(LoginRequest request) {
        String login = request.username().trim();
        User user = userRepository.findByUsername(login)
                .or(() -> userRepository.findByEmail(login.toLowerCase()))
                .orElseThrow(() -> new IllegalArgumentException("Invalid username or password."));
        if (!passwordEncoder.matches(request.password(), user.getPassword())) {
            throw new IllegalArgumentException("Invalid username or password.");
        }
        return issueToken(user);
    }

    public void logout(String token) {
        activeTokens.remove(cleanToken(token));
    }

    public User requireUser(String authHeader) {
        String token = cleanToken(authHeader);
        Long userId = Optional.ofNullable(activeTokens.get(token))
                .orElseThrow(() -> new IllegalArgumentException("Login required."));
        return userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found."));
    }

    public UserResponse toResponse(User user) {
        return new UserResponse(user.getId(), user.getUsername(), user.getEmail(), user.getTotalArea(), user.getColor());
    }

    private AuthResponse issueToken(User user) {
        String token = UUID.randomUUID().toString();
        activeTokens.put(token, user.getId());
        return new AuthResponse(token, toResponse(user));
    }

    private String cleanToken(String authHeader) {
        if (authHeader == null || authHeader.isBlank()) {
            throw new IllegalArgumentException("Login required.");
        }
        return authHeader.replace("Bearer ", "").trim();
    }

    private String generateColor(String seed) {
        String[] palette = {"#2563eb", "#0891b2", "#16a34a", "#f59e0b", "#dc2626", "#7c3aed", "#0f766e"};
        return palette[Math.abs(seed.hashCode()) % palette.length];
    }
}
