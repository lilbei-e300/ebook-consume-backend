package tch.com.identityservice.dto.request.chat;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ChatGPTRequest {
    @NotBlank(message = "Nội dung tin nhắn không được để trống")
    private String message;

    private String conversationId;
}