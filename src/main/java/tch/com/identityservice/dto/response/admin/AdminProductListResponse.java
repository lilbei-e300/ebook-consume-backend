package tch.com.identityservice.dto.response.admin;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminProductListResponse {
    private List<AdminProductResponse> products;
    private int page;
    private int size;
    private long totalElements;
    private int totalPages;
}