package tch.com.identityservice.dto.response.farmer;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CustomerListResponse {
    private List<CustomerSummary> customers;
    private long totalCustomers;
    private int currentPage;
    private int totalPages;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CustomerSummary {
        private Integer id;
        private String fullName;
        private String email;
        private String phone;
        private String avatar;
        private long totalOrders;
        private double totalSpent;
        private LocalDateTime lastOrderDate;
        private long unreadMessages;
        private LocalDateTime lastInteraction;
        private boolean hasActiveCommunication;
    }
}