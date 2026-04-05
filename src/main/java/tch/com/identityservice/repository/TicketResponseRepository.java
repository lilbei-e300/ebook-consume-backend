package tch.com.identityservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import tch.com.identityservice.entity.SupportTicket;
import tch.com.identityservice.entity.TicketResponse;

import java.util.List;

@Repository
public interface TicketResponseRepository extends JpaRepository<TicketResponse, Integer> {

    List<TicketResponse> findByTicketOrderByCreatedAtAsc(SupportTicket ticket);
}