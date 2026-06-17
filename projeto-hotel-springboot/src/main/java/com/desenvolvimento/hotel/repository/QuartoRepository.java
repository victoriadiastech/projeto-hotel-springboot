package com.desenvolvimento.hotel.repository;

import com.desenvolvimento.hotel.model.Quarto;
import com.desenvolvimento.hotel.model.StatusQuarto;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface QuartoRepository extends JpaRepository<Quarto, Long> {
    long countByStatus(StatusQuarto status);

    long countByCategoriaId(Long categoriaId);

    List<Quarto> findByStatus(StatusQuarto status);
}
