package com.api.credito_api.service;

import com.api.credito_api.model.Credito;
import com.api.credito_api.repository.CreditoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CreditoServiceTest {

    private CreditoRepository creditoRepository;
    private CreditoService creditoService;

    @BeforeEach
    void setUp() {
        creditoRepository = mock(CreditoRepository.class);
        creditoService = new CreditoService(creditoRepository);
    }

    @Test
    void deveRetornarListaDeCreditosQuandoNumeroNfseExistir() {
        // Arrange
        String numeroNfse = "7891011";
        Credito credito1 = new Credito("123456", numeroNfse, LocalDate.of(2024, 2, 25),
                new BigDecimal("1500.75"), "ISSQN", true,
                new BigDecimal("5.0"), new BigDecimal("30000.00"),
                new BigDecimal("5000.00"), new BigDecimal("25000.00"));

        when(creditoRepository.findByNumeroNfse(numeroNfse))
                .thenReturn(Arrays.asList(credito1));

        // Act
        List<Credito> resultado = creditoService.buscarPorNumeroNfse(numeroNfse);

        // Assert
        assertNotNull(resultado);
        assertEquals(1, resultado.size());
        assertEquals("123456", resultado.get(0).getNumeroCredito());

        verify(creditoRepository, times(1)).findByNumeroNfse(numeroNfse);
    }

    @Test
    void deveRetornarCreditoQuandoNumeroCreditoExistir() {
        // Arrange
        String numeroCredito = "123456";
        Credito credito = new Credito(numeroCredito, "7891011", LocalDate.of(2024, 2, 25),
                new BigDecimal("1500.75"), "ISSQN", true,
                new BigDecimal("5.0"), new BigDecimal("30000.00"),
                new BigDecimal("5000.00"), new BigDecimal("25000.00"));

        when(creditoRepository.findByNumeroCredito(numeroCredito))
                .thenReturn(Optional.of(credito));

        // Act
        Optional<Credito> resultado = creditoService.buscarPorNumeroCredito(numeroCredito);

        // Assert
        assertTrue(resultado.isPresent());
        assertEquals(numeroCredito, resultado.get().getNumeroCredito());

        verify(creditoRepository, times(1)).findByNumeroCredito(numeroCredito);
    }

    @Test
    void deveRetornarVazioQuandoNumeroCreditoNaoExistir() {
        // Arrange
        String numeroCreditoInexistente = "999999";
        when(creditoRepository.findByNumeroCredito(numeroCreditoInexistente))
                .thenReturn(Optional.empty());

        // Act
        Optional<Credito> resultado = creditoService.buscarPorNumeroCredito(numeroCreditoInexistente);

        // Assert
        assertFalse(resultado.isPresent());

        verify(creditoRepository, times(1)).findByNumeroCredito(numeroCreditoInexistente);
    }
}
