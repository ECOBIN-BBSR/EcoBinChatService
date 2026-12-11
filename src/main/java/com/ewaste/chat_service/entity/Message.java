package com.ewaste.chat_service.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "messages")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Message {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Internal relationship: ChatRoom belongs to our service

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "chat_id", nullable = false)
    @JsonIgnore
    private ChatRoom chatRoom;

    // External user ID

    @Column(name = "sender_id", nullable = false)
    private Long senderId;

    @Column(nullable = false, length = 5000)
    private String content;

    private LocalDateTime sentAt = LocalDateTime.now();
}
