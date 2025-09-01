package com.api.credito_api.model;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * Representa um evento de auditoria a ser enviado para o Kafka.
 * Esta classe é um POJO (Plain Old Java Object) que será serializado em JSON.
 */
public class AuditEvent {
    private String message;
    private String source;

    public AuditEvent(String message, String source) {
        this.message = message;
        this.source = source;
    }

    public String getMessage() {
        return message;
    }

    public String getSource() {
        return source;
    }

    // Construtor padrão necessário para a serialização JSON
    public AuditEvent() {}

    /**
     * Converte o objeto AuditEvent para uma string JSON.
     * @return Uma representação JSON do evento.
     */
    public String toJson() {
        try {
            return new ObjectMapper().writeValueAsString(this);
        } catch (JsonProcessingException e) {
            // Em um ambiente de produção, este erro deveria ser tratado de forma mais robusta.
            return String.format("{\"error\": \"Falha ao serializar o evento\", \"details\": \"%s\"}", e.getMessage());
        }
    }
}