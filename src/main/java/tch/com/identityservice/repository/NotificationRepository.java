package tch.com.identityservice.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import tch.com.identityservice.entity.Notification;
import tch.com.identityservice.entity.User;

import java.util.List;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Integer> {

    Page<Notification> findByUser(User user, Pageable pageable);

    @Query("SELECT n FROM Notification n WHERE n.user = :user OR " +
            "(n.user IS NULL AND (n.targetGroup = 'all' OR n.targetGroup = :userRole)) " +
            "ORDER BY n.createdAt DESC")
    Page<Notification> findNotificationsForUser(
            @Param("user") User user,
            @Param("userRole") String userRole,
            Pageable pageable);

    List<Notification> findTop10ByUserAndIsReadFalseOrderByCreatedAtDesc(User user);

    @Query("SELECT COUNT(n) FROM Notification n WHERE (n.user = :user OR " +
            "(n.user IS NULL AND (n.targetGroup = 'all' OR n.targetGroup = :userRole))) " +
            "AND n.isRead = false")
    long countUnreadNotifications(@Param("user") User user, @Param("userRole") String userRole);

    Long countByUserAndIsReadFalse(User user);
}