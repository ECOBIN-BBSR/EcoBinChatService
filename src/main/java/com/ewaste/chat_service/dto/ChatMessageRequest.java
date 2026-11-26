package com.ewaste.chat_service.dto;

public record ChatMessageRequest(
        Long chatId,
        Long senderId,
        String content
) {}
