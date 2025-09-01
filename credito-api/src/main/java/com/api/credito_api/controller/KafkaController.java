package com.api.credito_api.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.api.credito_api.model.AuditEvent;
import com.api.credito_api.service.KafkaPublisherService;

/**
 * Controller para testar a funcionalidade de mensageria com o Kafka.
 */
@RestController
@RequestMapping("/kafka")
public class KafkaController {

    private final KafkaPublisherService kafkaPublisherService;

    @Autowired
    public KafkaController(KafkaPublisherService kafkaPublisherService) {
        this.kafkaPublisherService = kafkaPublisherService;
    }

    /**
     * Endpoint para publicar uma mensagem de auditoria no Kafka.
     * Retorna "Mensagem publicada com sucesso!" se a operação for bem-sucedida.
     */
    @GetMapping("/publish")
    public ResponseEntity<String> publishMessage() {
        AuditEvent event = new AuditEvent("Mensagem de teste publicada do endpoint /kafka/publish", "API de crédito");
        kafkaPublisherService.publishEvent(event);
        return ResponseEntity.ok("Mensagem publicada com sucesso!");
    }
}