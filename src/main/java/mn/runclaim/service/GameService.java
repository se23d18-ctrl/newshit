package mn.runclaim.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import mn.runclaim.dto.ApiDtos.CompleteRunRequest;
import mn.runclaim.dto.ApiDtos.CoordinateRequest;
import mn.runclaim.dto.ApiDtos.DashboardResponse;
import mn.runclaim.dto.ApiDtos.LeaderboardRow;
import mn.runclaim.dto.ApiDtos.RunResponse;
import mn.runclaim.dto.ApiDtos.TerritoryResponse;
import mn.runclaim.model.Coordinate;
import mn.runclaim.model.Run;
import mn.runclaim.model.Territory;
import mn.runclaim.model.User;
import mn.runclaim.repository.CoordinateRepository;
import mn.runclaim.repository.RunRepository;
import mn.runclaim.repository.TerritoryRepository;
import mn.runclaim.repository.UserRepository;
import java.time.Instant;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class GameService {
    private final RunRepository runRepository;
    private final CoordinateRepository coordinateRepository;
    private final TerritoryRepository territoryRepository;
    private final UserRepository userRepository;
    private final GeoService geoService;
    private final ObjectMapper objectMapper;

    public GameService(
            RunRepository runRepository,
            CoordinateRepository coordinateRepository,
            TerritoryRepository territoryRepository,
            UserRepository userRepository,
            GeoService geoService,
            ObjectMapper objectMapper
    ) {
        this.runRepository = runRepository;
        this.coordinateRepository = coordinateRepository;
        this.territoryRepository = territoryRepository;
        this.userRepository = userRepository;
        this.geoService = geoService;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public RunResponse completeRun(User user, CompleteRunRequest request) {
        List<CoordinateRequest> points = request.coordinates();
        Run run = new Run();
        run.setUser(user);
        run.setStartTime(request.startTime() == null ? Instant.now() : request.startTime());
        run.setEndTime(request.endTime() == null ? Instant.now() : request.endTime());
        run.setDuration(request.duration() == null ? 0L : request.duration());
        run.setDistance(request.distance() == null ? geoService.distanceMeters(points) : request.distance());
        Run savedRun = runRepository.save(run);

        for (CoordinateRequest point : points) {
            Coordinate coordinate = new Coordinate();
            coordinate.setRun(savedRun);
            coordinate.setLatitude(point.latitude());
            coordinate.setLongitude(point.longitude());
            coordinate.setTimestamp(point.timestamp() == null ? Instant.now() : point.timestamp());
            coordinateRepository.save(coordinate);
        }

        List<CoordinateRequest> polygon = geoService.closePolygonIfPossible(points);
        double area = geoService.polygonAreaSquareMeters(polygon);
        if (area >= 100) {
            String polygonJson = toJson(polygon);
            if (!territoryRepository.existsByPolygonCoordinates(polygonJson)) {
                Territory territory = new Territory();
                territory.setUser(user);
                territory.setAreaSize(area);
                territory.setPolygonCoordinates(polygonJson);
                territory.setCreatedAt(Instant.now());
                territoryRepository.save(territory);

                user.setTotalArea(user.getTotalArea() + area);
                userRepository.save(user);
                savedRun.setAreaClaimed(area);
                runRepository.save(savedRun);
            }
        }

        return toRunResponse(savedRun);
    }

    public DashboardResponse dashboard(User user) {
        List<RunResponse> runs = runRepository.findByUserOrderByStartTimeDesc(user).stream()
                .limit(10)
                .map(this::toRunResponse)
                .toList();
        List<TerritoryResponse> territories = territoryRepository.findByUserOrderByCreatedAtDesc(user).stream()
                .map(this::toTerritoryResponse)
                .toList();
        return new DashboardResponse(
                user.getTotalArea(),
                runRepository.totalDistanceByUser(user),
                runRepository.countByUser(user),
                runs,
                territories
        );
    }

    public List<LeaderboardRow> leaderboard() {
        AtomicLong rank = new AtomicLong(1);
        return userRepository.findTop10ByOrderByTotalAreaDesc().stream()
                .map(user -> new LeaderboardRow(
                        rank.getAndIncrement(),
                        user.getUsername(),
                        user.getTotalArea(),
                        runRepository.totalDistanceByUser(user),
                        user.getColor()
                ))
                .toList();
    }

    public List<TerritoryResponse> territories() {
        return territoryRepository.findAll().stream().map(this::toTerritoryResponse).toList();
    }

    public List<User> searchUsers(String query) {
        return userRepository.findTop10ByUsernameContainingIgnoreCaseOrderByUsernameAsc(query);
    }

    private RunResponse toRunResponse(Run run) {
        List<CoordinateRequest> coordinates = coordinateRepository.findByRunOrderByTimestampAsc(run).stream()
                .map(c -> new CoordinateRequest(c.getLatitude(), c.getLongitude(), c.getTimestamp()))
                .toList();
        return new RunResponse(
                run.getId(),
                run.getStartTime(),
                run.getEndTime(),
                run.getDistance(),
                run.getDuration(),
                run.getAreaClaimed(),
                coordinates
        );
    }

    private TerritoryResponse toTerritoryResponse(Territory territory) {
        User owner = territory.getUser();
        return new TerritoryResponse(
                territory.getId(),
                owner.getId(),
                owner.getUsername(),
                owner.getColor(),
                territory.getAreaSize(),
                territory.getPolygonCoordinates(),
                territory.getCreatedAt()
        );
    }

    private String toJson(List<CoordinateRequest> polygon) {
        try {
            return objectMapper.writeValueAsString(polygon);
        } catch (JsonProcessingException exception) {
            throw new IllegalArgumentException("Unable to save territory polygon.");
        }
    }
}
