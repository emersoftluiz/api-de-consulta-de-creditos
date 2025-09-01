package com.api.credito_api.service;

import com.api.credito_api.model.Credito;
import com.api.credito_api.repository.CreditoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class CreditoService {

    @Autowired
    private CreditoRepository repository;

    public CreditoService(CreditoRepository repository) {
        this.repository = repository;
    }

    public List<Credito> buscarPorNumeroNfse(String numeroNfse) {
        return repository.findByNumeroNfse(numeroNfse);
    }

    public Optional<Credito> buscarPorNumeroCredito(String numeroCredito) {
        return repository.findByNumeroCredito(numeroCredito);
    }
}