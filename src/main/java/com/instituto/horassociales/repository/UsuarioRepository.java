package com.instituto.horassociales.repository;

import com.instituto.horassociales.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    Optional<Usuario> findByNie(String nie);
    boolean existsByNie(String nie);

    @Query("SELECT u FROM Usuario u WHERE u.rol = 'ESTUDIANTE' AND (" +
            "LOWER(u.nie) LIKE LOWER(CONCAT('%', :q, '%')) OR " +
            "LOWER(u.nombre) LIKE LOWER(CONCAT('%', :q, '%')) OR " +
            "LOWER(u.apellido) LIKE LOWER(CONCAT('%', :q, '%')) OR " +
            "LOWER(u.grado) LIKE LOWER(CONCAT('%', :q, '%')) OR " +
            "LOWER(u.seccion) LIKE LOWER(CONCAT('%', :q, '%')))")
    List<Usuario> buscarEstudiantes(@Param("q") String q);
}