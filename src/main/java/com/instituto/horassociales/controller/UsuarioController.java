package com.instituto.horassociales.controller;

import com.instituto.horassociales.model.Usuario;
import com.instituto.horassociales.service.UsuarioService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    private final UsuarioService usuarioService;

    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping("/buscar")
    @PreAuthorize("hasAnyRole('COORDINADOR','ADMIN')")
    public ResponseEntity<List<Usuario>> buscar(@RequestParam String q) {
        return ResponseEntity.ok(usuarioService.buscarEstudiantes(q));
    }
}