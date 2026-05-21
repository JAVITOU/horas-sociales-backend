package com.instituto.horassociales.controller;

import com.instituto.horassociales.model.Asistencia;
import com.instituto.horassociales.model.CodigoQR;
import com.instituto.horassociales.service.AsistenciaService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Map;

@RestController
@RequestMapping("/api/asistencia")
public class AsistenciaController {

    private final AsistenciaService asistenciaService;

    public AsistenciaController(AsistenciaService asistenciaService) {
        this.asistenciaService = asistenciaService;
    }

    /**
     * Generar un código QR de entrada o salida.
     * Solo COORDINADOR o ADMIN.
     */
    @PostMapping("/generar-qr")
    @PreAuthorize("hasAnyRole('COORDINADOR','ADMIN')")
    public ResponseEntity<?> generarQR(@RequestBody QRRequest request, Authentication auth) {
        CodigoQR qr = asistenciaService.generarQR(
                request.getProyectoId(),
                request.getTipo(),
                request.getDuracionMinutos(),
                auth.getName()
        );
        return ResponseEntity.ok(Map.of(
                "token", qr.getCodigoToken(),
                "tipo", qr.getTipo().name(),
                "expiracion", qr.getFechaExpiracion().toString()
        ));
    }

    /**
     * Registrar entrada escaneando QR de ENTRADA.
     * Solo ESTUDIANTE.
     */
    @PostMapping("/entrada-qr")
    @PreAuthorize("hasRole('ESTUDIANTE')")
    public ResponseEntity<?> entradaQR(@RequestBody TokenRequest request, Authentication auth) {
        Asistencia asistencia = asistenciaService.registrarEntradaPorQR(request.getToken(), auth.getName());
        return ResponseEntity.ok(Map.of("mensaje", "Entrada registrada", "hora", asistencia.getHoraEntrada().toString()));
    }

    /**
     * Registrar salida escaneando QR de SALIDA.
     * Solo ESTUDIANTE.
     */
    @PostMapping("/salida-qr")
    @PreAuthorize("hasRole('ESTUDIANTE')")
    public ResponseEntity<?> salidaQR(@RequestBody TokenRequest request, Authentication auth) {
        Asistencia asistencia = asistenciaService.registrarSalidaPorQR(request.getToken(), auth.getName());
        return ResponseEntity.ok(Map.of("mensaje", "Salida registrada",
                "hora_salida", asistencia.getHoraSalida().toString(),
                "horas_acumuladas", "Calculadas (ver inscripción)"));
    }

    /**
     * Marcaje manual de entrada/salida por coordinador/admin.
     */
    @PostMapping("/manual")
    @PreAuthorize("hasAnyRole('COORDINADOR','ADMIN')")
    public ResponseEntity<?> marcajeManual(@RequestBody ManualRequest request) {
        Asistencia asistencia = asistenciaService.registrarManual(
                request.getProyectoId(),
                request.getNieEstudiante(),
                request.isEsEntrada(),
                request.getHora() // puede ser null, entonces se usa ahora
        );
        return ResponseEntity.ok(Map.of("mensaje", request.isEsEntrada() ? "Entrada manual registrada" : "Salida manual registrada",
                "hora", request.isEsEntrada() ? asistencia.getHoraEntrada() : asistencia.getHoraSalida()));
    }

    // Clases internas para las peticiones
    static class QRRequest {
        private Long proyectoId;
        private CodigoQR.TipoQR tipo;
        private int duracionMinutos;

        public Long getProyectoId() { return proyectoId; }
        public void setProyectoId(Long proyectoId) { this.proyectoId = proyectoId; }
        public CodigoQR.TipoQR getTipo() { return tipo; }
        public void setTipo(CodigoQR.TipoQR tipo) { this.tipo = tipo; }
        public int getDuracionMinutos() { return duracionMinutos; }
        public void setDuracionMinutos(int duracionMinutos) { this.duracionMinutos = duracionMinutos; }
    }

    static class TokenRequest {
        private String token;
        public String getToken() { return token; }
        public void setToken(String token) { this.token = token; }
    }

    static class ManualRequest {
        private Long proyectoId;
        private String nieEstudiante;
        private boolean esEntrada;
        private LocalDateTime hora; // opcional

        public Long getProyectoId() { return proyectoId; }
        public void setProyectoId(Long proyectoId) { this.proyectoId = proyectoId; }
        public String getNieEstudiante() { return nieEstudiante; }
        public void setNieEstudiante(String nieEstudiante) { this.nieEstudiante = nieEstudiante; }
        public boolean isEsEntrada() { return esEntrada; }
        public void setEsEntrada(boolean esEntrada) { this.esEntrada = esEntrada; }
        public LocalDateTime getHora() { return hora; }
        public void setHora(LocalDateTime hora) { this.hora = hora; }
    }
}