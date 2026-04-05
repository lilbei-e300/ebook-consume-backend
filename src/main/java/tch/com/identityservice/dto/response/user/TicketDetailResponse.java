package tch.com.identityservice.dto.response.user;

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
public class TicketDetailResponse {

    private Integer id;
    private String subject;
    private String content;
    private TicketType type;
    private TicketStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private List<ResponseItem> responses;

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