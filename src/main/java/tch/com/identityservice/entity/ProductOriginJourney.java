package tch.com.identityservice.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

/**
 * Entity lưu trữ thông tin về hành trình của sản phẩm
 */
@Entity
@Table(name = "product_origin_journey")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductOriginJourney {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "journey_id")
    private Integer id;

    @ManyToOne
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @Column(name = "stage", nullable = false)
    private String stage; // Trồng trọt, Thu hoạch, Đóng gói, Vận chuyển, Đến tay người dùng

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "timestamp", nullable = false)
    private LocalDateTime timestamp;

    @Column(name = "location")
    private String location;

    @Column(name = "images", columnDefinition = "TEXT")
    private String images; // URL hình ảnh, phân cách bởi dấu phẩy

    @CreationTimestamp
    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}