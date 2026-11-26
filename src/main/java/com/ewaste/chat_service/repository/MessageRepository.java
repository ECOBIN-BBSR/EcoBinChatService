package com.ewaste.chat_service.repository;


import com.ewaste.chat_service.entity.Message;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MessageRepository
        extends JpaRepository<Message, Long> {

    List<Message> findByChatRoomIdOrderBySentAtAsc(
            Long chatId
    );
}
