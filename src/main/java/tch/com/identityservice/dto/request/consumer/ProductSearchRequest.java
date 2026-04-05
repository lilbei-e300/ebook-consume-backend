package tch.com.identityservice.dto.request.consumer;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductSearchRequest {

    // Từ khóa tìm kiếm
    private String keyword;

    // Lọc theo danh mục sản phẩm
    private String category;

    // Lọc theo nguồn gốc (vùng miền)
    private String origin;

    // Lọc theo giá tối thiểu
    private BigDecimal minPrice;

    // Lọc theo giá tối đa
    private BigDecimal maxPrice;

    // Sắp xếp theo (price, rating, date)
    private String sortBy;

    // Hướng sắp xếp (asc, desc)
    private String sortDirection;

    // Trang hiện tại (bắt đầu từ 0)
    @Builder.Default
    private Integer page = 0;

    // Số lượng sản phẩm mỗi trang
    @Builder.Default
    private Integer size = 20;
}