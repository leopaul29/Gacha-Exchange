package com.gachaexchange.domain;

import java.math.BigDecimal;

public record Trader(String id, String nickname, BigDecimal balance) {}
