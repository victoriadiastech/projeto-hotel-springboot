package com.desenvolvimento.hotel.repository;

import com.desenvolvimento.hotel.model.FormaPagamento;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface FormaPagamentoRepository extends JpaRepository<FormaPagamento, Long> {
    Optional<FormaPagamento> findByNome(String nome);
}
