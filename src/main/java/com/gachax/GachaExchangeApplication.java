package com.gachax;


import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;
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
@EnableScheduling
@EnableAsync
public class GachaExchangeApplication {
    public static void main(String[] args) {
        SpringApplication.run(GachaExchangeApplication.class, args);
    }
}
