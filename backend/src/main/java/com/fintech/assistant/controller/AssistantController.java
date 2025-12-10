package com.fintech.assistant.controller;

import com.fintech.assistant.model.Conversation;
import com.fintech.assistant.model.dto.ChatRequest;
import com.fintech.assistant.model.dto.ChatResponse;
import com.fintech.assistant.service.AssistantService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/assistant")
@RequiredArgsConstructor
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "AI Assistant", description = "AI-powered financial assistant APIs")
public class AssistantController {

    private final AssistantService assistantService;

    @PostMapping("/chat")
    @Operation(summary = "Send a message to the AI assistant")
    public ResponseEntity<ChatResponse> chat(@Valid @RequestBody ChatRequest request) {
        return ResponseEntity.ok(assistantService.chat(request));
    }

    @GetMapping("/history/{userId}")
    @Operation(summary = "Get conversation history for a user")
    public ResponseEntity<List<Conversation>> getHistory(@PathVariable Long userId) {
        return ResponseEntity.ok(assistantService.getConversationHistory(userId));
    }

    @GetMapping("/conversations/{userId}")
    @Operation(summary = "Get all conversations for a user")
    public ResponseEntity<List<Conversation>> getAllConversations(@PathVariable Long userId) {
        return ResponseEntity.ok(assistantService.getAllConversationsByUser(userId));
    }
}
