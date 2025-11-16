package com.gachax.repository;

import com.gachax.domain.Card;
import com.gachax.domain.Rarity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
import java.util.Optional;

public interface CardRepository extends JpaRepository<Card, Long> {
    Optional<Card> findByName(String name);
    List<Card> findByRarity(Rarity rarity);

    @Query("SELECT c FROM Card c WHERE c.availableStock > 0")
    List<Card> findAllAvailable();
}