package com.ewaste.chat_service.dto;

import java.util.UUID;

public record ProductOwnerResponse(
        UUID id,
        Integer ownerId,
        String productName
) {}