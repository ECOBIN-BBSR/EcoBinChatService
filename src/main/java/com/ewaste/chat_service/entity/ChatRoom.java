package com.ewaste.chat_service.entity;


import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(
        name = "chat_rooms",
        uniqueConstraints = {
                @UniqueConstraint(
                        columnNames = {"product_id", "buyer_id"}
                )
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ChatRoom {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // External service IDs: no JPA relationships

    @Column(name = "product_id", nullable = false)
    private UUID productId;

    @Column(name = "seller_id", nullable = false)
    private Long sellerId;

    @Column(name = "buyer_id", nullable = false)
    private Long buyerId;

    @Column(name = "bid_id", nullable = false, unique = true)
    private UUID bidId;

    @Column(name = "product_name", nullable = false)
    private String productName;

    private LocalDateTime createdAt = LocalDateTime.now();

    private String status = "ACTIVE";
}
