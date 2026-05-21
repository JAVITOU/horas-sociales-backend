package com.instituto.horassociales.repository;

import com.instituto.horassociales.model.Evidencia;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface EvidenciaRepository extends JpaRepository<Evidencia, Long> {
    List<Evidencia> findByEstudianteIdOrderByFechaSubidaDesc(Long estudianteId);
    List<Evidencia> findByEstudianteIdAndProyectoId(Long estudianteId, Long proyectoId);
}
