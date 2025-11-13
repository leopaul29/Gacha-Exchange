package com.gachaexchange.domain;

import java.math.BigDecimal;
import java.time.Instant;

public record Trade(String traderId, String cardName, TradeAction action, int amount, BigDecimal price, Instant timestamp) {}
