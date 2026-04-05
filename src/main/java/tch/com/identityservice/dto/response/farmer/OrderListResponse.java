package tch.com.identityservice.dto.response.farmer;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderListResponse {
    private int totalPages;
    private long totalElements;
    private int currentPage;
    private int pageSize;
    private List<OrderSummaryResponse> orders;
}