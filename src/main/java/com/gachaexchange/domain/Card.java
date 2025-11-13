package com.gachaexchange.domain;

import java.math.BigDecimal;

public record Card(String name, String rarity, BigDecimal currentPrice, long availableStock) {}
