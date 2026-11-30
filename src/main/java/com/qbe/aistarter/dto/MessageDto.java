package com.qbe.aistarter.dto;

import com.qbe.aistarter.enums.MessageRole;
import java.time.Instant;
import java.util.UUID;

public record MessageDto(UUID id, UUID conversationId, MessageRole role, String content, Instant createdAt) {}
