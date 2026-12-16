
package com.ewaste.chat_service.config;

import com.ewaste.chat_service.repository.ChatRoomRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class WebSocketAuthInterceptor implements ChannelInterceptor {

    private final ChatRoomRepository chatRoomRepository;
    private final JwtDecoder jwtDecoder;

    private static final String CHAT_TOPIC_PREFIX = "/topic/chats/";

    @Override
    public Message<?> preSend(
            Message<?> message,
            MessageChannel channel) {

        StompHeaderAccessor accessor =
                MessageHeaderAccessor.getAccessor(
                        message,
                        StompHeaderAccessor.class
                );

        if (accessor == null) {
            throw new IllegalStateException(
                    "STOMP header accessor is unavailable"
            );
        }

        StompCommand command = accessor.getCommand();

        // 1. Authenticate the WebSocket connection
        if (StompCommand.CONNECT.equals(command)) {

            String authorization =
                    accessor.getFirstNativeHeader("Authorization");

            if (authorization == null ||
                    !authorization.startsWith("Bearer ")) {

                throw new AccessDeniedException(
                        "Missing or invalid Authorization header"
                );
            }

            String token = authorization.substring(7);

            try {
                Jwt jwt = jwtDecoder.decode(token);

                String userId = jwt.getSubject();

                // DEBUG LOG
                System.out.println("JWT Subject: " + jwt.getSubject());

                if (userId == null ||
                        !userId.matches("\\d+")) {

                    throw new AccessDeniedException(
                            "Invalid user ID in JWT"
                    );
                }

                // Attach authenticated identity to STOMP session
                accessor.setUser(new JwtAuthenticationToken(jwt));

            } catch (JwtException ex) {

                throw new AccessDeniedException(
                        "Invalid or expired JWT token"
                );
            }
        }

        // 2. Authorize chat subscription

        if (StompCommand.SUBSCRIBE.equals(command)) {

            System.out.println(">>> SUBSCRIBE command received");

            String destination = accessor.getDestination();

            System.out.println("SUBSCRIBE Destination: " + destination);

            if (destination != null &&
                    destination.startsWith(CHAT_TOPIC_PREFIX)) {

                var principal = accessor.getUser();

                System.out.println("Principal: " + principal);

                if (principal == null) {
                    System.out.println("ERROR: Principal is NULL");

                    throw new AccessDeniedException(
                            "Authentication required"
                    );
                }

                String userIdValue = principal.getName();

                System.out.println("Authenticated User: " + userIdValue);

                if (userIdValue == null ||
                        !userIdValue.matches("\\d+")) {

                    throw new AccessDeniedException(
                            "Invalid authenticated user"
                    );
                }

                String chatIdValue =
                        destination.substring(CHAT_TOPIC_PREFIX.length());

                System.out.println("Chat ID from destination: " + chatIdValue);

                if (!chatIdValue.matches("\\d+")) {
                    throw new AccessDeniedException(
                            "Invalid chat ID"
                    );
                }

                Long userId = Long.parseLong(userIdValue);
                Long chatId = Long.parseLong(chatIdValue);

                boolean allowed =
                        chatRoomRepository.existsByIdAndBuyerIdOrIdAndSellerId(
                                chatId, userId,
                                chatId, userId
                        );

                System.out.println("Subscription Allowed: " + allowed);

                if (!allowed) {
                    throw new AccessDeniedException(
                            "You cannot access this chat"
                    );
                }
            }
        }


        return message;
    }
}
