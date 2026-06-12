package mn.runclaim.repository;

import mn.runclaim.model.Coordinate;
import mn.runclaim.model.Run;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CoordinateRepository extends JpaRepository<Coordinate, Long> {
    List<Coordinate> findByRunOrderByTimestampAsc(Run run);
}
