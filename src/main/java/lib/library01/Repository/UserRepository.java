package lib.library01.Repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import lib.library01.Models.User;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);
}
