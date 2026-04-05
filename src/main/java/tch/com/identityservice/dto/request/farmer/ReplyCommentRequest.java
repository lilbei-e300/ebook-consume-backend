package tch.com.identityservice.dto.request.farmer;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReplyCommentRequest {

    @NotNull(message = "ID đánh giá không được để trống")
    private Integer reviewId;

    @NotBlank(message = "Nội dung phản hồi không được để trống")
    @Size(max = 500, message = "Nội dung phản hồi không được vượt quá 500 ký tự")
    private String content;

    private Boolean isHighlighted = false;
}