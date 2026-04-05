package tch.com.identityservice.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "products")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "product_id")
    private Integer id;

    @ManyToOne
    @JoinColumn(name = "farmer_id", nullable = false)
    private Farmer farmer;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    private Integer stock = 0;

    @Column(length = 50)
    private String category;

    @Column(name = "origin_info", columnDefinition = "TEXT")
    private String originInfo;

    @Column(name = "qr_code")
    private String qrCode;

    @Column(name = "production_process", columnDefinition = "TEXT")
    private String productionProcess;

    @Column(columnDefinition = "TEXT")
    private String certification;

    @Enumerated(EnumType.STRING)
    private ProductStatus status = ProductStatus.pending;

    @Enumerated(EnumType.STRING)
    @Column(name = "sell_status")
    private SellStatus sellStatus = SellStatus.draft;

    @Column(name = "rejection_reason")
    private String rejectionReason;

    @Column(name = "ebay_item_id")
    private String ebayItemId;

    @OneToMany(mappedBy = "product", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<ProductImage> images = new ArrayList<>();

    @OneToMany(mappedBy = "product")
    private List<CartItem> cartItems = new ArrayList<>();

    @OneToMany(mappedBy = "product")
    private List<OrderItem> orderItems = new ArrayList<>();

    @CreationTimestamp
    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public enum ProductStatus {
        pending, approved, rejected
    }

    public enum SellStatus {
        draft, // Chưa đăng bán
        pending, // Chờ duyệt
        approved, // Đã duyệt (đang bán)
        rejected // Bị từ chối
    }
}