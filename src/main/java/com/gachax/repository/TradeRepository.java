package com.gachax.repository;

import com.gachax.domain.Trade;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.Instant;
import java.util.List;

public interface TradeRepository extends JpaRepository<Trade, Long> {

    @Query("SELECT t FROM Trade t WHERE t.timestamp >= :since ORDER BY t.timestamp DESC")
    List<Trade> findRecentTrades(@Param("since") Instant since);

    @Query("SELECT t FROM Trade t WHERE t.traderId = :traderId ORDER BY t.timestamp DESC")
    List<Trade> findByTraderId(@Param("traderId") String traderId);
}