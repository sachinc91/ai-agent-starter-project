# Demo Agent — Spring AI + Ollama Chatbot

A Spring Boot application that exposes a REST API for chatting with a local [Ollama](https://ollama.com/) LLM (default: `llama3.1`).

---

## 🛠 Tech Stack

| Technology | Version |
|------------|---------|
| Java | 17 |
| Spring Boot | 3.5.15 |
| Spring AI | 1.1.7 |
| Ollama (local LLM) | Latest |

---

## ✅ Prerequisites

1. **Java 17+** installed
2. **Maven** (or use the included `mvnw` wrapper)
3. **Ollama** running locally — [Download Ollama](https://ollama.com/download)
4. Pull the model before starting the app:
   ```bash
   ollama pull llama3.1
   ```

---

## ⚙️ Configuration

All configuration is in `src/main/resources/application.properties`:

```properties
spring.application.name=demoagnent
server.servlet.context-path=/demo-agent

# Ollama model
spring.ai.ollama.chat.options.model=llama3.1

# Debug logging
logging.level.org.springframework.ai=DEBUG
logging.level.org.springframework.ai.ollama=DEBUG
logging.level.org.springframework.web.client.RestClient=DEBUG
```

> To change the model, update `spring.ai.ollama.chat.options.model` (e.g. `deepseek-r1`, `mistral`, `phi3`).  
> To change the Ollama server URL (default `http://localhost:11434`), add `spring.ai.ollama.base-url=<url>`.

---

## 🚀 Running the Application

```bash
# Using Maven wrapper
./mvnw spring-boot:run

# Or on Windows
mvnw.cmd spring-boot:run
```

The service starts at: **`http://localhost:8080/demo-agent`**

---

## 📡 API Endpoints

### 1. GET `/demo-agent/api/chat`

Send a message as a query parameter and receive a plain-text response.

**Request:**
```
GET http://localhost:8080/demo-agent/api/chat?message=What is AI?
```

**Response:**
```
AI stands for Artificial Intelligence...
```

> `message` is optional — defaults to `"Hello"` if not provided.

---

### 2. POST `/demo-agent/api/chat`

Send a message as a JSON body and receive a JSON response.

**Request:**
```http
POST http://localhost:8080/demo-agent/api/chat
Content-Type: application/json

{
  "message": "Explain quantum computing"
}
```

**Response:**
```json
{
  "response": "Quantum computing is a type of computation..."
}
```

---

### 3. GET `/demo-agent/api/chat/stream` *(Server-Sent Events)*

Stream the model's response token-by-token in real time (SSE).

**Request:**
```
GET http://localhost:8080/demo-agent/api/chat/stream?message=Tell me a story
```

**Response:** A stream of text chunks pushed as SSE events.

---

## 📋 Logging

With `DEBUG` logging enabled, each token streamed from Ollama is printed in the application logs:

```
INFO  >>> User message: explain quantum computing
DEBUG Ollama chunk: Quantum
DEBUG Ollama chunk:  computing
DEBUG Ollama chunk:  uses qubits...
INFO  <<< Full response: Quantum computing uses qubits...
```

This is especially useful with reasoning models (e.g. `deepseek-r1`) to observe `<think>...</think>` blocks in real time.

---

## 🏗 Project Structure

```
src/
└── main/
    ├── java/com/kns/demoagnent/
    │   ├── DemoagnentApplication.java       # Spring Boot entry point
    │   └── controller/
    │       └── ChatController.java          # REST endpoints for chat
    └── resources/
        └── application.properties           # App configuration
```

---

## 📦 Build

```bash
# Build JAR
./mvnw clean package

# Run the JAR
java -jar target/demoagnent-0.0.1-SNAPSHOT.jar
```

