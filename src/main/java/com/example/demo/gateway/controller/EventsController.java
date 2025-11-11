package com.example.demo.gateway.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/events")
public class EventsController {

    private final WebClient webClient;

    public EventsController(@Value("${events.service.url:http://localhost:3002}") String eventsServiceUrl) {
        this.webClient = WebClient.builder()
                .baseUrl(eventsServiceUrl)
                .build();
    }

    /**
     * Criar um novo evento - Proxy para o events-service Node.js
     * POST /events
     *
     * Header opcional:
     * Authorization: Bearer <token>
     *
     * Body esperado:
     * {
     *   "nome": "Workshop de Spring Boot",
     *   "descricao": "Aprenda Spring Boot na prática",
     *   "data": "2025-12-15T14:00:00.000Z",
     *   "local": "Auditório Principal",
     *   "vagas": 50
     * }
     */
    @PostMapping
    public Mono<ResponseEntity<Object>> createEvent(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @RequestBody EventRequest eventRequest) {

        WebClient.RequestHeadersSpec<?> request = webClient.post()
                .uri("/events")
                .bodyValue(eventRequest);

        if (authHeader != null && !authHeader.trim().isEmpty()) {
            request = request.header("Authorization", authHeader);
        }

        return request.retrieve()
                .toEntity(Object.class)
                .onErrorResume(WebClientResponseException.class, ex ->
                        Mono.just(ResponseEntity
                                .status(ex.getStatusCode())
                                .body(ex.getResponseBodyAsString()))
                )
                .onErrorResume(Exception.class, ex ->
                        Mono.just(ResponseEntity
                                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                                .body(new ErrorResponse("Erro ao comunicar com o serviço de eventos")))
                );
    }

    /**
     * Listar todos os eventos - Proxy para o events-service Node.js
     * GET /events
     *
     * Retorna array de eventos
     */
    @GetMapping
    public Mono<ResponseEntity<Object>> getEvents(
            @RequestHeader(value = "Authorization", required = false) String authHeader) {

        WebClient.RequestHeadersSpec<?> request = webClient.get()
                .uri("/events");

        if (authHeader != null && !authHeader.trim().isEmpty()) {
            request = request.header("Authorization", authHeader);
        }

        return request.retrieve()
                .toEntity(Object.class)
                .onErrorResume(WebClientResponseException.class, ex ->
                        Mono.just(ResponseEntity
                                .status(ex.getStatusCode())
                                .body(ex.getResponseBodyAsString()))
                )
                .onErrorResume(Exception.class, ex ->
                        Mono.just(ResponseEntity
                                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                                .body(new ErrorResponse("Erro ao comunicar com o serviço de eventos")))
                );
    }

    /**
     * Buscar evento por ID - Proxy para o events-service Node.js
     * GET /events/{id}
     *
     * Retorna:
     * {
     *   "_id": "507f1f77bcf86cd799439011",
     *   "nome": "Workshop de Spring Boot",
     *   "descricao": "...",
     *   "data": "2025-12-15T14:00:00.000Z",
     *   "local": "Auditório Principal",
     *   "vagas": 50
     * }
     */
    @GetMapping("/{id}")
    public Mono<ResponseEntity<Object>> getEventById(
            @PathVariable String id,
            @RequestHeader(value = "Authorization", required = false) String authHeader) {

        WebClient.RequestHeadersSpec<?> request = webClient.get()
                .uri("/events/" + id);

        if (authHeader != null && !authHeader.trim().isEmpty()) {
            request = request.header("Authorization", authHeader);
        }

        return request.retrieve()
                .toEntity(Object.class)
                .onErrorResume(WebClientResponseException.NotFound.class, ex ->
                        Mono.just(ResponseEntity
                                .status(HttpStatus.NOT_FOUND)
                                .body(new ErrorResponse("Evento não encontrado")))
                )
                .onErrorResume(WebClientResponseException.class, ex ->
                        Mono.just(ResponseEntity
                                .status(ex.getStatusCode())
                                .body(ex.getResponseBodyAsString()))
                )
                .onErrorResume(Exception.class, ex ->
                        Mono.just(ResponseEntity
                                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                                .body(new ErrorResponse("Erro ao comunicar com o serviço de eventos")))
                );
    }

    /**
     * Atualizar um evento - Proxy para o events-service Node.js
     * PUT /events/{id}
     *
     * Header opcional:
     * Authorization: Bearer <token>
     *
     * Body esperado (campos opcionais):
     * {
     *   "nome": "Workshop de Spring Boot - Atualizado",
     *   "vagas": 60
     * }
     */
    @PutMapping("/{id}")
    public Mono<ResponseEntity<Object>> updateEvent(
            @PathVariable String id,
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @RequestBody EventRequest eventRequest) {

        WebClient.RequestHeadersSpec<?> request = webClient.put()
                .uri("/events/" + id)
                .bodyValue(eventRequest);

        if (authHeader != null && !authHeader.trim().isEmpty()) {
            request = request.header("Authorization", authHeader);
        }

        return request.retrieve()
                .toEntity(Object.class)
                .onErrorResume(WebClientResponseException.NotFound.class, ex ->
                        Mono.just(ResponseEntity
                                .status(HttpStatus.NOT_FOUND)
                                .body(new ErrorResponse("Evento não encontrado")))
                )
                .onErrorResume(WebClientResponseException.class, ex ->
                        Mono.just(ResponseEntity
                                .status(ex.getStatusCode())
                                .body(ex.getResponseBodyAsString()))
                )
                .onErrorResume(Exception.class, ex ->
                        Mono.just(ResponseEntity
                                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                                .body(new ErrorResponse("Erro ao comunicar com o serviço de eventos")))
                );
    }

    /**
     * Deletar um evento - Proxy para o events-service Node.js
     * DELETE /events/{id}
     *
     * Header opcional:
     * Authorization: Bearer <token>
     *
     * Retorna 204 No Content em caso de sucesso
     */
    @DeleteMapping("/{id}")
    public Mono<ResponseEntity<Object>> deleteEvent(
            @PathVariable String id,
            @RequestHeader(value = "Authorization", required = false) String authHeader) {

        WebClient.RequestHeadersSpec<?> request = webClient.delete()
                .uri("/events/" + id);

        if (authHeader != null && !authHeader.trim().isEmpty()) {
            request = request.header("Authorization", authHeader);
        }

        return request.retrieve()
                .toBodilessEntity()
                .map(response -> ResponseEntity.status(HttpStatus.NO_CONTENT).build())
                .onErrorResume(WebClientResponseException.NotFound.class, ex ->
                        Mono.just(ResponseEntity
                                .status(HttpStatus.NOT_FOUND)
                                .body(new ErrorResponse("Evento não encontrado")))
                )
                .onErrorResume(WebClientResponseException.class, ex ->
                        Mono.just(ResponseEntity
                                .status(ex.getStatusCode())
                                .body(ex.getResponseBodyAsString()))
                )
                .onErrorResume(Exception.class, ex ->
                        Mono.just(ResponseEntity
                                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                                .body(new ErrorResponse("Erro ao comunicar com o serviço de eventos")))
                );
    }

    // DTOs
    public record EventRequest(
            String nome,
            String descricao,
            String data,
            String local,
            Integer vagas
    ) {}

    public record ErrorResponse(String message) {}
}