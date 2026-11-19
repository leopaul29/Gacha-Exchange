# Gacha Exchange — Audit (2026-11-19)

**Goal it is judged against:** teach deep, transferable Java knowledge. Not ship, not get users,
not impress in an interview. The old README/ROADMAP were written for the portfolio goal, so most
of this audit is about the gap between the two.

## Verdict

The project currently teaches very little, for three reasons:

1. **The code was generated, not written.** `83fef28 first generation`, README credited to
   "Master Spring TER", 17 commits in 6 days (2025-11-13 → 11-18), idle for a year since. The
   interesting bugs below are not ones you hit, debugged and understood — they are latent.
2. **The domain does nothing.** A trade has no effect: price never moves, stock never decreases,
   no trader balance, no order matching. There is no hard problem in the code to force deep
   learning — only framework wiring.
3. **Breadth over depth.** WebFlux + JPA + Redis (blocking *and* reactive) + Kafka + Prometheus
   in 425 lines. Each technology is touched at the "add the starter" level, which is the
   shallowest level there is.

The good news: the bugs it contains are exactly the right ones to learn from. The roadmap uses
them as the first lessons.

## Build state (verified)

| Check | Result |
|---|---|
| `./gradlew build` on Linux | **Fails** — `gradle.properties` hardcodes `org.gradle.java.home=C:\Program Files\...jdk-25.0.1` |
| Build with that line removed (JDK 21 toolchain) | Compiles, then **`bootJar` fails**: `Main class name has not been configured` |
| Tests | **0** (Testcontainers declared, never used) |
| CI | None |

Why `bootJar` fails: `static void main(String[] args)` is package-private. Java 25 accepts it
(JEP 512, instance/compact main), but Spring Boot's `MainClassFinder` only looks for
`public static void main`. A nice first lesson in "the JVM and the tools around it disagree".

## Findings, ranked by what they can teach

### 1. Trades are silently dropped — concurrent emission into a Reactor sink
`TradeEngineService.simulateRandomTrade()` calls `tradeSink.tryEmitNext(trade)` from many
threads at once and ignores the result. `Sinks.many()` is not safe for concurrent producers: a
racing emit returns `FAIL_NON_SERIALIZED` and the element is lost.

Reproduced in isolation (same sink config, 8 producer threads, 200,000 emits):

```
emitted=200000 received=179955 failed=20045
emitted=200000 received=136770 failed=63230
emitted=200000 received=121738 failed=78262
```

**10–39 % of trades never reach the SSE stream**, and nothing logs it. Topic: Java Memory Model,
non-blocking algorithms, single-writer principle.

### 2. The virtual-thread executor is decorative
The scheduler submits to `Executors.newVirtualThreadPerTaskExecutor()`, but the target method is
`@Async`, so each virtual thread only hands the work to Spring's `applicationTaskExecutor`
(Boot default: 8 platform threads, **unbounded queue**). Real concurrency is 8; the queue grows
whenever Postgres is slower than 1,000 inserts/s, until the heap fills. Topic: Spring proxies,
executors, queueing theory, backpressure.

### 3. The TPS metric measures submissions, not trades
`tradeCounter.incrementAndGet()` runs after the virtual thread hands off to `@Async`, so
`trades.per.second` reports ~1000 whatever the database does. The `trades.processing.time` timer
is the only honest number. Topic: measurement, coordinated omission.

### 4. JDBC batching is configured and cannot work
`hibernate.jdbc.batch_size: 50` + `order_inserts`, but `Trade` uses
`GenerationType.IDENTITY`. Hibernate must run each INSERT immediately to read the generated id,
so batching is disabled. Every trade is one round-trip, one transaction (no
`@Transactional`, so `save()` opens and commits its own). Topic: Hibernate internals, id
generation strategies, transaction boundaries.

### 5. Blocking JDBC inside a reactive application
WebFlux is the web layer; JPA is blocking. It works here only because the blocking calls run on
scheduler threads, not on the Netty event loop. One `@GetMapping` that calls a repository would
block an event-loop thread. Topic: threading model of Netty/Reactor vs servlet.

### 6. Shared mutable JPA entities across threads
`cachedCards` is a `volatile List<Card>` of detached, mutable (`@Setter`) entities read by every
thread. The lazy init is a benign race (two threads may both query). If any code ever mutates a
`Card`, it is a data race. `@Version` exists but nothing updates a card, so optimistic locking is
never exercised. Topic: safe publication, immutability, records.

### 7. Money arithmetic without a rounding policy
`price.multiply(BigDecimal.valueOf(nextDouble(0.85, 1.15)))` produces ~17 decimal places; the
column is `numeric(10,2)`, so Postgres rounds silently. No `setScale`/`RoundingMode` anywhere.
Topic: `BigDecimal` scale/precision, `long` minor units, why `double` is banned for money.

### 8. Configuration that does not do what it says
- `spring.webflux.base-path: /api` + `@RequestMapping("/api/trades")` → real URL is
  `/api/api/trades/stream`; the README is wrong.
- `application.yml` lives at the repo root, not `src/main/resources`: it loads only when the app
  starts from the repo root (`file:./`), never from the built jar elsewhere.
- `management.metrics.export.prometheus.enabled` is the Boot 2 property name.
- Unused: `spring-kafka`, `RedisConfig` (no caller), `lettuce-core`/`slf4j-api` (already
  managed), duplicate `postgresql` dependency, duplicate `@EnableScheduling`, `Trader` record,
  `Rarity.priceMultiplier`.
- `ddl-auto: create-drop`: every restart wipes the data; no migrations.

## What is worth keeping

- The **theme** (a market with scarce items, prices and many concurrent actors). A market is one
  of the best possible labs for deep Java: matching engines are where Java low-latency
  techniques were invented (LMAX).
- `Card` with `@Version` and `Trade` with indexes — correct instincts, never exercised.
- Micrometer wiring — useful once the numbers mean something.

Everything else can be deleted without loss.
