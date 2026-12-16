
package com.ewaste.chat_service.controller;

import com.ewaste.chat_service.dto.ChatMessageRequest;
import com.ewaste.chat_service.service.ChatService;

import lombok.RequiredArgsConstructor;

import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Controller;

import java.security.Principal;

@Controller
@RequiredArgsConstructor
public class WebSocketChatController {

    private final ChatService chatService;

    @MessageMapping("/chat.send")
    public void sendMessage(
            @Payload ChatMessageRequest request,
            Principal principal) {

        if (principal == null) {
            throw new AccessDeniedException(
                    "Authentication required"
            );
        }

        Long senderId;

        try {
            senderId = Long.parseLong(principal.getName());
        } catch (NumberFormatException ex) {
            throw new AccessDeniedException(
                    "Invalid authenticated user ID"
            );
        }

        System.out.println(
                "Received message from authenticated user: "
                        + senderId
        );

        chatService.sendMessage(
                request.chatId(),
                senderId,
                request.content()
        );
    }
}
