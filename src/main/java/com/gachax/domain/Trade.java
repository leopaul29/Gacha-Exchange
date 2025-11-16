package com.gachax.domain;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "trades", indexes = {
        @Index(name = "idx_trader_id", columnList = "traderId"),
        @Index(name = "idx_card_id", columnList = "cardId"),
        @Index(name = "idx_timestamp", columnList = "timestamp")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Trade {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String traderId;

    @Column(nullable = false)
    private Long cardId;

    @Column(nullable = false)
    private String cardName; // Denormalized for performance

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TradeAction action;

    @Column(nullable = false)
    private Integer quantity;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal pricePerUnit;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal totalValue;

    @Column(nullable = false)
    private Instant timestamp;

    @PrePersist
    public void calculateTotalValue() {
        this.totalValue = pricePerUnit.multiply(BigDecimal.valueOf(quantity));
    }
}