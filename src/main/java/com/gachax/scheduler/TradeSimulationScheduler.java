package com.gachax.scheduler;

import com.gachax.service.TradeEngineService;
import com.gachax.service.TradeMetricsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicLong;

@Component
@RequiredArgsConstructor
@Slf4j
public class TradeSimulationScheduler {

    private final TradeEngineService tradeEngine;
    private final TradeMetricsService metricsService;
//    private ExecutorService a= Executors.newVirtu
    private final ExecutorService executorService = Executors.newVirtualThreadPerTaskExecutor();
    private final AtomicLong tradeCounter = new AtomicLong(0);

    // Generate 100 trades every 100ms = 1000 TPS
    @Scheduled(fixedRate = 100)
    public void simulateHighFrequencyTrading() {
        for (int i = 0; i < 100; i++) {
            executorService.submit(() -> {
                tradeEngine.simulateRandomTrade();
                tradeCounter.incrementAndGet();
            });
        }
    }

    // Calculate TPS every second
    @Scheduled(fixedRate = 1000)
    public void calculateTPS() {
        long count = tradeCounter.getAndSet(0);
        metricsService.updateTradesPerSecond(count);
        log.info("Trades/sec: {}", count);
    }

    // Refresh card cache every 30 seconds
    @Scheduled(fixedRate = 30000)
    public void refreshCache() {
        tradeEngine.refreshCardCache();
    }
}