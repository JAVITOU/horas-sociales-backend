package com.instituto.horassociales.repository;

import com.instituto.horassociales.model.Proyecto;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ProyectoRepository extends JpaRepository<Proyecto, Long> {
    List<Proyecto> findByCoordinadorId(Long coordinadorId);
}