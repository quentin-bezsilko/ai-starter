package com.qbe.aistarter.controller;

import com.qbe.aistarter.dto.ConversationDto;
import com.qbe.aistarter.dto.MessageDto;
import com.qbe.aistarter.service.ConversationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@Validated
@RestController
@RequiredArgsConstructor
@RequestMapping(value = "/api/v1/conversations", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "Conversations", description = "Endpoints de consultation et de gestion des conversations")
public class ConversationController {

    private final ConversationService conversationService;

    @GetMapping
    @Operation(
            summary = "Retrieve conversations",
            description = "Returns a paginated list of conversations with configurable sorting.")
    @ApiResponses({
        @ApiResponse(
                responseCode = "200",
                description = "Conversations retrieved successfully",
                content =
                        @Content(
                                mediaType = MediaType.APPLICATION_JSON_VALUE,
                                schema = @Schema(implementation = ConversationDto.class))),
        @ApiResponse(
                responseCode = "500",
                description = "Internal error while retrieving conversations",
                content = @Content)
    })
    public ResponseEntity<Page<ConversationDto>> getAllConversations(
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        log.debug(
                "Retrieving conversations (page={}, size={}, sort={})",
                pageable.getPageNumber(),
                pageable.getPageSize(),
                pageable.getSort());
        Page<ConversationDto> conversations = conversationService.getAllConversations(pageable);
        log.debug(
                "Successfully retrieved {} conversations (totalElements={}, totalPages={})",
                conversations.getNumberOfElements(),
                conversations.getTotalElements(),
                conversations.getTotalPages());
        return ResponseEntity.ok(conversations);
    }

    @GetMapping("/ids")
    @Operation(summary = "Retrieve conversation IDs", description = "Returns the list of all conversation IDs.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Conversation IDs retrieved successfully"),
        @ApiResponse(responseCode = "500", description = "Internal server error", content = @Content)
    })
    public ResponseEntity<List<UUID>> getAllConversationIds() {
        log.debug("Retrieving all conversation IDs");
        List<UUID> ids = conversationService.getAllConversationIds();
        log.debug("Successfully retrieved {} conversation IDs", ids.size());
        return ResponseEntity.ok(ids);
    }

    @GetMapping("/{conversationId}")
    @Operation(summary = "Retrieve a conversation", description = "Returns a conversation by its ID.")
    @ApiResponses({
        @ApiResponse(
                responseCode = "200",
                description = "Conversation retrieved successfully",
                content = @Content(schema = @Schema(implementation = ConversationDto.class))),
        @ApiResponse(responseCode = "404", description = "Conversation not found", content = @Content)
    })
    public ResponseEntity<ConversationDto> getConversationById(@PathVariable UUID conversationId) {
        log.debug("Retrieving conversation with ID={}", conversationId);
        ConversationDto conversation = conversationService.getConversationById(conversationId);
        return ResponseEntity.ok(conversation);
    }

    @GetMapping("/{conversationId}/messages")
    @Operation(
            summary = "Retrieve conversation messages",
            description = "Returns all messages associated with a specific conversation, ordered by creation date.")
    @ApiResponses({
        @ApiResponse(
                responseCode = "200",
                description = "Conversation messages retrieved successfully",
                content =
                        @Content(
                                mediaType = MediaType.APPLICATION_JSON_VALUE,
                                schema = @Schema(implementation = MessageDto.class))),
        @ApiResponse(responseCode = "404", description = "Conversation not found", content = @Content),
        @ApiResponse(responseCode = "500", description = "Internal server error", content = @Content)
    })
    public ResponseEntity<List<MessageDto>> getMessagesByConversationId(@PathVariable UUID conversationId) {
        log.debug("Retrieving messages for conversation ID={}", conversationId);
        List<MessageDto> messages = conversationService.getMessagesByConversationId(conversationId);
        log.debug("Successfully retrieved {} messages for conversation ID={}", messages.size(), conversationId);
        return ResponseEntity.ok(messages);
    }

    @DeleteMapping("/{conversationId}")
    @Operation(
            summary = "Delete a conversation",
            description = "Deletes a conversation and all its associated messages.")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Conversation deleted successfully"),
        @ApiResponse(responseCode = "404", description = "Conversation not found", content = @Content),
        @ApiResponse(responseCode = "500", description = "Internal server error", content = @Content)
    })
    public ResponseEntity<Void> deleteConversation(@PathVariable UUID conversationId) {
        log.debug("Deleting conversation with ID={}", conversationId);
        conversationService.deleteConversation(conversationId);
        log.debug("Successfully deleted conversation with ID={}", conversationId);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping
    @Operation(
            summary = "Delete all conversations",
            description = "Deletes all conversations and their associated messages.")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "All conversations deleted successfully"),
        @ApiResponse(responseCode = "500", description = "Internal server error", content = @Content)
    })
    public ResponseEntity<Void> deleteAllConversations() {
        log.warn("Deleting all conversations");
        conversationService.deleteAllConversations();
        log.info("Successfully deleted all conversations");
        return ResponseEntity.noContent().build();
    }
}
