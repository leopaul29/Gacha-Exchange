package com.gachaexchange.service;

import com.gachaexchange.domain.*;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Sinks;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class TradeEngineService {
    private final Sinks.Many<Trade> tradeSink = Sinks.many().multicast().onBackpressureBuffer();

    public Flux<Trade> streamTrades() {
        return tradeSink.asFlux();
    }

    public void simulateRandomTrade() {
        Trade trade = new Trade(
                "otaku" + ThreadLocalRandom.current().nextInt(1000),
                "Sailor Moon Ultra Rare",
                ThreadLocalRandom.current().nextBoolean() ? TradeAction.BUY : TradeAction.SELL,
                ThreadLocalRandom.current().nextInt(1, 5),
                BigDecimal.valueOf(ThreadLocalRandom.current().nextDouble(1000, 15000)),
                Instant.now()
        );
        tradeSink.tryEmitNext(trade);
    }
}