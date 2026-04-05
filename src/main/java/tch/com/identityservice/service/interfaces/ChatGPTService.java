package tch.com.identityservice.service.interfaces;

import tch.com.identityservice.dto.request.chat.ChatGPTRequest;
import tch.com.identityservice.dto.response.chat.ChatGPTResponse;

public interface ChatGPTService {
    ChatGPTResponse sendMessage(ChatGPTRequest request);
}