package com.ewaste.chat_service.config;

import com.ewaste.chat_service.repository.ChatRoomRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.messaging.*;
import org.springframework.messaging.simp.stomp.*;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Component;

import java.security.Principal;

@Component
@RequiredArgsConstructor
public class WebSocketAuthInterceptor
        implements ChannelInterceptor {

    private final ChatRoomRepository chatRoomRepository;

    @Override
    public Message<?> preSend(
            Message<?> message,
            MessageChannel channel) {

        StompHeaderAccessor accessor =
                StompHeaderAccessor.wrap(message);

        if (accessor.getCommand() == StompCommand.SUBSCRIBE) {

            String destination = accessor.getDestination();

            if (destination != null &&
                    destination.startsWith("/topic/chats/")) {

                Principal principal = accessor.getUser();

                if (principal == null) {
                    throw new AccessDeniedException(
                            "Authentication required");
                }

                Long userId =
                        Long.parseLong(principal.getName());

                Long chatId = Long.parseLong(
                        destination.substring(
                                "/topic/chats/".length()
                        )
                );

                boolean allowed =
                        chatRoomRepository
                                .existsByIdAndBuyerIdOrIdAndSellerId(
                                        chatId, userId,
                                        chatId, userId
                                );

                if (!allowed) {
                    throw new AccessDeniedException(
                            "You cannot access this chat");
                }
            }
        }

        return message;
    }
}