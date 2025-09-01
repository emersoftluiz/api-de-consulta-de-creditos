package com.api.credito_api.controller;

import com.api.credito_api.model.Credito;
import com.api.credito_api.repository.CreditoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test") // garante usar application-test.yml
public class CreditoControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CreditoRepository creditoRepository;

    @BeforeEach
    public void setup() {
        creditoRepository.deleteAll();

        // Inserir dados de teste
        Credito credito = new Credito();
        credito.setNumeroCredito("CRED123");
        credito.setNumeroNfse("NFSE456");
        credito.setDataConstituicao(LocalDate.now());
        credito.setValorIssqn(new BigDecimal("100.00"));
        credito.setTipoCredito("TIPO1");
        credito.setSimplesNacional(true);
        credito.setAliquota(new BigDecimal("5.0"));
        credito.setValorFaturado(new BigDecimal("200.00"));
        credito.setValorDeducao(new BigDecimal("50.00"));
        credito.setBaseCalculo(new BigDecimal("150.00"));

        creditoRepository.save(credito);
    }

    @Test
    public void testListarPorNfse() throws Exception {
        mockMvc.perform(get("/api/creditos/NFSE456")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].numeroCredito").value("CRED123"))
                .andExpect(jsonPath("$[0].numeroNfse").value("NFSE456"));
    }

    @Test
    public void testBuscarPorNumeroCredito() throws Exception {
        mockMvc.perform(get("/api/creditos/credito/CRED123")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.numeroCredito").value("CRED123"))
                .andExpect(jsonPath("$.numeroNfse").value("NFSE456"));
    }

    @Test
    public void testBuscarPorNumeroCredito_NotFound() throws Exception {
        mockMvc.perform(get("/api/creditos/credito/NAO_EXISTE")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());
    }
}