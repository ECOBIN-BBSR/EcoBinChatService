package com.ewaste.chat_service.controller;


import com.ewaste.chat_service.dto.ChatMessageRequest;
import com.ewaste.chat_service.service.ChatService;

import lombok.RequiredArgsConstructor;

import org.springframework.messaging.handler.annotation.*;
import org.springframework.stereotype.Controller;

//import java.security.Principal;

@Controller
@RequiredArgsConstructor
public class WebSocketChatController {

    private final ChatService chatService;

    @MessageMapping("/chat.send")
    public void sendMessage(
            @Payload ChatMessageRequest request) {

        Long senderId = request.senderId();

        System.out.println("Received chat message: "
                + request);
        chatService.sendMessage(
                request.chatId(),
                senderId,
                request.content()
        );
    }
}


//@Controller
//@RequiredArgsConstructor
//public class WebSocketChatController {
//
//    private final ChatService chatService;
//
//    @MessageMapping("/chat.send")
//    public void sendMessage(
//            @Payload ChatMessageRequest request,
//            Principal principal) {
//
//        // Principal name must contain authenticated user ID
//        Long senderId = Long.parseLong(principal.getName());
//
//        chatService.sendMessage(
//                request.chatId(),
//                senderId,
//                request.content()
//        );
//    }
//}