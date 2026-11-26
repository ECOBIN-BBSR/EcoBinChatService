package com.ewaste.chat_service.repository;


import com.ewaste.chat_service.entity.ChatRoom;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ChatRoomRepository
        extends JpaRepository<ChatRoom, Long> {

    // Get all chats belonging to a user
    List<ChatRoom> findByBuyerIdOrSellerId(
            Long buyerId, Long sellerId
    );

    // Find chat using bid ID
    Optional<ChatRoom> findByBidId(UUID bidId);

    // Check whether user belongs to chat
    boolean existsByIdAndBuyerIdOrIdAndSellerId(
            Long chatId1, Long buyerId,
            Long chatId2, Long sellerId
    );
}
