package com.kns.aiagent.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.http.MediaType;
import org.springframework.http.codec.ServerSentEvent;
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
        long start = System.currentTimeMillis();
        String response = chatClient.prompt()
                .user(message)
                .call()
                .content();
        log.info("<<< Full response ready in {} ms", System.currentTimeMillis() - start);
        return response;
    }

    /**
     * Chat endpoint accepting a JSON body (collects full streamed response, logs every chunk).
     * POST /api/chat
     * Body: { "message": "Hello" }
     */
    @PostMapping
    public ChatResponse chatPost(@RequestBody ChatRequest request) {
        log.info(">>> User message: {}", request.message());
        long start = System.currentTimeMillis();
        String response = chatClient.prompt()
                .user(request.message())
                .call()
                .content();
        log.info("<<< Full response ready in {} ms", System.currentTimeMillis() - start);
        return new ChatResponse(response);
    }

    /**
     * Server-Sent Events streaming endpoint — pushes each token to the client in real time.
     * GET /api/chat/stream?message=Hello
     */
    @GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<ServerSentEvent<StreamChunk>> stream(@RequestParam(required = false, defaultValue = "Hello") String message) {
        log.info(">>> [SSE] User message: {}", message);
        long start = System.currentTimeMillis();
        Flux<ServerSentEvent<StreamChunk>> chunks = chatClient.prompt()
                .user(message)
                .stream()
                .content()
                .map(chunk -> ServerSentEvent.builder(new StreamChunk(chunk)).build());

        // Send an explicit completion event so the browser can finalize cleanly.
        return chunks.concatWith(Flux.just(
                ServerSentEvent.<StreamChunk>builder()
                        .event("complete")
                        .data(new StreamChunk(""))
                        .build()
        )).doOnComplete(() -> log.info("<<< [SSE] Stream complete in {} ms", System.currentTimeMillis() - start));
    }

    // ---- Record-based DTOs ----

    public record ChatRequest(String message) {}

    public record ChatResponse(String response) {}

    public record StreamChunk(String chunk) {}
}

