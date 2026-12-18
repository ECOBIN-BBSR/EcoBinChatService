//package com.ewaste.chat_service.config;
//
//import lombok.RequiredArgsConstructor;
//import org.springframework.context.annotation.Configuration;
//import org.springframework.messaging.simp.config.*;
//import org.springframework.web.socket.config.annotation.*;
//
//@Configuration
//@EnableWebSocketMessageBroker
//@RequiredArgsConstructor
//public class WebSocketConfig
//        implements WebSocketMessageBrokerConfigurer {
//
//    private final WebSocketAuthInterceptor authInterceptor;
//
//    @Override
//    public void registerStompEndpoints(
//            StompEndpointRegistry registry) {
//
//        registry.addEndpoint("/ws")
//                .setAllowedOrigins("http://localhost:3000")
//                .withSockJS();
//    }
//
//    @Override
//    public void configureMessageBroker(
//            MessageBrokerRegistry registry) {
//
//        // Client sends messages to backend
//        registry.setApplicationDestinationPrefixes("/app");
//
//        // Backend broadcasts messages to subscribers
//        registry.enableSimpleBroker("/topic");
//
//    }
//
//    @Override
//    public void configureClientInboundChannel(
//            ChannelRegistration registration) {
//
//        registration.interceptors(authInterceptor);
//    }
//}


package com.ewaste.chat_service.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.*;
import org.springframework.web.socket.config.annotation.*;
import lombok.RequiredArgsConstructor;

@Configuration
@EnableWebSocketMessageBroker
@RequiredArgsConstructor
public class WebSocketConfig
        implements WebSocketMessageBrokerConfigurer {

    private final WebSocketAuthInterceptor authInterceptor;

    @Override
    public void registerStompEndpoints(
            StompEndpointRegistry registry) {

//        registry.addEndpoint("/ws")
//                .setAllowedOrigins("http://localhost:3000")
//                .withSockJS();
        registry.addEndpoint("/ws-native")
                .setAllowedOriginPatterns("http://localhost:5173",
                        "https://ecobinui.onrender.com");
    }

    @Override
    public void configureMessageBroker(
            MessageBrokerRegistry registry) {

        // Client sends messages to backend
        registry.setApplicationDestinationPrefixes("/app");

        // Backend broadcasts messages to subscribers
        registry.enableSimpleBroker("/topic");
    }

    @Override
    public void configureClientInboundChannel(
            ChannelRegistration registration) {

        registration.interceptors(authInterceptor);
    }
}
