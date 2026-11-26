package com.ewaste.chat_service.dto;

import java.util.UUID;

public record AcceptedBidResponse(
        UUID bidId,
        Long buyerId,
        Long sellerId,
        UUID productId,
        String status
) {
}