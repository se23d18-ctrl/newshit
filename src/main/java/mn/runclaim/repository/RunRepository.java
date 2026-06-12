package mn.runclaim.repository;

import mn.runclaim.model.Run;
import mn.runclaim.model.User;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface RunRepository extends JpaRepository<Run, Long> {
    List<Run> findByUserOrderByStartTimeDesc(User user);
    long countByUser(User user);

    @Query("select coalesce(sum(r.distance), 0) from Run r where r.user = ?1")
    Double totalDistanceByUser(User user);
}
