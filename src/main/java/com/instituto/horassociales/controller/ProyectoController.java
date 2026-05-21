package com.instituto.horassociales.controller;

import com.instituto.horassociales.dto.InscripcionDTO;
import com.instituto.horassociales.dto.ProyectoDTO;
import com.instituto.horassociales.model.Proyecto;
import com.instituto.horassociales.service.ProyectoService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/proyectos")
public class ProyectoController {

    private final ProyectoService proyectoService;

    public ProyectoController(ProyectoService proyectoService) {
        this.proyectoService = proyectoService;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('COORDINADOR','ADMIN')")
    public ResponseEntity<ProyectoDTO> crear(@RequestBody Proyecto proyecto, Authentication auth) {
        String nie = auth.getName();
        ProyectoDTO dto = proyectoService.crearProyecto(proyecto, nie);
        return ResponseEntity.ok(dto);
    }

    @GetMapping
    public ResponseEntity<List<ProyectoDTO>> listar() {
        return ResponseEntity.ok(proyectoService.listarProyectos());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProyectoDTO> obtener(@PathVariable Long id) {
        return ResponseEntity.ok(proyectoService.obtenerProyecto(id));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('COORDINADOR','ADMIN')")
    public ResponseEntity<ProyectoDTO> editar(@PathVariable Long id, @RequestBody Proyecto proyecto) {
        return ResponseEntity.ok(proyectoService.editarProyecto(id, proyecto));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> eliminar(@PathVariable Long id) {
        proyectoService.eliminarProyecto(id);
        return ResponseEntity.ok(Map.of("mensaje", "Proyecto eliminado"));
    }

    @PostMapping("/{id}/inscribirse")
    @PreAuthorize("hasRole('ESTUDIANTE')")
    public ResponseEntity<InscripcionDTO> inscribirse(@PathVariable Long id, Authentication auth) {
        String nie = auth.getName();
        InscripcionDTO dto = proyectoService.inscribirEstudiante(id, nie);
        return ResponseEntity.ok(dto);
    }

    @GetMapping("/mis-inscripciones")
    @PreAuthorize("hasRole('ESTUDIANTE')")
    public ResponseEntity<List<InscripcionDTO>> misInscripciones(Authentication auth) {
        String nie = auth.getName();
        return ResponseEntity.ok(proyectoService.listarInscripcionesDeEstudiante(nie));
    }

    @GetMapping("/horas-totales")
    @PreAuthorize("hasRole('ESTUDIANTE')")
    public ResponseEntity<Map<String, Object>> horasTotales(Authentication auth) {
        double total = proyectoService.calcularHorasTotales(auth.getName());
        return ResponseEntity.ok(Map.of(
                "nie", auth.getName(),
                "horas_totales", total
        ));
    }
}