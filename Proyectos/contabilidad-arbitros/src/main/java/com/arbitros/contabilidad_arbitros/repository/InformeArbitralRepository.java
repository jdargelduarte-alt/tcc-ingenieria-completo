package com.arbitros.contabilidad_arbitros.repository;

import com.arbitros.contabilidad_arbitros.model.InformeArbitral;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface InformeArbitralRepository extends JpaRepository<InformeArbitral, Long> {
    // También podemos añadir métodos personalizados si es necesario, ej:
    // Optional<InformeArbitral> findByPartidoId(Long partidoId);
}
