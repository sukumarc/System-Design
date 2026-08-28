# Scalable System Design Patterns in Java

A collection of clean, executable, and production-grade system design patterns implemented in Java. This repository bridges the gap between high-level architectural theory and actual concurrent, thread-safe code implementation.

> 🌟 \*\*Designed for Backend Engineers, Distributed Systems Enthusiasts, and Technical Leaders.\*\*

\---

## 👨‍💻 About the Author: Sukumar Chandrasekaran

I am a **Technical Development Lead \& Backend Architect** with **10+ years of experience** building high-performance, national-scale, and enterprise-grade distributed systems.

* **Portfolio Website:** [sukumarc.com](https://sukumarc.com/)
* **LinkedIn:** [linkedin.com/in/sukumarc](https://linkedin.com/in/sukumarc)
* **GitHub:** [github.com/sukumarc](https://github.com/sukumarc)
* **Contact:** [mail@sukumarc.com](mailto:mail@sukumarc.com)

### Key Architectural \& Engineering Achievements:

* **Distributed Device Management (15M+ Devices):** Architected and led the development of a distributed device management platform for Optical and Wired Networks at Ribbon Communications. Managed a team of 6+ developers, integrated Kafka for real-time telemetry processing, and drove AI integration to improve system efficiency.
* **MitID (Denmark's National Identity):** Designed and delivered robust, secure backend services for Denmark's new national electronic ID system. Implemented authentication and authorization mechanisms using Spring Security and OAuth2, integrated country-specific payment methods, and built global search using Elasticsearch.
* **Debt Management System (Hoist Finance):** Served as Technical Mentor and Design Owner for a multi-country debt management tool, coordinating architecture alignment across complex financial structures.
* **HUE ERP Suite (Worksap):** Designed core ERP modules (Accounts, HR, E-Commerce), implementing high-performance batch processing using Java and Cassandra.

\---

## 💡 Why This Repository?

When preparing for Senior Backend and System Design interviews, engineers are often overwhelmed by abstract diagrams. However, the true test of design lies in **implementation details**:

1. *How do you write a thread-safe sliding window rate limiter in memory?*
2. *How is data partitioned and stored concurrently in a mock Kafka broker?*
3. *How do you handle worker goroutines/threads executing network-bound tasks from a queue?*

This repository answers these questions by pairing **High-Level Design (HLD)** and **Architecture Diagrams** with **pure Java SE code** (using JDK standard concurrency utilities like `ReentrantLock`, `ReentrantReadWriteLock`, and `LinkedBlockingQueue`) that you can compile and run instantly.

\---

## 📚 Patterns Covered

|#|System / Pattern|Java Implementation Highlights|Core Concepts|
|-|-|-|-|
|01|[URL Shortener](./01-URL-Shortener/)|Skeleton structure \& mapping flows|Hash generation, 301/302 redirects, SQL vs NoSQL, Redis caching|
|02|[Rate Limiter](./02-Rate-Limiter/)|Thread-safe sliding window using `ReentrantLock`|In-memory token bucket, sliding window, concurrency control|
|03|[API Gateway Server](./03-API-Gateway-Server/)|Design \& architectural review (No code)|Authentication, rate limiting, routing, SSL termination, circuit breakers|
|04|[Message Queue](./04-Message-Queue/)|Kafka-like broker with CRC32 partitioning \& `ReentrantReadWriteLock`|Pub/Sub, partitioned storage, offset manager, consumers|
|05|[Notification System](./05-Notification-System/)|Polimorphic channel layout (Email/SMS/Push)|Fan-out pattern, service decoupling, templates|
|06|[Chat System](./06-Chat-System/)|JDK `HttpServer` with bounded `LinkedBlockingQueue` and worker threads|Non-blocking HTTP queues, event processing, asynchronous delivery|
|07|[Distributed Logging](./07-Distributed-Logging-System/)|Logging payload models (`LogEntry`, `LogLevel`)|Structured logging, trace/span ID propagation, aggregation|
|08|[Kubernetes Custom Resource](./08-Kubernetes-Custom-Resource/)|Skeleton layout for controller logic|Custom resource definitions (CRD), operator pattern, control loops|
|09|[Payment Processing](./09-Payment-Processing-System/)|Transaction flow skeleton|Payment gateway integrations, ledger database design, idempotency|
|10|[Video Streaming Platform](./10-Video-Streaming-Platform/)|Transcoding \& chunking flows|HLS/DASH, video transcoding, CDN caching, metadata indexing|

\---

## 📁 Directory Structure

Every folder contains a complete breakdown of the design problem:

```
XX-Pattern-Name/
├── README.md       # High-Level Design, Functional \& Non-Functional requirements
├── diagram.md      # System flow and structural architecture diagram
├── Main.java       # Clean, executable Java implementation (zero dependencies)
└── NOTES.md        # Hard-core scaling tips, database sharding, caching strategies, and corner cases
```

\---

## 🚀 Running the Code

All Java examples are written using the standard Java SE libraries and require **no build systems (Maven/Gradle)** or external libraries. This ensures they can be executed immediately on any environment with JDK 11+ installed.

To run a pattern, simply execute:

```bash
java 02-Rate-Limiter/Main.java
```

For the Chat System, start the server:

```bash
java 06-Chat-System/Main.java
```

And test sending messages using a client tool (e.g., `curl` or PowerShell's `Invoke-RestMethod`):

```bash
curl -X POST -H "Content-Type: application/json" -d '{"sender":"Alice","recipient":"Bob","content":"Hello World!"}' http://localhost:8080/send
```

\---

## 🤝 Contributing \& Portfolio Use

This repository is open-sourced under the MIT License. Feel free to use these implementations as reference structures for your own system designs or in portfolio presentations. If you want to add a new pattern:

1. Fork the repository
2. Create a branch: `git checkout -b add/new-design-pattern`
3. Add the design following the 4-file directory structure
4. Open a Pull Request!

