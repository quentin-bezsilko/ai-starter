package com.qbe.aistarter.dto;

import java.time.Instant;
import java.util.UUID;

public record ConversationDto(UUID id, Instant createdAt, Instant updatedAt) {}
