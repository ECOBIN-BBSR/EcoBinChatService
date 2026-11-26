package com.ewaste.chat_service.dto;


import java.time.LocalDateTime;

public record MessageResponse(
        Long id,
        Long chatId,
        Long senderId,
        String content,
        LocalDateTime sentAt
) {}
