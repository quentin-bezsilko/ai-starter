package com.qbe.aistarter.service;

import com.qbe.aistarter.dto.ConversationDto;
import com.qbe.aistarter.dto.MessageDto;
import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ConversationService {

    UUID initializeConversation(UUID conversationId);

    void saveUserMessage(UUID conversationId, String content);

    void saveAssistantMessage(UUID conversationId, String content);

    Page<ConversationDto> getAllConversations(Pageable pageable);

    List<UUID> getAllConversationIds();

    ConversationDto getConversationById(UUID conversationId);

    List<MessageDto> getMessagesByConversationId(UUID conversationId);

    void deleteConversation(UUID conversationId);

    void deleteAllConversations();
}
