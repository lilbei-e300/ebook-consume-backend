package tch.com.identityservice.dto.response.consumer;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class MessageResponse {
    private Long id;
    private Long senderId;
    private String senderName;
    private String senderAvatar;
    private Long farmerId;
    private String farmerName;
    private String farmerAvatar;
    private String content;
    private List<String> attachmentUrls;
    private Boolean isRead;
    private LocalDateTime createdAt;
}