package com.kns.aiagent.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

    private static final Logger log = LoggerFactory.getLogger(ChatController.class);

    private final ChatClient chatClient;

    public ChatController(ChatClient.Builder chatClientBuilder) {
        this.chatClient = chatClientBuilder.build();
    }

    /**
     * Simple chat endpoint (collects full streamed response, logs every chunk).
     * GET /api/chat?message=Hello
     */
    @GetMapping
    public String chat(@RequestParam(required = false, defaultValue = "Hello") String message) {
        log.info(">>> User message: {}", message);
        StringBuilder full = new StringBuilder();
        chatClient.prompt()
                .user(message)
                .stream()
                .content()
                .doOnNext(chunk -> {
                    log.debug("Ollama chunk: {}", chunk);
                    full.append(chunk);
                })
                .blockLast();
        log.info("<<< Full response: {}", full);
        return full.toString();
    }

    /**
     * Chat endpoint accepting a JSON body (collects full streamed response, logs every chunk).
     * POST /api/chat
     * Body: { "message": "Hello" }
     */
    @PostMapping
    public ChatResponse chatPost(@RequestBody ChatRequest request) {
        log.info(">>> User message: {}", request.message());
        StringBuilder full = new StringBuilder();
        chatClient.prompt()
                .user(request.message())
                .stream()
                .content()
                .doOnNext(chunk -> {
                    log.debug("Ollama chunk: {}", chunk);
                    full.append(chunk);
                })
                .blockLast();
        log.info("<<< Full response: {}", full);
        return new ChatResponse(full.toString());
    }

    /**
     * Server-Sent Events streaming endpoint — pushes each token to the client in real time.
     * GET /api/chat/stream?message=Hello
     */
    @GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> stream(@RequestParam(required = false, defaultValue = "Hello") String message) {
        log.info(">>> [SSE] User message: {}", message);
        return chatClient.prompt()
                .user(message)
                .stream()
                .content()
                .doOnNext(chunk -> log.debug("Ollama stream chunk: {}", chunk))
                .doOnComplete(() -> log.info("<<< [SSE] Stream complete"));
    }

    // ---- Record-based DTOs ----

    public record ChatRequest(String message) {}

    public record ChatResponse(String response) {}
}

