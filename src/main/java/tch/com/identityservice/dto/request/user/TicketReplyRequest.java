package tch.com.identityservice.dto.request.user;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TicketReplyRequest {

    @NotNull(message = "ID ticket không được để trống")
    private Integer ticketId;

    @NotBlank(message = "Nội dung phản hồi không được để trống")
    private String content;
}