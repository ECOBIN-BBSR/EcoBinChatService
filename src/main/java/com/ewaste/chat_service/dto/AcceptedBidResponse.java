package com.ewaste.chat_service.dto;

import java.util.UUID;
public record AcceptedBidResponse(
        UUID id,
        UUID productId,
        int collectorId,
        String status
) {}