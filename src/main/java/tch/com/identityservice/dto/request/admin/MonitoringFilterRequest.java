package tch.com.identityservice.dto.request.admin;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MonitoringFilterRequest {
    // Khoảng thời gian từ ngày
    private LocalDate startDate;

    // Khoảng thời gian đến ngày
    private LocalDate endDate;

    // Vùng miền (nếu cần lọc theo vùng)
    private String region;

    // Danh mục sản phẩm (nếu cần lọc theo danh mục)
    private String category;

    // ID của sản phẩm cụ thể (nếu cần lọc theo sản phẩm)
    private Integer productId;

    // Loại thống kê (day, week, month, year)
    private String period = "day";
}