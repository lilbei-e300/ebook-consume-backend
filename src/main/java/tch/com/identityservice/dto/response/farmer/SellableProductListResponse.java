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
public class SellableProductListResponse {
    private List<ProductResponse> products;
    private int totalPages;
    private long totalItems;
    private int currentPage;
}