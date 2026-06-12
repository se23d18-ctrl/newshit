package mn.runclaim.repository;

import mn.runclaim.model.User;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {
    boolean existsByUsername(String username);
    boolean existsByEmail(String email);
    Optional<User> findByUsername(String username);
    Optional<User> findByEmail(String email);
    List<User> findTop10ByOrderByTotalAreaDesc();
    List<User> findTop10ByUsernameContainingIgnoreCaseOrderByUsernameAsc(String username);
}
