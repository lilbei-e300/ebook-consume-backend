package tch.com.identityservice.service.implementations;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import tch.com.identityservice.dto.request.chat.ChatGPTRequest;
import tch.com.identityservice.dto.response.chat.ChatGPTResponse;
import tch.com.identityservice.service.interfaces.ChatGPTService;

import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class ChatGPTServiceImpl implements ChatGPTService {

    private final RestTemplate restTemplate;

    @Value("${openai.api.key}")
    private String apiKey;

    @Value("${openai.api.url}")
    private String apiUrl;

    @Override
    public ChatGPTResponse sendMessage(ChatGPTRequest request) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(apiKey);

        Map<String, Object> body = new HashMap<>();
        body.put("model", "gpt-4.1-mini-2025-04-14");
        body.put("input", request.getMessage());
        body.put("instructions",
                "Bạn là một chuyên gia tư vấn về nông sản. Chỉ trả lời các câu hỏi liên quan đến nông sản, nông nghiệp, cây trồng, vật nuôi và các vấn đề liên quan. Nếu câu hỏi không liên quan đến nông sản, hãy từ chối trả lời và đề nghị người dùng đặt câu hỏi về nông sản.");

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);

        Map<String, Object> response = restTemplate.postForObject(apiUrl, entity, Map.class);

        String conversationId = request.getConversationId() != null ? request.getConversationId()
                : UUID.randomUUID().toString();

        return ChatGPTResponse.builder()
                .message(extractMessageFromResponse(response))
                .conversationId(conversationId)
                .timestamp(LocalDateTime.now())
                .build();
    }

    private String extractMessageFromResponse(Map<String, Object> response) {
        if (response == null || !response.containsKey("output")) {
            return "Xin lỗi, tôi không thể xử lý yêu cầu của bạn lúc này.";
        }

        try {
            List<Map<String, Object>> output = (List<Map<String, Object>>) response.get("output");
            if (output.isEmpty()) {
                return "Xin lỗi, tôi không thể xử lý yêu cầu của bạn lúc này.";
            }

            // Tìm message đầu tiên có type là "message"
            for (Map<String, Object> item : output) {
                if ("message".equals(item.get("type"))) {
                    List<Map<String, Object>> content = (List<Map<String, Object>>) item.get("content");
                    if (content != null && !content.isEmpty()) {
                        Map<String, Object> textContent = content.get(0);
                        return (String) textContent.get("text");
                    }
                }
            }

            return "Xin lỗi, tôi không thể xử lý yêu cầu của bạn lúc này.";
        } catch (Exception e) {
            return "Xin lỗi, đã xảy ra lỗi khi xử lý phản hồi.";
        }
    }
}