# LuminaVoice 📞

**LuminaVoice** is a Real-Time AI Telecom Call Assistant designed to detect fraud rings and surface live caller trust scores instantaneously.

## 🎯 Use Case
Telecom fraud is increasingly sophisticated, with scammers operating in deep, multi-hop networks. Traditional relational databases (SQL) are often too slow to run deep multi-table joins to identify if a caller is connected to a known scam network *while the call is active*. 

LuminaVoice solves this by bypassing long SQL joins entirely. It utilizes a **Graph Database (Neo4j)** to instantly map and trace fraud networks. Combined with **Spring AI** to process live transcripts, the backend seamlessly delivers a dynamically updating "Trust Score" to a real-time reactive dashboard, allowing agents to hang up on scam rings instantly.

## 🏗️ Architecture
- **Backend Processing:** Java 23 & Spring Boot 3.4
- **AI & Sentiment:** Spring AI
- **Graph Analytics:** Neo4j (for complex 3+ hop relational traversing)
- **Frontend Dashboard:** Vaadin Flow (utilizing Server-Push and Reactive Websockets via Project Reactor `Flux`)
- **Infrastructure:** Docker Compose

## 🚀 Getting Started

### Prerequisites
- Docker & Docker Compose
- Java 23 installed on host

### Running the Application

1. **Initialize the Infrastructure**
   Bring up the Neo4j Graph database and PostgreSQL instance via Docker:
   ```bash
   docker-compose up -d
   ```

2. **Boot the Server**
   Start the Spring Boot backend. The system will automatically seed mock Neo4j nodes and start the Vaadin development server:
   ```bash
   mvn spring-boot:run
   ```

3. **Navigate to the Dashboard**
   Observe the live data streams and trust-meter analytics instantly at:
   [http://localhost:8082](http://localhost:8082)
