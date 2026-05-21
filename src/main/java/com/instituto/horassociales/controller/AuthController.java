package com.instituto.horassociales.controller;

import com.instituto.horassociales.model.Usuario;
import com.instituto.horassociales.repository.UsuarioRepository;
import com.instituto.horassociales.security.jwt.JwtUtil;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthenticationManager authManager;
    private final JwtUtil jwtUtil;
    private final UsuarioRepository usuarioRepo;
    private final PasswordEncoder passwordEncoder;

    public AuthController(AuthenticationManager authManager, JwtUtil jwtUtil,
                          UsuarioRepository usuarioRepo, PasswordEncoder passwordEncoder) {
        this.authManager = authManager;
        this.jwtUtil = jwtUtil;
        this.usuarioRepo = usuarioRepo;
        this.passwordEncoder = passwordEncoder;
    }

    // Registro de usuario (principalmente estudiantes)
    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody Usuario usuario) {
        // Validar campos obligatorios
        if (usuario.getNie() == null || usuario.getNie().isBlank() ||
                usuario.getNombre() == null || usuario.getNombre().isBlank() ||
                usuario.getApellido() == null || usuario.getApellido().isBlank() ||
                usuario.getPassword() == null || usuario.getPassword().isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "NIE, nombre, apellido y contraseña son obligatorios"));
        }

        // Verificar si el NIE ya existe
        if (usuarioRepo.existsByNie(usuario.getNie())) {
            return ResponseEntity.badRequest().body(Map.of("error", "El NIE ya está registrado"));
        }

        // Asignar valores por defecto si no vienen en la petición
        if (usuario.getRol() == null) {
            usuario.setRol(Usuario.Rol.ESTUDIANTE);
        }
        if (usuario.getActivo() == null) {
            usuario.setActivo(true);
        }

        // Encriptar la contraseña
        usuario.setPassword(passwordEncoder.encode(usuario.getPassword()));

        // Guardar usuario
        usuarioRepo.save(usuario);

        return ResponseEntity.ok(Map.of(
                "mensaje", "Usuario registrado exitosamente",
                "nie", usuario.getNie(),
                "rol", usuario.getRol().name()
        ));
    }

    // Login
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        if (request.getNie() == null || request.getNie().isBlank() ||
                request.getPassword() == null || request.getPassword().isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "NIE y contraseña son obligatorios"));
        }

        try {
            Authentication auth = authManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getNie(), request.getPassword())
            );

            String rol = auth.getAuthorities().iterator().next().getAuthority().replace("ROLE_", "");
            String token = jwtUtil.generateToken(request.getNie(), rol);

            return ResponseEntity.ok(Map.of(
                    "token", token,
                    "nie", request.getNie(),
                    "rol", rol
            ));

        } catch (BadCredentialsException e) {
            return ResponseEntity.status(401).body(Map.of("error", "Credenciales inválidas"));
        }
    }

    // Endpoint temporal para generar hash BCrypt (ELIMINAR EN PRODUCCIÓN)
    @GetMapping("/hash/{pass}")
    public String generarHash(@PathVariable String pass) {
        return passwordEncoder.encode(pass);
    }

    // Clase interna para la petición de login
    static class LoginRequest {
        private String nie;
        private String password;

        public String getNie() { return nie; }
        public void setNie(String nie) { this.nie = nie; }
        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
    }
}