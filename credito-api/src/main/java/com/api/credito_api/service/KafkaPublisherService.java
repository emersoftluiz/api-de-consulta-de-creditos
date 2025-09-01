package com.api.credito_api.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import com.api.credito_api.model.AuditEvent;

@Service
public class KafkaPublisherService {

    @Value("${kafka.topic.auditoria}")
    private String auditoriaTopic;

    private final KafkaTemplate<String, String> kafkaTemplate;

    @Autowired
    public KafkaPublisherService(KafkaTemplate<String, String> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    /**
     * Publica um evento de auditoria no tópico do Kafka.
     * @param event O objeto AuditEvent a ser publicado.
     */
    public void publishEvent(AuditEvent event) {
        // Usa o método toJson para converter o objeto para JSON, garantindo que o tipo
        // da mensagem no KafkaTemplate (String) seja respeitado.
        kafkaTemplate.send(auditoriaTopic, event.toJson());
        System.out.println("Mensagem publicada no Kafka: " + event.toJson());
    }
}
