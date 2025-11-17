package com.gachax.service;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import com.gachax.domain.TradeAction;

import java.util.concurrent.atomic.AtomicLong;

@Service
@Slf4j
public class TradeMetricsService {

    private final Counter totalTradesCounter;
    private final Counter buyTradesCounter;
    private final Counter sellTradesCounter;
    private final Timer tradeProcessingTimer;
    private final AtomicLong tradesPerSecond = new AtomicLong(0);

    public TradeMetricsService(MeterRegistry registry) {
        this.totalTradesCounter = Counter.builder("trades.total")
                .description("Total number of trades processed")
                .register(registry);

        this.buyTradesCounter = Counter.builder("trades.buy")
                .description("Number of buy trades")
                .register(registry);

        this.sellTradesCounter = Counter.builder("trades.sell")
                .description("Number of sell trades")
                .register(registry);

        this.tradeProcessingTimer = Timer.builder("trades.processing.time")
                .description("Time taken to process a trade")
                .register(registry);

        registry.gauge("trades.per.second", tradesPerSecond);
    }

    public void recordTrade(TradeAction action) {
        totalTradesCounter.increment();
        if (action == TradeAction.BUY) {
            buyTradesCounter.increment();
        } else {
            sellTradesCounter.increment();
        }
    }

    public void recordProcessingTime(Runnable task) {
        tradeProcessingTimer.record(task);
    }

    public void updateTradesPerSecond(long count) {
        tradesPerSecond.set(count);
    }
}