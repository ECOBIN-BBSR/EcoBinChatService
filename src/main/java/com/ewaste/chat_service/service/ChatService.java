package com.ewaste.chat_service.service;


import com.ewaste.chat_service.dto.MessageResponse;
import com.ewaste.chat_service.entity.ChatRoom;
import com.ewaste.chat_service.entity.Message;
import com.ewaste.chat_service.repository.ChatRoomRepository;
import com.ewaste.chat_service.repository.MessageRepository;

import lombok.RequiredArgsConstructor;
import com.ewaste.chat_service.service.BidServiceClient;
import com.ewaste.chat_service.dto.AcceptedBidResponse;

import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ChatService {

    private final BidServiceClient bidServiceClient;

    private final ChatRoomRepository chatRoomRepository;
    private final MessageRepository messageRepository;

    private final SimpMessagingTemplate messagingTemplate;


    @Transactional
    public MessageResponse sendMessage(
            Long chatId,
            Long senderId,
            String content) {

        ChatRoom room = chatRoomRepository
                .findById(chatId)
                .orElseThrow(() ->
                        new RuntimeException("Chat not found"));

        // Check whether sender is a participant

        boolean isParticipant =
                room.getBuyerId().equals(senderId)
                        ||
                        room.getSellerId().equals(senderId);

        if (!isParticipant) {
            throw new RuntimeException(
                    "You are not authorized for this chat");
        }

        if (!"ACTIVE".equals(room.getStatus())) {
            throw new RuntimeException("Chat is closed");
        }

        if (content == null || content.isBlank()
                || content.length() > 5000) {
            throw new RuntimeException("Invalid message");
        }

        // Create message

        Message message = new Message();

        message.setChatRoom(room);
        message.setSenderId(senderId);
        message.setContent(content.trim());

        Message savedMessage =
                messageRepository.save(message);

        // Prepare response

        MessageResponse response = new MessageResponse(
                savedMessage.getId(),
                room.getId(),
                senderId,
                savedMessage.getContent(),
                savedMessage.getSentAt()
        );

        // Broadcast to particular chat room

        messagingTemplate.convertAndSend(
                "/topic/chats/" + chatId,
                response
        );

        return response;
    }

    public ChatRoom createOrGetChatRoom(
            UUID bidId,
            Long userId) {

        // 1. Fetch bid details from BID_SERVICE
        AcceptedBidResponse bid =
                bidServiceClient.getBidById(bidId);

        // 2. Verify that the bid is accepted
        if (!"ACCEPTED".equalsIgnoreCase(bid.status())) {
            throw new RuntimeException(
                    "Chat can only be created for accepted bids"
            );
        }

        // 3. Verify that the requesting user is buyer or seller
        boolean isParticipant =
                java.util.Objects.equals(
                        bid.buyerId(), userId)
                        ||
                        java.util.Objects.equals(
                                bid.sellerId(), userId);

        if (!isParticipant) {
            throw new org.springframework.web.server.ResponseStatusException(
                    org.springframework.http.HttpStatus.FORBIDDEN,
                    "You are not authorized to access this chat"
            );
        }

        // 4. Check whether chat already exists
        return chatRoomRepository.findByBidId(bidId)
                .orElseGet(() -> {

                    // 5. Create new chat room
                    ChatRoom room = new ChatRoom();

                    room.setBidId(bid.bidId());
                    room.setBuyerId(bid.buyerId());
                    room.setSellerId(bid.sellerId());
                    room.setProductId(bid.productId());
                    room.setStatus("ACTIVE");

                    // 6. Save and return
                    return chatRoomRepository.save(room);
                });
    }
}
