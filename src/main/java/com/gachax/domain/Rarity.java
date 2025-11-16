package com.gachax.domain;

import lombok.Getter;

@Getter
public enum Rarity {
    COMMON(1.0),
    UNCOMMON(1.5),
    RARE(3.0),
    SUPER_RARE(5.0),
    ULTRA_RARE(10.0),
    LEGENDARY(20.0);

    private final double priceMultiplier;

    Rarity(double priceMultiplier) {
        this.priceMultiplier = priceMultiplier;
    }
}