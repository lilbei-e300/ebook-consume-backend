package tch.com.identityservice.dto.response.farmer;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import tch.com.identityservice.entity.Product.SellStatus;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductStatusResponse {
    private Integer productId;
    private String productName;
    private SellStatus sellStatus;
    private String rejectionReason; // Lý do từ chối (nếu có)
    private LocalDateTime lastUpdated;
}