package tch.com.identityservice.dto.request.admin;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductSearchRequest {
    private String keyword; // Tên sản phẩm
    private String farmerName; // Tên nông dân
    private String category; // Danh mục sản phẩm
    private String status; // Trạng thái: pending, approved, rejected
    private Integer page;
    private Integer size;
}