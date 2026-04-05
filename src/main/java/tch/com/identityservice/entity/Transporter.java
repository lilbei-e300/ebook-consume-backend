package tch.com.identityservice.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "transporters")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Transporter {
    @Id
    @Column(name = "transporter_id")
    private Integer id;

    @OneToOne
    @MapsId
    @JoinColumn(name = "transporter_id")
    private User user;

    @Column(name = "company_name", length = 100)
    private String companyName;

    @Column(name = "contact_info")
    private String contactInfo;

    @Column(name = "service_area", length = 255)
    private String serviceArea;

    @Column(name = "vehicle_type", length = 100)
    private String vehicleType;

    @Column(name = "vehicle_capacity")
    private Integer vehicleCapacity;

    @Column(name = "rating", precision = 3, scale = 2)
    private BigDecimal rating;

    @Column(name = "total_orders_completed")
    private Integer totalOrdersCompleted;

    @Column(name = "total_orders_cancelled")
    private Integer totalOrdersCancelled;

    @Enumerated(EnumType.STRING)
    private TransporterStatus status = TransporterStatus.active;

    @OneToMany(mappedBy = "transporter")
    private List<Order> orders = new ArrayList<>();

    @OneToMany(mappedBy = "transporter")
    private List<TransportationUpdate> transportUpdates = new ArrayList<>();

    @OneToMany(mappedBy = "transporter", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<TransporterReview> reviews = new ArrayList<>();

    public enum TransporterStatus {
        active, inactive, suspended, verified, unverified
    }
}