package com.instituto.horassociales.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
public class InscripcionDTO {
    private Long id;
    private Long estudianteId;
    private String estudianteNie;
    private Long proyectoId;
    private String proyectoNombre;
    private LocalDateTime fechaInscripcion;
    private Double horasAcumuladas;
}