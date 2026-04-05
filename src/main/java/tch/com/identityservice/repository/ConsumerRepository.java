package tch.com.identityservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tch.com.identityservice.entity.Consumer;

import java.util.Optional;

public interface ConsumerRepository extends JpaRepository<Consumer, Long> {
    Optional<Consumer> findByUsername(String username);

    Optional<Consumer> findByEmail(String email);

    boolean existsByEmail(String email);

    boolean existsByUsername(String username);
}