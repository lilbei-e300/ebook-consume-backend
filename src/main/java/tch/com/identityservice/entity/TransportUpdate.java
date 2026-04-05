package tch.com.identityservice.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "transport_update_records")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TransportUpdate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    @Column(name = "transporter_name")
    private String transporterName;

    @Column(name = "transporter_phone")
    private String transporterPhone;

    @Column(name = "status", nullable = false)
    private String status;

    @Column(name = "update_time", nullable = false)
    private LocalDateTime updateTime;

    @Column(name = "issue_description")
    private String issueDescription;

    @Column(name = "issue_images")
    private String issueImages;
}