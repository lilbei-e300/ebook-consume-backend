package tch.com.identityservice.dto.response.admin;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import tch.com.identityservice.entity.SupportTicket;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TicketDetailResponse {

    private Integer id;
    private String subject;
    private String content;
    private SupportTicket.TicketType type;
    private SupportTicket.TicketStatus status;
    private Integer priorityLevel;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime resolvedAt;
    private LocalDateTime closedAt;

    private UserInfo user;
    private AdminInfo assignedAdmin;
    private List<ResponseItem> responses;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UserInfo {
        private Integer id;
        private String username;
        private String email;
        private String fullName;
        private String phone;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AdminInfo {
        private Integer id;
        private String username;
        private String email;
        private String fullName;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ResponseItem {
        private Integer id;
        private String content;
        private boolean isAdminResponse;
        private String responderName;
        private LocalDateTime createdAt;
    }
}