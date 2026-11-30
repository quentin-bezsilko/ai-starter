package com.qbe.aistarter.service;

import com.qbe.aistarter.dto.ConversationDto;
import com.qbe.aistarter.dto.MessageDto;
import com.qbe.aistarter.entity.ConversationEntity;
import com.qbe.aistarter.entity.MessageEntity;
import com.qbe.aistarter.enums.MessageRole;
import com.qbe.aistarter.mapper.ConversationMapper;
import com.qbe.aistarter.repository.ConversationRepository;
import com.qbe.aistarter.repository.MessageRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Transactional
public class ConversationServiceImpl implements ConversationService {

    private final ConversationRepository conversationRepository;
    private final MessageRepository messageRepository;
    private final ConversationMapper conversationMapper;

    @Override
    public UUID initializeConversation(UUID conversationId) {
        UUID id = conversationId != null ? conversationId : UUID.randomUUID();

        conversationRepository
                .findById(id)
                .orElseGet(() -> conversationRepository.save(new ConversationEntity(id, Instant.now(), Instant.now())));

        return id;
    }

    @Override
    public void saveUserMessage(UUID conversationId, String content) {
        messageRepository.save(
                new MessageEntity(UUID.randomUUID(), conversationId, MessageRole.USER, content, Instant.now()));
    }

    @Override
    public void saveAssistantMessage(UUID conversationId, String content) {
        messageRepository.save(
                new MessageEntity(UUID.randomUUID(), conversationId, MessageRole.ASSISTANT, content, Instant.now()));
    }

    @Override
    public Page<ConversationDto> getAllConversations(Pageable pageable) {
        Page<ConversationEntity> conversations = conversationRepository.findAll(pageable);

        return conversationMapper.toConversationDtoPage(conversations);
    }

    @Override
    public List<UUID> getAllConversationIds() {
        return conversationRepository.findAll().stream()
                .map(ConversationEntity::getId)
                .toList();
    }

    @Override
    public ConversationDto getConversationById(UUID conversationId) {
        ConversationEntity conversation = conversationRepository
                .findById(conversationId)
                .orElseThrow(() -> new EntityNotFoundException("Conversation not found: " + conversationId));

        return conversationMapper.toConversationDto(conversation);
    }

    @Override
    public List<MessageDto> getMessagesByConversationId(UUID conversationId) {
        if (!conversationRepository.existsById(conversationId)) {
            throw new EntityNotFoundException("Conversation not found: " + conversationId);
        }

        return conversationMapper.toMessageDtos(
                messageRepository.findAllByConversationIdOrderByCreatedAtAsc(conversationId));
    }

    @Override
    public void deleteConversation(UUID conversationId) {
        if (!conversationRepository.existsById(conversationId)) {
            throw new EntityNotFoundException("Conversation not found: " + conversationId);
        }

        messageRepository.deleteAllByConversationId(conversationId);
        conversationRepository.deleteById(conversationId);
    }

    @Override
    public void deleteAllConversations() {
        messageRepository.deleteAll();
        conversationRepository.deleteAll();
    }
}
