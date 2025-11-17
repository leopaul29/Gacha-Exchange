package com.gachax.service;

import com.gachax.domain.Card;
import com.gachax.domain.Trade;
import com.gachax.domain.TradeAction;
import com.gachax.repository.CardRepository;
import com.gachax.repository.TradeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Sinks;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

@Service
@RequiredArgsConstructor
@Slf4j
public class TradeEngineService {

    private final CardRepository cardRepository;
    private final TradeRepository tradeRepository;
    private final TradeMetricsService metricsService;
    private final Sinks.Many<Trade> tradeSink = Sinks.many().multicast().onBackpressureBuffer(10000);

    private volatile List<Card> cachedCards;

    public Flux<Trade> streamTrades() {
        return tradeSink.asFlux();
    }

    @Async
    public void simulateRandomTrade() {
        metricsService.recordProcessingTime(() -> {
            if (cachedCards == null || cachedCards.isEmpty()) {
                cachedCards = cardRepository.findAllAvailable();
            }

            if (cachedCards.isEmpty()) {
                log.warn("No available cards for trading");
                return;
            }

            Card card = cachedCards.get(ThreadLocalRandom.current().nextInt(cachedCards.size()));
            TradeAction action = ThreadLocalRandom.current().nextBoolean() ? TradeAction.BUY : TradeAction.SELL;
            int quantity = ThreadLocalRandom.current().nextInt(1, Math.min(5, card.getAvailableStock().intValue() + 1));

            // Price volatility (±15%)
            BigDecimal priceVariation = card.getCurrentPrice()
                    .multiply(BigDecimal.valueOf(ThreadLocalRandom.current().nextDouble(0.85, 1.15)));

            Trade trade = Trade.builder()
                    .traderId("otaku" + ThreadLocalRandom.current().nextInt(1000))
                    .cardId(card.getId())
                    .cardName(card.getName())
                    .action(action)
                    .quantity(quantity)
                    .pricePerUnit(priceVariation)
                    .timestamp(Instant.now())
                    .build();

            // Async save
            tradeRepository.save(trade);

            // Record metrics
            metricsService.recordTrade(action);

            // Emit to stream
            tradeSink.tryEmitNext(trade);
        });
    }

    public void refreshCardCache() {
        cachedCards = cardRepository.findAllAvailable();
        log.info("Refreshed card cache: {} cards", cachedCards.size());
    }
}