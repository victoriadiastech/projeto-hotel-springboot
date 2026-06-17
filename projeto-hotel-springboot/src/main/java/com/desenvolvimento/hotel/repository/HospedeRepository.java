package com.desenvolvimento.hotel.repository;

import com.desenvolvimento.hotel.model.Hospede;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface HospedeRepository extends JpaRepository<Hospede, Long> {
    long countByAtivoTrue();

    List<Hospede> findAllByOrderByIdDesc();

    List<Hospede> findByNomeContainingIgnoreCaseOrSobrenomeContainingIgnoreCaseOrEmailContainingIgnoreCaseOrderByIdDesc(
            String nome,
            String sobrenome,
            String email
    );
}
