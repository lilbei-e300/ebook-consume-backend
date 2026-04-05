package tch.com.identityservice.dto.response.chat;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class ChatGPTResponse {
    private String message;
    private String conversationId;
    private LocalDateTime timestamp;
}