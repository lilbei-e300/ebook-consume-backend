package tch.com.identityservice.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "transportation_updates")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TransportationUpdate {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "update_id")
    private Integer id;

    @ManyToOne
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    @ManyToOne
    @JoinColumn(name = "transporter_id", nullable = false)
    private Transporter transporter;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TransportStatus status;

    @CreationTimestamp
    @Column(name = "update_time")
    private LocalDateTime updateTime;

    @Column(name = "issue_description")
    private String issueDescription;

    @Column(name = "issue_images")
    private String issueImages;

    public enum TransportStatus {
        shipping, delivered, issue_reported
    }
}