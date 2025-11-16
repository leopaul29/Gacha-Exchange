package com.gachax.config;

import com.gachax.domain.Card;
import com.gachax.domain.Rarity;
import com.gachax.repository.CardRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final CardRepository cardRepository;

    @Override
    public void run(String... args) {
        if (cardRepository.count() > 0) {
            log.info("Cards already initialized, skipping seed data");
            return;
        }

        List<Card> cards = List.of(
                // Legendary
                Card.builder().name("Goku Super Saiyan God").rarity(Rarity.LEGENDARY)
                        .currentPrice(new BigDecimal("25000.00")).availableStock(5L)
                        .lastPriceUpdate(Instant.now()).build(),

                Card.builder().name("Sailor Moon Eternal").rarity(Rarity.LEGENDARY)
                        .currentPrice(new BigDecimal("22000.00")).availableStock(8L)
                        .lastPriceUpdate(Instant.now()).build(),

                // Ultra Rare
                Card.builder().name("Luffy Gear 5").rarity(Rarity.ULTRA_RARE)
                        .currentPrice(new BigDecimal("12000.00")).availableStock(15L)
                        .lastPriceUpdate(Instant.now()).build(),

                Card.builder().name("Naruto Hokage").rarity(Rarity.ULTRA_RARE)
                        .currentPrice(new BigDecimal("11500.00")).availableStock(20L)
                        .lastPriceUpdate(Instant.now()).build(),

                Card.builder().name("Mikasa Ackerman").rarity(Rarity.ULTRA_RARE)
                        .currentPrice(new BigDecimal("10000.00")).availableStock(18L)
                        .lastPriceUpdate(Instant.now()).build(),

                // Super Rare
                Card.builder().name("Tanjiro Demon Slayer").rarity(Rarity.SUPER_RARE)
                        .currentPrice(new BigDecimal("5500.00")).availableStock(40L)
                        .lastPriceUpdate(Instant.now()).build(),

                Card.builder().name("Edward Elric").rarity(Rarity.SUPER_RARE)
                        .currentPrice(new BigDecimal("5000.00")).availableStock(35L)
                        .lastPriceUpdate(Instant.now()).build(),

                // Rare
                Card.builder().name("Asuna Yuuki").rarity(Rarity.RARE)
                        .currentPrice(new BigDecimal("3000.00")).availableStock(100L)
                        .lastPriceUpdate(Instant.now()).build(),

                Card.builder().name("Levi Ackerman").rarity(Rarity.RARE)
                        .currentPrice(new BigDecimal("3200.00")).availableStock(90L)
                        .lastPriceUpdate(Instant.now()).build(),

                // Uncommon
                Card.builder().name("Pikachu").rarity(Rarity.UNCOMMON)
                        .currentPrice(new BigDecimal("1500.00")).availableStock(200L)
                        .lastPriceUpdate(Instant.now()).build(),

                Card.builder().name("Nezuko Kamado").rarity(Rarity.UNCOMMON)
                        .currentPrice(new BigDecimal("1800.00")).availableStock(180L)
                        .lastPriceUpdate(Instant.now()).build(),

                // Common
                Card.builder().name("Shinji Ikari").rarity(Rarity.COMMON)
                        .currentPrice(new BigDecimal("800.00")).availableStock(500L)
                        .lastPriceUpdate(Instant.now()).build(),

                Card.builder().name("Saitama").rarity(Rarity.COMMON)
                        .currentPrice(new BigDecimal("900.00")).availableStock(450L)
                        .lastPriceUpdate(Instant.now()).build()
        );

        cardRepository.saveAll(cards);
        log.info("Initialized {} cards", cards.size());
    }
}