package com.instituto.horassociales.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import java.time.LocalDate;

@Data
@AllArgsConstructor
public class ProyectoDTO {
    private Long id;
    private String nombre;
    private String descripcion;
    private Integer cupos;
    private LocalDate fechaInicio;
    private LocalDate fechaFin;
    private Long coordinadorId;
    private String coordinadorNombre;
    private long inscritos;
}