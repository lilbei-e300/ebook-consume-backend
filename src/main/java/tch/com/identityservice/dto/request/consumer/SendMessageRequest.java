package tch.com.identityservice.dto.request.consumer;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

@Data
public class SendMessageRequest {
    @NotBlank(message = "Nội dung tin nhắn không được để trống")
    @Size(max = 1000, message = "Nội dung tin nhắn không được vượt quá 1000 ký tự")
    private String content;

    @Size(max = 3, message = "Chỉ được phép đính kèm tối đa 3 file")
    private List<String> attachmentUrls;
}