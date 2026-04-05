package tch.com.identityservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import tch.com.identityservice.entity.SystemLog;
import tch.com.identityservice.entity.User;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface SystemLogRepository extends JpaRepository<SystemLog, Long> {
        List<SystemLog> findByLogLevel(String logLevel);

        List<SystemLog> findBySource(String source);

        List<SystemLog> findByUsername(String username);

        List<SystemLog> findByTimestampBetween(LocalDateTime start, LocalDateTime end);

        List<SystemLog> findByTimestampBetweenAndLogLevel(LocalDateTime start, LocalDateTime end, String logLevel);

        List<SystemLog> findByTimestampBetweenAndSource(LocalDateTime start, LocalDateTime end, String source);

        List<SystemLog> findByTimestampBetweenAndLogLevelAndSource(LocalDateTime start, LocalDateTime end,
                        String logLevel,
                        String source);

        List<SystemLog> findByLogLevelAndTimestampBetween(String logLevel, LocalDateTime start, LocalDateTime end);

        List<SystemLog> findBySourceAndTimestampBetween(String source, LocalDateTime start, LocalDateTime end);

        Long countByLogLevelAndTimestampBetween(String logLevel, LocalDateTime start, LocalDateTime end);

        List<SystemLog> findByUser(User user);

        List<SystemLog> findByAction(String action);

        List<SystemLog> findTop100ByOrderByTimestampDesc();

        List<SystemLog> findTop10ByUserOrderByTimestampDesc(User user);

        @Query("SELECT AVG(s.responseTime) FROM SystemLog s WHERE s.loggedAt BETWEEN :startDate AND :endDate")
        Double getAverageResponseTime(@Param("startDate") LocalDateTime startDate,
                        @Param("endDate") LocalDateTime endDate);

        @Query("SELECT (COUNT(CASE WHEN s.logLevel = 'ERROR' THEN 1 END) * 100.0 / COUNT(*)) FROM SystemLog s WHERE s.loggedAt BETWEEN :startDate AND :endDate")
        Double getErrorRate(@Param("startDate") LocalDateTime startDate, @Param("endDate") LocalDateTime endDate);

        Long countByLoggedAtBetween(LocalDateTime startDate, LocalDateTime endDate);
}