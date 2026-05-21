package com.instituto.horassociales.repository;

import com.instituto.horassociales.model.Inscripcion;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface InscripcionRepository extends JpaRepository<Inscripcion, Long> {
    List<Inscripcion> findByEstudianteId(Long estudianteId);
    Optional<Inscripcion> findByEstudianteIdAndProyectoId(Long estudianteId, Long proyectoId);
    long countByProyectoId(Long proyectoId);
}