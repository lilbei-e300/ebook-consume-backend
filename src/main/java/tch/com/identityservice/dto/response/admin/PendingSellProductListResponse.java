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
public class PendingSellProductListResponse {
    private List<PendingSellProductResponse> products;
    private int totalPages;
    private long totalElements;
    private int page;
    private int size;
}