package com.example.demo.gateway.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;

@RestController
public class AuthController {

    private final WebClient webClient;

    public AuthController(@Value("${auth.service.url:http://localhost:3001}") String authServiceUrl) {
        this.webClient = WebClient.builder()
                .baseUrl(authServiceUrl)
                .build();
    }

    /**
     * Rota de login - Proxy para o auth-service Node.js
     * POST /auth/login
     *
     * Body esperado:
     * {
     *   "email": "joao@dsm.com",
     *   "senha": "123456"
     * }
     *
     * Retorna:
     * {
     *   "message": "Login bem-sucedido!",
     *   "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
     * }
     */
    @PostMapping("/auth/login")
    public Mono<ResponseEntity<Object>> login(@RequestBody LoginRequest loginRequest) {
        return webClient.post()
                .uri("/auth/login")
                .bodyValue(loginRequest)
                .retrieve()
                .toEntity(Object.class)
                .onErrorResume(WebClientResponseException.class, ex ->
                        Mono.just(ResponseEntity
                                .status(ex.getStatusCode())
                                .body(ex.getResponseBodyAsString()))
                )
                .onErrorResume(Exception.class, ex ->
                        Mono.just(ResponseEntity
                                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                                .body(new ErrorResponse("Erro ao comunicar com o serviço de autenticação")))
                );
    }

    /**
     * Rota de registro - Proxy para o auth-service Node.js
     * POST /auth/register
     *
     * Body esperado:
     * {
     *   "nome": "João Silva",
     *   "email": "joao@dsm.com",
     *   "senha": "123456"
     * }
     *
     * Retorna:
     * {
     *   "success": true,
     *   "message": "Usuário registrado com sucesso",
     *   "data": { ... }
     * }
     */
    @PostMapping("/auth/register")
    public Mono<ResponseEntity<Object>> register(@RequestBody RegisterRequest registerRequest) {
        return webClient.post()
                .uri("/auth/register")
                .bodyValue(registerRequest)
                .retrieve()
                .toEntity(Object.class)
                .onErrorResume(WebClientResponseException.class, ex ->
                        Mono.just(ResponseEntity
                                .status(ex.getStatusCode())
                                .body(ex.getResponseBodyAsString()))
                )
                .onErrorResume(Exception.class, ex ->
                        Mono.just(ResponseEntity
                                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                                .body(new ErrorResponse("Erro ao comunicar com o serviço de autenticação")))
                );
    }

    /**
     * Rota para obter perfil do usuário autenticado - Proxy para o auth-service Node.js
     * GET /users/me
     *
     * Header obrigatório:
     * Authorization: Bearer <token>
     *
     * Retorna:
     * {
     *   "success": true,
     *   "data": {
     *     "id": "507f1f77bcf86cd799439011",
     *     "nome": "João Silva",
     *     "email": "joao@dsm.com",
     *     "createdAt": "2025-10-21T10:30:00.000Z"
     *   }
     * }
     */
    @GetMapping("/users/me")
    public Mono<ResponseEntity<Object>> getCurrentUser(
            @RequestHeader(value = "Authorization", required = false) String authHeader) {

        if (authHeader == null || authHeader.trim().isEmpty()) {
            return Mono.just(ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body(new ErrorResponse("Token de autorização não fornecido")));
        }

        return webClient.get()
                .uri("/users/me")
                .header("Authorization", authHeader)
                .retrieve()
                .toEntity(Object.class)
                .onErrorResume(WebClientResponseException.Unauthorized.class, ex ->
                        Mono.just(ResponseEntity
                                .status(HttpStatus.UNAUTHORIZED)
                                .body(new ErrorResponse("Token inválido ou expirado")))
                )
                .onErrorResume(WebClientResponseException.class, ex ->
                        Mono.just(ResponseEntity
                                .status(ex.getStatusCode())
                                .body(ex.getResponseBodyAsString()))
                )
                .onErrorResume(Exception.class, ex ->
                        Mono.just(ResponseEntity
                                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                                .body(new ErrorResponse("Erro ao comunicar com o serviço de autenticação")))
                );
    }

    /**
     * Rota para atualizar perfil do usuário autenticado - Proxy para o auth-service Node.js
     * PUT /users/me
     *
     * Header obrigatório:
     * Authorization: Bearer <token>
     *
     * Body esperado:
     * {
     *   "nome": "João Silva Santos"
     * }
     *
     * Retorna:
     * {
     *   "success": true,
     *   "message": "Perfil atualizado com sucesso",
     *   "data": { ... }
     * }
     */
    @PutMapping("/users/me")
    public Mono<ResponseEntity<Object>> updateCurrentUser(
            @RequestHeader(value = "Authorization", required = false) String authHeader,
            @RequestBody UpdateUserRequest updateRequest) {

        if (authHeader == null || authHeader.trim().isEmpty()) {
            return Mono.just(ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body(new ErrorResponse("Token de autorização não fornecido")));
        }

        return webClient.put()
                .uri("/users/me")
                .header("Authorization", authHeader)
                .bodyValue(updateRequest)
                .retrieve()
                .toEntity(Object.class)
                .onErrorResume(WebClientResponseException.Unauthorized.class, ex ->
                        Mono.just(ResponseEntity
                                .status(HttpStatus.UNAUTHORIZED)
                                .body(new ErrorResponse("Token inválido ou expirado")))
                )
                .onErrorResume(WebClientResponseException.class, ex ->
                        Mono.just(ResponseEntity
                                .status(ex.getStatusCode())
                                .body(ex.getResponseBodyAsString()))
                )
                .onErrorResume(Exception.class, ex ->
                        Mono.just(ResponseEntity
                                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                                .body(new ErrorResponse("Erro ao comunicar com o serviço de autenticação")))
                );
    }

    public record LoginRequest(String email, String senha) {}

    public record RegisterRequest(String nome, String email, String senha) {}

    public record UpdateUserRequest(String nome) {}

    public record ErrorResponse(String message) {}
}