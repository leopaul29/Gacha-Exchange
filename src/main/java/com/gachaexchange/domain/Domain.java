package com.gachaexchange.domain;

import java.math.BigDecimal;
import java.time.Instant;

public record Trade(String traderId, String cardName, TradeAction action, int amount, BigDecimal price, Instant timestamp) {}

enum TradeAction { BUY, SELL }

public record Card(String name, String rarity, BigDecimal currentPrice, long availableStock) {}

public record Trader(String id, String nickname, BigDecimal balance) {}