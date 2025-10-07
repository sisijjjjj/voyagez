package com.example.voyagez.Repository;

import com.example.voyagez.Entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    // Doit retourner Optional<User>
    User findByUsername(String username);

    // Doit retourner Optional<User>
    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);
    boolean existsByUsername(String username);
}