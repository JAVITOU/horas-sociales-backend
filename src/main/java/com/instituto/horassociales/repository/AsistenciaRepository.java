package com.instituto.horassociales.repository;

import com.instituto.horassociales.model.Asistencia;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;
import java.util.Optional;

public interface AsistenciaRepository extends JpaRepository<Asistencia, Long> {
    List<Asistencia> findByEstudianteIdAndProyectoId(Long estudianteId, Long proyectoId);

    // Buscar la asistencia más reciente sin hora de salida (abierta)
    @Query("SELECT a FROM Asistencia a WHERE a.estudiante.id = :estudianteId AND a.proyecto.id = :proyectoId AND a.horaSalida IS NULL ORDER BY a.horaEntrada DESC LIMIT 1")
    Optional<Asistencia> findOpenAttendance(Long estudianteId, Long proyectoId);

    List<Asistencia> findByProyectoId(Long proyectoId);
}