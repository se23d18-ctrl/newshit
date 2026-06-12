package mn.runclaim.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import java.time.Instant;
import java.util.List;

public class ApiDtos {
    public record RegisterRequest(
            @NotBlank String username,
            @Email @NotBlank String email,
            @NotBlank String password
    ) {}

    public record LoginRequest(@NotBlank String username, @NotBlank String password) {}

    public record AuthResponse(String token, UserResponse user) {}

    public record UserResponse(Long id, String username, String email, Double totalArea, String color) {}

    public record CoordinateRequest(Double latitude, Double longitude, Instant timestamp) {}

    public record CompleteRunRequest(
            Instant startTime,
            Instant endTime,
            Double distance,
            Long duration,
            @NotEmpty List<CoordinateRequest> coordinates
    ) {}

    public record RunResponse(
            Long id,
            Instant startTime,
            Instant endTime,
            Double distance,
            Long duration,
            Double areaClaimed,
            List<CoordinateRequest> coordinates
    ) {}

    public record TerritoryResponse(
            Long id,
            Long userId,
            String username,
            String color,
            Double areaSize,
            String polygonCoordinates,
            Instant createdAt
    ) {}

    public record DashboardResponse(
            Double totalArea,
            Double totalDistance,
            Long completedRuns,
            List<RunResponse> recentRuns,
            List<TerritoryResponse> territories
    ) {}

    public record LeaderboardRow(Long rank, String username, Double totalArea, Double totalDistance, String color) {}

    public record MessageResponse(String message) {}
}
