package mn.runclaim.controller;

import jakarta.validation.Valid;
import mn.runclaim.dto.ApiDtos.CompleteRunRequest;
import mn.runclaim.dto.ApiDtos.DashboardResponse;
import mn.runclaim.dto.ApiDtos.LeaderboardRow;
import mn.runclaim.dto.ApiDtos.RunResponse;
import mn.runclaim.dto.ApiDtos.TerritoryResponse;
import mn.runclaim.dto.ApiDtos.UserResponse;
import mn.runclaim.model.User;
import mn.runclaim.service.AuthService;
import mn.runclaim.service.GameService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class GameController {
    private final AuthService authService;
    private final GameService gameService;

    public GameController(AuthService authService, GameService gameService) {
        this.authService = authService;
        this.gameService = gameService;
    }

    @GetMapping("/dashboard")
    public DashboardResponse dashboard(@RequestHeader("Authorization") String token) {
        return gameService.dashboard(authService.requireUser(token));
    }

    @PostMapping("/runs/complete")
    public RunResponse completeRun(
            @RequestHeader("Authorization") String token,
            @Valid @RequestBody CompleteRunRequest request
    ) {
        return gameService.completeRun(authService.requireUser(token), request);
    }

    @GetMapping("/territories")
    public List<TerritoryResponse> territories() {
        return gameService.territories();
    }

    @GetMapping("/leaderboard")
    public List<LeaderboardRow> leaderboard() {
        return gameService.leaderboard();
    }

    @GetMapping("/users/search")
    public List<UserResponse> search(@RequestParam(defaultValue = "") String q) {
        return gameService.searchUsers(q).stream().map(authService::toResponse).toList();
    }
}
