package com.gachaexchange;


import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
/*
 * ┌────────────────────────────────────────────────────────────────┐
 * │ GACHA EXCHANGE – Anime Trading Simulator (Spring Boot 3.5) │
 * └────────────────────────────────────────────────────────────────┘
 * Stack:
 * - Java 23 + Spring Boot 3.5.x
 * - WebFlux / Virtual Threads
 * - Kafka / Redis Streams
 * - PostgreSQL + Redis Cache
 * - Actuator + Micrometer (Prometheus/Grafana)
 */

@SpringBootApplication
public class GachaExchangeApplication {
    public static void main(String[] args) {
        SpringApplication.run(GachaExchangeApplication.class, args);
    }
}