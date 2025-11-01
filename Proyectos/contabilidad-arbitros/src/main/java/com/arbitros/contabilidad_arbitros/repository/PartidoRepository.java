package com.arbitros.contabilidad_arbitros.repository;

import com.arbitros.contabilidad_arbitros.model.Partido;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface PartidoRepository extends JpaRepository<Partido, Long> {
    // Spring Data JPA puede generar consultas automáticamente a partir de los nombres de los métodos.
    // Este método buscará todos los partidos dirigidos por un árbitro con un ID específico.
    List<Partido> findByArbitroId(Long arbitroId);

    // Este método buscará partidos dirigidos por un árbitro en un rango de fechas.
    List<Partido> findByArbitroIdAndFechaBetween(Long arbitroId, LocalDate startDate, LocalDate endDate);
}