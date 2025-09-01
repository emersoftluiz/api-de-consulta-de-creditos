package com.api.credito_api.controller;

import com.api.credito_api.dto.CreditoResponseDTO;
import com.api.credito_api.model.Credito;
import com.api.credito_api.service.CreditoService;
import com.api.credito_api.service.KafkaPublisherService;
import com.api.credito_api.model.AuditEvent;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/creditos")
public class CreditoController {

    @Autowired
    private CreditoService service;

    // Injeta o serviço de publicação no Kafka
    @Autowired
    private KafkaPublisherService kafkaPublisherService;

    // Método conversor Credito -> CreditoResponseDTO
    private CreditoResponseDTO toDto(Credito credito) {
        return new CreditoResponseDTO(
                credito.getNumeroCredito(),
                credito.getNumeroNfse(),
                credito.getDataConstituicao(),
                credito.getValorIssqn(),
                credito.getTipoCredito(),
                credito.isSimplesNacional(),
                credito.getAliquota(),
                credito.getValorFaturado(),
                credito.getValorDeducao(),
                credito.getBaseCalculo()
        );
    }

    // GET /api/creditos/{numeroNfse}
    @Operation(summary = "Listar créditos pelo número da NFSE", description = "Retorna uma lista de créditos associados a um número de NFSE.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lista de créditos retornada com sucesso"),
            @ApiResponse(responseCode = "404", description = "Nenhum crédito encontrado para o número NFSE informado")
    })
    @GetMapping("/{numeroNfse}")
    public ResponseEntity<List<CreditoResponseDTO>> listarPorNfse(
            @Parameter(description = "Número da NFSE para busca") @PathVariable String numeroNfse) {
        List<Credito> creditos = service.buscarPorNumeroNfse(numeroNfse);

        if (creditos.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        // Publica um evento de auditoria no Kafka
        AuditEvent event = new AuditEvent("Consulta de NF-e realizada para o número: " + numeroNfse, "Consulta NFSE");
        kafkaPublisherService.publishEvent(event);

        List<CreditoResponseDTO> dtos = creditos.stream()
                .map(this::toDto)
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtos);
    }

    // GET /api/creditos/credito/{numeroCredito}
    @Operation(summary = "Buscar crédito pelo número do crédito", description = "Retorna os detalhes de um crédito pelo seu número.")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Crédito encontrado com sucesso"),
            @ApiResponse(responseCode = "404", description = "Crédito não encontrado para o número informado")
    })
    @GetMapping("/credito/{numeroCredito}")
    public ResponseEntity<CreditoResponseDTO> buscarPorNumeroCredito(
            @Parameter(description = "Número do crédito para busca") @PathVariable String numeroCredito) {
        Optional<Credito> creditoOptional = service.buscarPorNumeroCredito(numeroCredito);

        if (creditoOptional.isPresent()) {
            // Publica um evento de auditoria no Kafka
            AuditEvent event = new AuditEvent("Consulta de Crédito realizada para o número: " + numeroCredito, "Consulta Crédito");
            kafkaPublisherService.publishEvent(event);
            CreditoResponseDTO dto = toDto(creditoOptional.get());
            return ResponseEntity.ok(dto);
        }

        return ResponseEntity.notFound().build();
    }
}