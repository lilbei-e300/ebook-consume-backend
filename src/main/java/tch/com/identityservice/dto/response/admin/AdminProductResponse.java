package tch.com.identityservice.dto.response.admin;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import tch.com.identityservice.entity.Product;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminProductResponse {
    private Integer id;
    private String name;
    private String description;
    private BigDecimal price;
    private Integer stock;
    private String category;
    private String originInfo;
    private String qrCode;
    private Product.ProductStatus status;
    private List<String> imageUrls;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Thông tin người bán (nông dân)
    private Integer farmerId;
    private String farmerName;
    private String farmerEmail;
    private String farmerPhone;

    // Thông tin kiểm duyệt
    private String reviewReason;
    private LocalDateTime reviewDate;
    private String reviewedBy; // Admin đã xử lý sản phẩm này
}