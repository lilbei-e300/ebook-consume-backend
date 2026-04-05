package tch.com.identityservice.dto.request.admin;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import tch.com.identityservice.entity.SupportTicket.TicketStatus;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TicketResponseRequest {

    @NotNull(message = "ID ticket không được để trống")
    private Integer ticketId;

    @NotBlank(message = "Nội dung phản hồi không được để trống")
    private String content;

    private TicketStatus newStatus; // Trạng thái mới của ticket sau khi phản hồi
}