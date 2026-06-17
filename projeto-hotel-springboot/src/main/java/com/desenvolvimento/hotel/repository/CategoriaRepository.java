package com.desenvolvimento.hotel.repository;

import com.desenvolvimento.hotel.model.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoriaRepository extends JpaRepository<Categoria, Long> {
}
