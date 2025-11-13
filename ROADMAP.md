# 🎴 Gacha Exchange — Development Roadmap

### 🏗️ Phase 1: Core Foundation (Current Stage)
- ✅ **Spring Boot 3.5** skeleton created
- ✅ **Reactive trade engine (WebFlux)** with event streaming
- ✅ **Domain model:** `Trade`, `Card`, `Trader`
- ✅ **REST endpoints** for trade simulation and live stream
- ✅ **Gradle build setup** for Java 23

---

### 🚀 Phase 2: Data & Messaging Integration
**Goal:** Make the system scalable and data-driven.

#### 2.1 Persistence Layer
- Add PostgreSQL integration via Spring Data JPA.
- Define repositories for `Trade`, `Card`, and `Trader`.
- Introduce Liquibase or Flyway for database migrations.

#### 2.2 Caching Layer
- Integrate Redis for hot data (top cards, recent trades).
- Implement price caching for frequently accessed cards.

#### 2.3 Event Streaming
- Add Kafka or Redis Streams for publishing and consuming trade events.
- Refactor `TradeEngineService` to publish trades to a topic.
- Add `TradeConsumerService` for async event handling.

---

### ⚙️ Phase 3: Business Logic & Simulation
**Goal:** Enhance realism and load capacity.

#### 3.1 Trade Simulation Engine
- Introduce configurable scheduler to simulate thousands of trades/sec.
- Randomize card selections, trader profiles, and price volatility.
- Benchmark performance between Reactor and Virtual Threads.

#### 3.2 Pricing Service
- Implement demand-based dynamic pricing.
- Adjust prices with Gaussian or weighted probability functions.

#### 3.3 Ranking System
- Create `RankingService` to track trader performance.
- Add leaderboard REST API endpoint.

---

### 🧠 Phase 4: Observability & Monitoring
**Goal:** Make the system production-grade.

#### 4.1 Metrics & Health
- Expose Actuator endpoints (`/actuator/metrics`, `/actuator/health`).
- Add Micrometer Prometheus registry and create Grafana dashboard.

#### 4.2 Logging & Tracing
- Integrate OpenTelemetry for distributed tracing.
- Configure structured JSON logs with correlation IDs.

---

### 💬 Phase 5: Advanced Features
**Goal:** Add innovation and interview “wow” factor.

#### 5.1 Spring AI Integration
- Use **Spring AI** to generate market insights (e.g., “Naruto is trending!”).
- Experiment with Advisors API for contextual recommendations.

#### 5.2 Frontend Dashboard
- Build a simple **React** dashboard with WebSocket/SSE live ticker.
- Display live trades, price graphs, and leaderboard.

#### 5.3 Testing & CI/CD
- Add integration tests using Testcontainers (PostgreSQL + Kafka).
- Set up GitHub Actions pipeline (build, test, lint, deploy).

---

### 🏁 Phase 6: Release & Showcase
**Goal:** Make it GitHub and portfolio ready.

- Write detailed documentation (README + API reference).
- Record demo video or GIF showcasing trade simulation.
- Publish metrics dashboard screenshots.
- Tag v1.0.0 release on GitHub.

---

### 📚 References
- [Spring Boot 3.5 Docs](https://docs.spring.io/spring-boot/docs/3.5.2/reference/html/)
- [Project Reactor](https://projectreactor.io/)
- [Spring AI Overview](https://docs.spring.io/spring-ai/reference/)
- [Master Spring TER on Medium](https://medium.com/@master-spring-ter)
