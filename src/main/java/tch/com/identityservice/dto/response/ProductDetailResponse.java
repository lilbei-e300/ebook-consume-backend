package tch.com.identityservice.dto.response;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class ProductDetailResponse {
    private Integer id;
    private String name;
    private String description;
    private BigDecimal price;
    private String originInfo;
    private String productionProcess;
    private String certification;
    private List<String> images;
    private String farmerName;
    private String farmName;
    private String farmAddress;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}