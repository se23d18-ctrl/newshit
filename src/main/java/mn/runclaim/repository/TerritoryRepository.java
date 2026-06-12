package mn.runclaim.repository;

import mn.runclaim.model.Territory;
import mn.runclaim.model.User;
import java.util.List;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TerritoryRepository extends JpaRepository<Territory, Long> {
    boolean existsByPolygonCoordinates(String polygonCoordinates);

    @EntityGraph(attributePaths = "user")
    List<Territory> findAll();

    @EntityGraph(attributePaths = "user")
    List<Territory> findByUserOrderByCreatedAtDesc(User user);
}
