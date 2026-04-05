package tch.com.identityservice.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import tch.com.identityservice.entity.SupportTicket;
import tch.com.identityservice.entity.User;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface SupportTicketRepository extends JpaRepository<SupportTicket, Integer> {

    Page<SupportTicket> findByStatus(SupportTicket.TicketStatus status, Pageable pageable);

    Page<SupportTicket> findByType(SupportTicket.TicketType type, Pageable pageable);

    Page<SupportTicket> findByUser(User user, Pageable pageable);

    Page<SupportTicket> findByAssignedAdmin(User admin, Pageable pageable);

    @Query("SELECT t FROM SupportTicket t WHERE " +
            "(:keyword IS NULL OR LOWER(t.subject) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(t.content) LIKE LOWER(CONCAT('%', :keyword, '%'))) AND " +
            "(:type IS NULL OR t.type = :type) AND " +
            "(:status IS NULL OR t.status = :status) AND " +
            "(:startDate IS NULL OR t.createdAt >= :startDate) AND " +
            "(:endDate IS NULL OR t.createdAt <= :endDate)")
    Page<SupportTicket> searchTickets(
            @Param("keyword") String keyword,
            @Param("type") SupportTicket.TicketType type,
            @Param("status") SupportTicket.TicketStatus status,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate,
            Pageable pageable);

    List<SupportTicket> findTop10ByUserOrderByCreatedAtDesc(User user);
}