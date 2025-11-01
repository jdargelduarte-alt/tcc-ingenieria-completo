package com.arbitros.contabilidad_arbitros.repository;

import com.arbitros.contabilidad_arbitros.model.Arbitro;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository // Marca esta interfaz como un componente de repositorio de Spring
public interface ArbitroRepository extends JpaRepository<Arbitro, Long> {
    // Al extender JpaRepository<T, ID>, obtenemos métodos CRUD básicos (save, findById, findAll, delete, etc.)
    // para la entidad Arbitro (T) y su tipo de ID Long (ID), ¡sin necesidad de escribir código!

    // Podemos añadir métodos personalizados aquí si los necesitamos, por ejemplo:
    // Optional<Arbitro> findByEmail(String email);
    // List<Arbitro> findByCategoria(Integer categoria);
}