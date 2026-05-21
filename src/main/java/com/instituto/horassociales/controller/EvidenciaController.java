package com.instituto.horassociales.controller;

import com.instituto.horassociales.model.Evidencia;
import com.instituto.horassociales.service.EvidenciaService;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/evidencias")
public class EvidenciaController {

    private final EvidenciaService evidenciaService;

    public EvidenciaController(EvidenciaService evidenciaService) {
        this.evidenciaService = evidenciaService;
    }

    // Subir evidencia (solo ESTUDIANTE, controlado en SecurityConfig)
    @PostMapping("/subir")
    public ResponseEntity<?> subirEvidencia(@RequestParam("archivo") MultipartFile archivo,
                                            @RequestParam("proyectoId") Long proyectoId,
                                            @RequestParam(value = "descripcion", required = false) String descripcion,
                                            Authentication auth) {
        Evidencia evidencia = evidenciaService.subirEvidencia(archivo, proyectoId, descripcion, auth.getName());
        return ResponseEntity.ok(Map.of(
                "mensaje", "Evidencia subida exitosamente",
                "id", evidencia.getId(),
                "url_imagen", evidencia.getUrlImagen()
        ));
    }

    // Listar evidencias del estudiante autenticado
    @GetMapping("/mis-evidencias")
    @PreAuthorize("hasRole('ESTUDIANTE')")
    public ResponseEntity<List<Evidencia>> misEvidencias(Authentication auth) {
        return ResponseEntity.ok(evidenciaService.listarMisEvidencias(auth.getName()));
    }

    // Obtener imagen (acceso controlado en servicio)
    @GetMapping("/imagen/{id}")
    public ResponseEntity<Resource> obtenerImagen(@PathVariable Long id, Authentication auth) {
        boolean isAdmin = auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        Resource recurso = evidenciaService.obtenerImagen(id, auth.getName(), isAdmin);
        return ResponseEntity.ok()
                .contentType(MediaType.IMAGE_JPEG)
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"evidencia.jpg\"")
                .body(recurso);
    }

    // Eliminar evidencia (solo ADMIN)
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> eliminarEvidencia(@PathVariable Long id) {
        evidenciaService.eliminarEvidencia(id);
        return ResponseEntity.ok(Map.of("mensaje", "Evidencia eliminada"));
    }
}