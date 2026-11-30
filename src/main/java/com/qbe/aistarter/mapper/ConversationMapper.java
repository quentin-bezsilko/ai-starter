package com.qbe.aistarter.mapper;

import com.qbe.aistarter.dto.ConversationDto;
import com.qbe.aistarter.dto.MessageDto;
import com.qbe.aistarter.entity.ConversationEntity;
import com.qbe.aistarter.entity.MessageEntity;
import java.util.List;
import org.mapstruct.Mapper;
import org.springframework.data.domain.Page;

@Mapper(componentModel = "spring")
public interface ConversationMapper {

    ConversationDto toConversationDto(ConversationEntity entity);

    List<ConversationDto> toConversationDtos(List<ConversationEntity> entities);

    MessageDto toMessageDto(MessageEntity entity);

    List<MessageDto> toMessageDtos(List<MessageEntity> entities);

    default Page<ConversationDto> toConversationDtoPage(Page<ConversationEntity> entities) {
        return entities.map(this::toConversationDto);
    }
}
