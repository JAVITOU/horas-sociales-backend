package com.instituto.horassociales.repository;

import com.instituto.horassociales.model.CodigoQR;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface CodigoQRRepository extends JpaRepository<CodigoQR, Long> {
    Optional<CodigoQR> findByCodigoTokenAndActivoTrue(String codigoToken);
}