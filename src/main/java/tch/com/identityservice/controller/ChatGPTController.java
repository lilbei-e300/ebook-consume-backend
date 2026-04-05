package tch.com.identityservice.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import tch.com.identityservice.dto.request.ApiResponse;
import tch.com.identityservice.dto.request.chat.ChatGPTRequest;
import tch.com.identityservice.dto.response.chat.ChatGPTResponse;
import tch.com.identityservice.service.interfaces.ChatGPTService;

@RestController
@RequestMapping("/chat")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class ChatGPTController {

    private final ChatGPTService chatGPTService;

    @PostMapping("/send")
    @PreAuthorize("permitAll()")
    public ResponseEntity<ApiResponse<ChatGPTResponse>> sendMessage(
            @Valid @RequestBody ChatGPTRequest request) {

        ChatGPTResponse response = chatGPTService.sendMessage(request);

        ApiResponse<ChatGPTResponse> apiResponse = new ApiResponse<>();
        apiResponse.setCode(200);
        apiResponse.setMessage("Gửi tin nhắn thành công");
        apiResponse.setData(response);

        return ResponseEntity.ok(apiResponse);
    }
}