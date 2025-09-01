package com.api.credito_api.controller;

import com.api.credito_api.model.Credito;
import com.api.credito_api.service.CreditoService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(CreditoController.class)
class CreditoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean // ✅ Mocka o service em vez de usar bean real (que requer o repository)
    private CreditoService creditoService;

    @Test
    void deveRetornarListaDeCreditosDTOPorNumeroNfse() throws Exception {
        String numeroNfse = "7891011";
        Credito credito = new Credito("123456", numeroNfse, LocalDate.of(2024, 2, 25),
                new BigDecimal("1500.75"), "ISSQN", true,
                new BigDecimal("5.0"), new BigDecimal("30000.00"),
                new BigDecimal("5000.00"), new BigDecimal("25000.00"));

        when(creditoService.buscarPorNumeroNfse(numeroNfse)).thenReturn(List.of(credito));

        mockMvc.perform(get("/api/creditos/{numeroNfse}", numeroNfse)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].numeroCredito").value("123456"))
                .andExpect(jsonPath("$[0].numeroNfse").value(numeroNfse));
    }

    @Test
    void deveRetornarNotFoundQuandoListaPorNfseVazia() throws Exception {
        when(creditoService.buscarPorNumeroNfse("0000000")).thenReturn(List.of());

        mockMvc.perform(get("/api/creditos/{numeroNfse}", "0000000")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }

    @Test
    void deveRetornarCreditoDTOPorNumeroCredito() throws Exception {
        String numeroCredito = "123456";
        Credito credito = new Credito(numeroCredito, "7891011", LocalDate.of(2024, 2, 25),
                new BigDecimal("1500.75"), "ISSQN", true,
                new BigDecimal("5.0"), new BigDecimal("30000.00"),
                new BigDecimal("5000.00"), new BigDecimal("25000.00"));

        when(creditoService.buscarPorNumeroCredito(numeroCredito)).thenReturn(Optional.of(credito));

        mockMvc.perform(get("/api/creditos/credito/{numeroCredito}", numeroCredito)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.numeroCredito").value(numeroCredito));
    }

    @Test
    void deveRetornarNotFoundQuandoCreditoNaoExistir() throws Exception {
        when(creditoService.buscarPorNumeroCredito("999999")).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/creditos/credito/999999")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }
}