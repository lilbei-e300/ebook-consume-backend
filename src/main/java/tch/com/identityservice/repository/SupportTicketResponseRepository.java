package tch.com.identityservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import tch.com.identityservice.entity.SupportTicket;
import tch.com.identityservice.entity.SupportTicketResponse;
import tch.com.identityservice.entity.User;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface SupportTicketResponseRepository extends JpaRepository<SupportTicketResponse, Integer> {
    List<SupportTicketResponse> findByTicketOrderByCreatedAtAsc(SupportTicket ticket);

    boolean existsByTicketAndResponderRoleAndCreatedAtAfter(
            SupportTicket ticket,
            User.UserRole responderRole,
            LocalDateTime date);
}