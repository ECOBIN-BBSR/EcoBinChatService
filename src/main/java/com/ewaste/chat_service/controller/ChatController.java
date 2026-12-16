
package com.ewaste.chat_service.controller;

import com.ewaste.chat_service.dto.MessageResponse;
import com.ewaste.chat_service.entity.ChatRoom;
import com.ewaste.chat_service.repository.ChatRoomRepository;
import com.ewaste.chat_service.repository.MessageRepository;
import com.ewaste.chat_service.service.ChatService;

import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/chats")
@RequiredArgsConstructor
public class ChatController {

    private final ChatRoomRepository chatRoomRepository;
    private final MessageRepository messageRepository;
    private final ChatService chatService;

    // Get all chats belonging to the authenticated user
    @GetMapping
    public ResponseEntity<?> getMyChats(
            @AuthenticationPrincipal Jwt jwt) {

        Long userId = Long.parseLong(jwt.getSubject());

        List<ChatRoom> chats =
                chatRoomRepository.findByBuyerIdOrSellerId(
                        userId, userId
                );

        return ResponseEntity.ok(chats);
    }

    // Get message history
    @Transactional(readOnly = true)
    @GetMapping("/{chatId}/messages")
    public ResponseEntity<?> getMessages(
            @PathVariable Long chatId,
            @AuthenticationPrincipal Jwt jwt) {

        Long userId = Long.parseLong(jwt.getSubject());

        ChatRoom room = chatRoomRepository.findById(chatId)
                .orElseThrow(() ->
                        new RuntimeException("Chat not found"));

        boolean allowed =
                room.getBuyerId().equals(userId)
                        ||
                        room.getSellerId().equals(userId);

        if (!allowed) {
            return ResponseEntity.status(403).build();
        }

        return ResponseEntity.ok(
                messageRepository
                        .findByChatRoomIdOrderBySentAtAsc(chatId)
                        .stream()
                        .map(message -> new MessageResponse(
                                message.getId(),
                                chatId,
                                message.getSenderId(),
                                message.getContent(),
                                message.getSentAt()
                        ))
                        .toList()
        );
    }

    // Create or retrieve chat for an accepted bid
    @PostMapping("/bids/{bidId}")
    public ResponseEntity<ChatRoom> createChat(
            @PathVariable UUID bidId,
            @AuthenticationPrincipal Jwt jwt) {

        Long userId = Long.parseLong(jwt.getSubject());

        ChatRoom room =
                chatService.createOrGetChatRoom(bidId, userId);

        return ResponseEntity.ok(room);
    }
}
