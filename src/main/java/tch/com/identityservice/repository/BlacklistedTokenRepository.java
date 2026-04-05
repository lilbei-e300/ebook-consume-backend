package tch.com.identityservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import tch.com.identityservice.entity.BlacklistedToken;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface BlacklistedTokenRepository extends JpaRepository<BlacklistedToken, Integer> {
    boolean existsByToken(String token);

    @Query("SELECT b FROM BlacklistedToken b WHERE b.expiryDate < ?1")
    List<BlacklistedToken> findExpiredTokens(LocalDateTime now);
}