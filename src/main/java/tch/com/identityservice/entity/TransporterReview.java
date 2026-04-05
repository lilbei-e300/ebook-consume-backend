package tch.com.identityservice.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "transporter_reviews")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TransporterReview {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "review_id")
    private Long id;

    @ManyToOne
    @JoinColumn(name = "transporter_id", nullable = false)
    private Transporter transporter;

    @ManyToOne
    @JoinColumn(name = "admin_id", nullable = false)
    private User admin;

    @ManyToOne
    @JoinColumn(name = "order_id")
    private Order order;

    @Column(name = "rating", nullable = false, precision = 3, scale = 1)
    private BigDecimal rating;

    @Column(name = "comment", length = 500)
    private String comment;

    @CreationTimestamp
    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "delivery_speed_rating", precision = 3, scale = 1)
    private BigDecimal deliverySpeedRating;

    @Column(name = "reliability_rating", precision = 3, scale = 1)
    private BigDecimal reliabilityRating;

    @Column(name = "communication_rating", precision = 3, scale = 1)
    private BigDecimal communicationRating;

    @Column(name = "problem_resolution_rating", precision = 3, scale = 1)
    private BigDecimal problemResolutionRating;

    @Enumerated(EnumType.STRING)
    @Column(name = "review_status")
    private ReviewStatus status = ReviewStatus.active;

    public enum ReviewStatus {
        active, archived
    }
}