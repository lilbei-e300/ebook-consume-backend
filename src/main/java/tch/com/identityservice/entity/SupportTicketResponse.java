package tch.com.identityservice.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "support_ticket_responses")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SupportTicketResponse {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ticket_id", nullable = false)
    private SupportTicket ticket;

    @Column(name = "content", nullable = false, columnDefinition = "TEXT")
    private String content;

    @Column(name = "responder_id", nullable = false)
    private Integer responderId;

    @Column(name = "responder_name", nullable = false)
    private String responderName;

    @Enumerated(EnumType.STRING)
    @Column(name = "responder_role", nullable = false)
    private User.UserRole responderRole;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
}