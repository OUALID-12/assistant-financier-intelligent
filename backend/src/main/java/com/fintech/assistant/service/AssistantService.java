package com.fintech.assistant.service;

import com.fintech.assistant.model.Conversation;
import com.fintech.assistant.model.User;
import com.fintech.assistant.model.dto.ChatRequest;
import com.fintech.assistant.model.dto.ChatResponse;
import com.fintech.assistant.repository.ConversationRepository;
import com.fintech.assistant.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class AssistantService {

    private final ConversationRepository conversationRepository;
    private final UserRepository userRepository;
    private final AIService aiService;

    @Transactional
    public ChatResponse chat(ChatRequest request) {
        // Get current user
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        log.info("Processing chat request from user: {}", username);

        // Generate AI response
        String aiResponse = aiService.generateResponse(request.getMessage(), request.getLanguage());
        String intent = aiService.detectIntent(request.getMessage());
        Double confidence = aiService.calculateConfidence(request.getMessage());

        // Save conversation
        Conversation conversation = Conversation.builder()
                .user(user)
                .userMessage(request.getMessage())
                .assistantResponse(aiResponse)
                .messageType(request.getIsVoice() ? Conversation.MessageType.VOICE : Conversation.MessageType.TEXT)
                .language(User.Language.valueOf(request.getLanguage()))
                .build();

        conversation = conversationRepository.save(conversation);

        return ChatResponse.builder()
                .response(aiResponse)
                .intentDetected(intent)
                .confidence(confidence)
                .timestamp(LocalDateTime.now())
                .conversationId(conversation.getId())
                .build();
    }

    public List<Conversation> getConversationHistory(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return conversationRepository.findTop10ByUserOrderByCreatedAtDesc(user);
    }

    public List<Conversation> getAllConversationsByUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return conversationRepository.findByUserOrderByCreatedAtDesc(user);
    }
}
