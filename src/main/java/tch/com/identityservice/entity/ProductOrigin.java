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
 * Entity lưu trữ thông tin chi tiết về nguồn gốc sản phẩm
 */
@Entity
@Table(name = "product_origins")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductOrigin {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "origin_id")
    private Integer id;

    @OneToOne
    @JoinColumn(name = "product_id", nullable = false, unique = true)
    private Product product;

    @Column(name = "farming_area")
    private String farmingArea;

    @Column(name = "certification")
    private String certification; // VietGAP, hữu cơ, v.v.

    @Column(name = "planting_date")
    private LocalDateTime plantingDate;

    @Column(name = "harvest_date")
    private LocalDateTime harvestDate;

    @Column(name = "farming_method", columnDefinition = "TEXT")
    private String farmingMethod;

    @Column(name = "fertilizer_info", columnDefinition = "TEXT")
    private String fertilizerInfo;

    @Column(name = "pesticide_info", columnDefinition = "TEXT")
    private String pesticideInfo;

    @Column(name = "soil_type")
    private String soilType;

    @Column(name = "water_source")
    private String waterSource;

    @Column(name = "storage_method", columnDefinition = "TEXT")
    private String storageMethod;

    @Column(name = "packaging_info", columnDefinition = "TEXT")
    private String packagingInfo;

    @CreationTimestamp
    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}