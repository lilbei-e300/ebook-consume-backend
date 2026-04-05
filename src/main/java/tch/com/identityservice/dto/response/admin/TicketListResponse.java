package tch.com.identityservice.dto.response.admin;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import tch.com.identityservice.entity.SupportTicket.TicketStatus;
import tch.com.identityservice.entity.SupportTicket.TicketType;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TicketListResponse {

    private List<TicketItem> tickets;
    private int page;
    private int size;
    private long totalElements;
    private int totalPages;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TicketItem {
        private Integer id;
        private String subject;
        private String userEmail;
        private String userName;
        private TicketType type;
        private TicketStatus status;
        private Integer priorityLevel;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
        private String assignedAdminName;
    }
}