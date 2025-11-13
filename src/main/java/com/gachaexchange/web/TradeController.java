package com.gachaexchange.web;

import com.gachaexchange.domain.Trade;
import com.gachaexchange.service.TradeEngineService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;


@RestController
@RequestMapping("/api/trades")
@RequiredArgsConstructor
public class TradeController {

    private final TradeEngineService tradeEngine;

    @GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<Trade> streamTrades() {
        return tradeEngine.streamTrades();
    }

    @PostMapping("/simulate")
    public void triggerSimulation() {
        tradeEngine.simulateRandomTrade();
    }
}