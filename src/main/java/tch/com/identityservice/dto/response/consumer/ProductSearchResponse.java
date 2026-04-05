package tch.com.identityservice.dto.response.consumer;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductSearchResponse {

    // Danh sách sản phẩm tìm thấy
    private List<ProductDto> products;

    // Tổng số sản phẩm tìm thấy
    private long totalProducts;

    // Tổng số trang
    private int totalPages;

    // Trang hiện tại
    private int currentPage;

    // Kích thước trang
    private int pageSize;

    // Các danh mục phổ biến (gợi ý)
    private List<String> suggestedCategories;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ProductDto {
        // ID sản phẩm
        private Integer id;

        // Tên sản phẩm
        private String name;

        // Mô tả ngắn
        private String shortDescription;

        // Giá sản phẩm
        private BigDecimal price;

        // URL hình ảnh đại diện
        private String imageUrl;

        // Danh mục sản phẩm
        private String category;

        // Thông tin nguồn gốc
        private String originInfo;

        // Tên nông dân/trang trại
        private String farmerName;

        // Đánh giá trung bình (1-5 sao)
        private Double averageRating;

        // Số lượng đánh giá
        private Long reviewCount;

        // Số lượng trong kho
        private Integer stock;

        // Thời gian tạo
        private LocalDateTime createdAt;
    }
}