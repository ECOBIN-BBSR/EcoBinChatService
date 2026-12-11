package com.ewaste.chat_service.controller;

import com.ewaste.chat_service.entity.ChatRoom;
import com.ewaste.chat_service.repository.ChatRoomRepository;
import com.ewaste.chat_service.repository.MessageRepository;
import com.ewaste.chat_service.service.ChatService;

import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/chats")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:5173")
public class ChatController {

    private final ChatRoomRepository chatRoomRepository;
    private final MessageRepository messageRepository;
    private final ChatService chatService;

    // Get all chats belonging to a user
    @GetMapping
    public ResponseEntity<?> getMyChats(
            @RequestParam Long userId) {

        List<ChatRoom> chats =
                chatRoomRepository.findByBuyerIdOrSellerId(
                        userId, userId
                );

        return ResponseEntity.ok(chats);
    }

    // Get message history
    @GetMapping("/{chatId}/messages")
    public ResponseEntity<?> getMessages(
            @PathVariable Long chatId,
            @RequestParam Long userId) {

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
        );
    }

    // Create or retrieve chat for an accepted bid
    @PostMapping("/bids/{bidId}")
    public ResponseEntity<ChatRoom> createChat(
            @PathVariable UUID bidId,
            @RequestParam Long userId) {

        ChatRoom room =
                chatService.createOrGetChatRoom(bidId, userId);

        return ResponseEntity.ok(room);
    }
}