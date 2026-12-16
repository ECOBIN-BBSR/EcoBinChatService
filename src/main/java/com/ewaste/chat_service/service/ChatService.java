package com.ewaste.chat_service.service;

import com.ewaste.chat_service.dto.AcceptedBidResponse;
import com.ewaste.chat_service.dto.MessageResponse;
import com.ewaste.chat_service.entity.ChatRoom;
import com.ewaste.chat_service.entity.Message;
import com.ewaste.chat_service.repository.ChatRoomRepository;
import com.ewaste.chat_service.repository.MessageRepository;
import com.ewaste.chat_service.dto.ProductOwnerResponse;
import com.ewaste.chat_service.service.ProductServiceClient;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import com.ewaste.chat_service.service.BidServiceClient;
//import com.ewaste.chat_service.dto.AcceptedBidResponse;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.CrossOrigin;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.client.RestClientException;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class ChatService {

    private final BidServiceClient bidServiceClient;
    private final ProductServiceClient productServiceClient;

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

        System.out.println("Chat ID: " + room.getId());
        System.out.println("Buyer ID: " + room.getBuyerId());
        System.out.println("Seller ID: " + room.getSellerId());
        System.out.println("Sender ID: " + senderId);
        System.out.println("Chat Status: " + room.getStatus());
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


    @Transactional
    public ChatRoom createOrGetChatRoom(UUID bidId, Long userId) {

        // Get JWT from the current authenticated request
        var authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (!(authentication instanceof JwtAuthenticationToken jwtAuth)) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "JWT authentication is required"
            );
        }

        String accessToken = jwtAuth.getToken().getTokenValue();
        // 1. Fetch bid details from Bid Service
        AcceptedBidResponse bid;

        try {
            log.info("Calling Bid Service for bidId: {}", bidId);

            bid = bidServiceClient.getBidById(bidId, accessToken);

            log.info("Bid Service response received. Status: {}",
                    bid != null ? bid.status() : "null");

        } catch (RestClientException ex) {
            log.error("Bid Service call failed", ex);
            throw ex;
        }

        if (bid == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Bid not found"
            );
        }

        // 2. Verify bid status
        if (!"ACCEPTED".equalsIgnoreCase(bid.status())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Chat can only be created for accepted bids"
            );
        }

        // 3. Map buyer ID from collectorId
        Long buyerId = (long) bid.collectorId();

        // 4. Fetch product details from Product Service
        ProductOwnerResponse product;

        try {
            log.info("Calling Product Service for productId: {}",
                    bid.productId());

            product = productServiceClient.getProductById(
                    bid.productId(),
                    accessToken
            );

            log.info("Product Service response received. Product: {}",
                    product != null ? product.name() : "null");

        } catch (RestClientException ex) {
            log.error("Product Service call failed", ex);
            throw ex;
        }

        if (product == null || product.ownerId() == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Product owner not found"
            );
        }

        // 5. Map seller ID from ownerId
        Long sellerId = product.ownerId().longValue();

        // 6. Verify requesting user is a participant
        boolean isParticipant =
                Objects.equals(userId, buyerId) ||
                        Objects.equals(userId, sellerId);

        if (!isParticipant) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You are not authorized to access this chat"
            );
        }

        // 7. Retrieve existing chat room if available
        return chatRoomRepository.findByBidId(bidId)
                .orElseGet(() -> {

                    ChatRoom room = new ChatRoom();

                    room.setBidId(bidId);
                    room.setBuyerId(buyerId);
                    room.setSellerId(sellerId);
                    room.setProductName(product.name());
                    room.setProductId(bid.productId());
                    room.setStatus("ACTIVE");

                    return chatRoomRepository.save(room);
                });
    }

}
