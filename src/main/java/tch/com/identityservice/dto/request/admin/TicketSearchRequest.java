package tch.com.identityservice.dto.request.admin;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import tch.com.identityservice.entity.SupportTicket.TicketStatus;
import tch.com.identityservice.entity.SupportTicket.TicketType;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class TicketSearchRequest {
    private String keyword;
    private TicketType type;
    private TicketStatus status;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private String sortBy = "createdAt";
    private String sortDirection = "desc";
    private int page = 0;
    private int size = 10;
}