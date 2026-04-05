package tch.com.identityservice.dto.request.transporter;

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
public class UpdateTransportStatusRequest {
    @NotNull(message = "Order ID không được để trống")
    private Integer orderId;

    @NotBlank(message = "Trạng thái không được để trống")
    private String status;

    private String issueDescription;
    private String issueImages;
}