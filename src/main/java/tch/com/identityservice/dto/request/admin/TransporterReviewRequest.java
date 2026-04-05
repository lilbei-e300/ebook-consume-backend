package tch.com.identityservice.dto.request.admin;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TransporterReviewRequest {

    @NotNull(message = "Mã đơn vị vận chuyển không được để trống")
    private Integer transporterId;

    private Integer orderId;

    @NotNull(message = "Điểm đánh giá không được để trống")
    @DecimalMin(value = "1.0", message = "Điểm đánh giá tối thiểu là 1.0")
    @DecimalMax(value = "5.0", message = "Điểm đánh giá tối đa là 5.0")
    private BigDecimal rating;

    @Size(max = 500, message = "Nhận xét không được quá 500 ký tự")
    private String comment;

    @DecimalMin(value = "1.0", message = "Điểm đánh giá tốc độ giao hàng tối thiểu là 1.0")
    @DecimalMax(value = "5.0", message = "Điểm đánh giá tốc độ giao hàng tối đa là 5.0")
    private BigDecimal deliverySpeedRating;

    @DecimalMin(value = "1.0", message = "Điểm đánh giá độ tin cậy tối thiểu là 1.0")
    @DecimalMax(value = "5.0", message = "Điểm đánh giá độ tin cậy tối đa là 5.0")
    private BigDecimal reliabilityRating;

    @DecimalMin(value = "1.0", message = "Điểm đánh giá giao tiếp tối thiểu là 1.0")
    @DecimalMax(value = "5.0", message = "Điểm đánh giá giao tiếp tối đa là 5.0")
    private BigDecimal communicationRating;

    @DecimalMin(value = "1.0", message = "Điểm đánh giá khả năng giải quyết vấn đề tối thiểu là 1.0")
    @DecimalMax(value = "5.0", message = "Điểm đánh giá khả năng giải quyết vấn đề tối đa là 5.0")
    private BigDecimal problemResolutionRating;
}