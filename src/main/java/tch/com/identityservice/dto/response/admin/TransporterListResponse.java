package tch.com.identityservice.dto.response.admin;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TransporterListResponse {

    private List<TransporterSummary> transporters;
    private long totalElements;
    private int totalPages;
    private int currentPage;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TransporterSummary {
        private Integer id;
        private String companyName;
        private String contactInfo;
        private String serviceArea;
        private String vehicleType;
        private Integer vehicleCapacity;
        private BigDecimal rating;
        private Integer totalOrdersCompleted;
        private Integer totalOrdersAssigned;
        private Integer totalOrdersCancelled;
        private String status;
        private String email;
        private String phone;
    }
}