package com.desenvolvimento.hotel.repository;

import com.desenvolvimento.hotel.model.Reserva;
import com.desenvolvimento.hotel.model.StatusReserva;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;

public interface ReservaRepository extends JpaRepository<Reserva, Long> {
    long countByStatus(StatusReserva status);

    List<Reserva> findByStatus(StatusReserva status);

    List<Reserva> findByHospedeId(Long hospedeId);

    boolean existsByQuartoId(Long quartoId);

    boolean existsByQuartoIdAndStatusIn(Long quartoId, Collection<StatusReserva> status);

    @Query("""
            select case when count(r) > 0 then true else false end
            from Reserva r
            where r.quarto.id = :quartoId
              and (:reservaId is null or r.id <> :reservaId)
              and r.status in :statusAtivos
              and r.dataEntrada < :dataSaida
              and r.dataSaida > :dataEntrada
            """)
    boolean existeConflitoDePeriodo(
            @Param("quartoId") Long quartoId,
            @Param("reservaId") Long reservaId,
            @Param("dataEntrada") LocalDate dataEntrada,
            @Param("dataSaida") LocalDate dataSaida,
            @Param("statusAtivos") Collection<StatusReserva> statusAtivos
    );
}
