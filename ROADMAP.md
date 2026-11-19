# Gacha Exchange — Learning Roadmap

This replaces the previous feature roadmap (Spring AI, React dashboard, Kafka, Grafana…). That
roadmap optimised for "looks impressive"; this one optimises for **understanding the JVM and
Java deeply**. See [AUDIT.md](AUDIT.md) for why.

## Rules

1. **You write the core code.** An agent may explain, review, and write test scaffolding or
   build config. It does not write the engine, the concurrency code, or the fix to a bug you are
   studying. Generated code is why the first version taught nothing.
2. **No feature without a concept.** A feature enters only if it forces a new piece of
   knowledge. "Users would like it" is not a reason here.
3. **Every claim gets a measurement.** "Faster", "thread-safe", "no allocation" must be backed by
   a JMH benchmark, a jcstress/concurrency test, a JFR recording, or a failing-then-passing test.
4. **Done = proof + note.** Each module ends with (a) a test or benchmark in the repo and
   (b) a short `notes/NN-topic.md` in your own words: what you predicted, what you measured, why
   they differed. The prediction-vs-result gap is where the learning is.
5. **Plain Java first, framework last.** The engine is a plain Java module with zero
   dependencies. Spring comes back in module 8, as an adapter around it, once you know what it
   does for you.

Target: JDK 25 (LTS). Rough pace: one module per 1–2 weeks of evenings. Modules are ordered; each
assumes the previous ones.

---

## Module 0 — Make it honest (½ week)

**Learn:** Gradle toolchains, the module path vs classpath, JUnit 5, what `bootJar` needs.

- Remove `org.gradle.java.home` from `gradle.properties`; build on Linux with the toolchain.
- Split into Gradle subprojects: `engine/` (plain Java, no dependencies) and `app/` (Spring,
  later). Put the current Spring code in `app/` untouched for now.
- Make `main` public, move `application.yml` to `src/main/resources`, fix the `/api/api` path.
- Add a GitHub Actions job: `./gradlew build` on JDK 25.

**Proof:** CI green. **Read:** Gradle docs — *Toolchains for JVM projects*.

## Module 1 — The Java Memory Model, via the sink bug (1–2 weeks)

**Learn:** happens-before, visibility vs atomicity, `volatile`, CAS, safe publication, why
`Sinks.many()` refuses concurrent producers.

- Reproduce finding #1 as a failing test (count emitted vs received).
- Fix it three ways and compare: (a) a lock around emit, (b)
  `emitNext(..., EmitFailureHandler.busyLooping(...))`, (c) a **single writer thread** fed by a
  queue. Explain which one you would use and why.
- Write jcstress tests for: the `cachedCards` lazy init, a non-volatile flag, a broken
  double-checked locking. Watch them fail on your machine.
- Replace `Card` with an immutable `record` and an atomic swap of the whole snapshot.

**Proof:** jcstress results committed; sink test green. **Read:** JLS §17.4; *Java Concurrency in
Practice* ch. 2–3, 15–16; Aleksey Shipilëv, *Java Memory Model Pragmatics*.

## Module 2 — A real domain: the order book, in plain Java (2 weeks)

**Learn:** modern Java modelling (records, sealed interfaces, pattern-matching `switch`),
invariants, data-structure choice, money representation.

- Replace "random trade" with **limit orders** and a matching engine: price-time priority,
  partial fills, cancel. Card stock and trader balances actually change.
- Model events as a sealed hierarchy (`OrderAccepted`, `Trade`, `OrderCancelled`, `Rejected`) and
  handle them with exhaustive `switch`.
- Money as `long` minor units; compare with `BigDecimal` and write down the rounding policy.
- Property-based tests (jqwik): total stock and total money are conserved, the book never
  crosses (best bid < best ask), no negative balance.

**Proof:** property tests with 10,000+ generated cases. **Read:** *Effective Java* items on
immutability and enums; JEP 409 (sealed), JEP 441 (pattern switch).

## Module 3 — Measuring properly: JMH and the JIT (1–2 weeks)

**Learn:** why naive benchmarks lie, warm-up, dead-code elimination, inlining, escape analysis,
allocation profiling.

- JMH benchmarks for the order book: `TreeMap<Long, Deque<Order>>` vs a price-indexed array vs
  your own structure. Measure ops/s **and** bytes allocated per op (`-prof gc`).
- Reproduce the classic JMH traps on purpose (no `Blackhole`, constant folding) and fix them.
- Look at what the JIT did: `-XX:+PrintCompilation`, `-XX:+PrintInlining`; one hot method read in
  JITWatch or with `-XX:+PrintAssembly` (hsdis).
- Make the matching hot path allocation-free and prove it.

**Proof:** benchmark results table in the note, before/after. **Read:** JMH samples (all of them);
Shipilëv, *JMH: The Lesser of Two Evils*.

## Module 4 — Threading models, head to head (2 weeks)

**Learn:** platform threads, virtual threads (continuations, carrier threads, pinning), Reactor
schedulers, the single-threaded event loop, mechanical sympathy.

Run the same workload — N simulated traders submitting orders — four ways:
1. Fixed platform pool + `synchronized` order book.
2. Virtual thread per trader + `ReentrantLock`. Observe with JFR `jdk.VirtualThreadPinned`;
   understand what JEP 491 changed in JDK 24.
3. Reactor pipeline with explicit backpressure.
4. **Single-writer engine behind a ring buffer** you write yourself (LMAX-style: pre-allocated
   slots, sequence numbers, padding against false sharing).

Then add `StructuredTaskScope` and `ScopedValue` where they fit (trader sessions).

**Proof:** latency percentiles (p50/p99/p99.9) per model with HdrHistogram, done right (no
coordinated omission). **Read:** JEP 444, 491, 505, 506; Martin Thompson, *LMAX Disruptor* paper;
Gil Tene, *How NOT to Measure Latency*.

## Module 5 — The JVM at runtime: GC, JFR, memory (1–2 weeks)

**Learn:** object layout, compact object headers, G1 vs generational ZGC, safepoints, heap
dumps, off-heap memory.

- Measure object sizes with JOL; turn on `-XX:+UseCompactObjectHeaders` (JEP 519) and re-measure.
- Run the 1-hour soak test under G1 and ZGC; compare pause times and p99.9 latency from Module 4.
- Profile with JFR + JDK Mission Control; find the top allocator and fix it.
- Reproduce finding #2 (unbounded queue): make it run out of memory, take a heap dump, find the
  culprit in Eclipse MAT.

**Proof:** GC comparison table + one heap-dump analysis in the note. **Read:** JEP 439, 519;
*Java Performance* (Scott Oaks, 2nd ed.) chapters on GC and JFR.

## Module 6 — Durability without a database: your own journal (2 weeks)

**Learn:** NIO `FileChannel`, memory-mapped files, `force()` and what fsync costs, binary
encoding, crash recovery. The Foreign Function & Memory API (JEP 454) for off-heap buffers.

- Append every engine event to a write-ahead log (binary format you design, with checksums).
- Rebuild the order book by replaying the log on startup; add periodic snapshots.
- Kill the process with `kill -9` mid-write in a test and prove recovery is correct.
- Compare throughput: fsync every event vs group commit.

**Proof:** crash-recovery test that kills a child JVM. **Read:** JEP 454; Jay Kreps, *The Log*.

## Module 7 — Then Postgres, understood (1 week)

**Learn:** what JPA/Hibernate does underneath, and when not to use it.

- Project trades from the journal into Postgres (read model).
- Reproduce finding #4: measure IDENTITY vs `SEQUENCE` with pooled optimizer vs raw JDBC batch vs
  `COPY`. Explain the numbers.
- Reproduce an N+1 and a lost update; fix the lost update with `@Version` under real contention.
- Flyway migrations; Testcontainers integration tests.

**Proof:** insert-throughput table; contention test. **Read:** Vlad Mihalcea, *High-Performance
Java Persistence* (id generation, batching, locking chapters).

## Module 8 — Spring, from the inside (1–2 weeks)

**Learn:** reflection, `MethodHandle`, dynamic proxies, annotation processing, how DI and AOP
work — so Spring stops being magic.

- Write a ~200-line DI container: classpath scan, constructor injection, singleton scope.
- Write a JDK dynamic proxy that implements a toy `@Async`; reproduce the self-invocation trap.
- Remove Lombok and write a small annotation processor that generates one thing you used it for.
- Then wire the engine into Spring Boot as an adapter: SSE stream of engine events (WebFlux) and
  an order-entry endpoint, with virtual threads enabled. Explain finding #2 in terms of what you
  built.

**Proof:** your container passes its own tests; the app runs. **Read:** Spring Framework
reference, *AOP Proxies*; JSR 269 (annotation processing).

## Optional, only if still curious

- Reactive Streams from scratch: write a `Publisher` that passes the Reactive Streams TCK.
- GraalVM native image of the engine; compare startup and peak throughput with the JIT.
- A binary order-entry protocol over raw NIO selectors, then over Netty.

## Explicitly dropped

Spring AI, React dashboard, Grafana dashboards, Kafka, Redis, Docker polish, demo video, v1.0.0
release. None of them teaches Java; each would take time from something that does. Any of them
can come back later only under Rule 2.
