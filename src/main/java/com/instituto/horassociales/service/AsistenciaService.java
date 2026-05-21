package com.instituto.horassociales.service;

import com.instituto.horassociales.model.*;
import com.instituto.horassociales.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class AsistenciaService {

    private final CodigoQRRepository codigoQRRepo;
    private final AsistenciaRepository asistenciaRepo;
    private final UsuarioRepository usuarioRepo;
    private final ProyectoRepository proyectoRepo;
    private final InscripcionRepository inscripcionRepo;

    public AsistenciaService(CodigoQRRepository codigoQRRepo, AsistenciaRepository asistenciaRepo,
                             UsuarioRepository usuarioRepo, ProyectoRepository proyectoRepo,
                             InscripcionRepository inscripcionRepo) {
        this.codigoQRRepo = codigoQRRepo;
        this.asistenciaRepo = asistenciaRepo;
        this.usuarioRepo = usuarioRepo;
        this.proyectoRepo = proyectoRepo;
        this.inscripcionRepo = inscripcionRepo;
    }

    /**
     * Genera un código QR (ENTRADA o SALIDA) para un proyecto.
     * @param proyectoId ID del proyecto
     * @param tipo ENTRADA o SALIDA
     * @param duracionMinutos minutos de validez del QR
     * @param nieCoordinador NIE del coordinador que lo crea
     * @return el código QR generado
     */
    public CodigoQR generarQR(Long proyectoId, CodigoQR.TipoQR tipo, int duracionMinutos, String nieCoordinador) {
        Proyecto proyecto = proyectoRepo.findById(proyectoId)
                .orElseThrow(() -> new RuntimeException("Proyecto no encontrado"));
        Usuario creador = usuarioRepo.findByNie(nieCoordinador)
                .orElseThrow(() -> new RuntimeException("Coordinador no encontrado"));

        String token = UUID.randomUUID().toString();
        LocalDateTime ahora = LocalDateTime.now();
        LocalDateTime expiracion = ahora.plusMinutes(duracionMinutos);

        CodigoQR qr = CodigoQR.builder()
                .proyecto(proyecto)
                .tipo(tipo)
                .codigoToken(token)
                .fechaCreacion(ahora)
                .fechaExpiracion(expiracion)
                .activo(true)
                .creadoPor(creador)
                .build();

        return codigoQRRepo.save(qr);
    }

    /**
     * Registra una entrada usando el token de un QR de tipo ENTRADA.
     */
    @Transactional
    public Asistencia registrarEntradaPorQR(String tokenQR, String nieEstudiante) {
        CodigoQR qr = validarQR(tokenQR, CodigoQR.TipoQR.ENTRADA);
        Usuario estudiante = usuarioRepo.findByNie(nieEstudiante)
                .orElseThrow(() -> new RuntimeException("Estudiante no encontrado"));
        validarInscripcion(estudiante.getId(), qr.getProyecto().getId());

        // Verificar que no tenga una asistencia abierta
        asistenciaRepo.findOpenAttendance(estudiante.getId(), qr.getProyecto().getId())
                .ifPresent(a -> { throw new RuntimeException("Ya tienes una entrada registrada sin salida en este proyecto."); });

        Asistencia asistencia = Asistencia.builder()
                .estudiante(estudiante)
                .proyecto(qr.getProyecto())
                .horaEntrada(LocalDateTime.now())
                .tipoMarcaje(Asistencia.TipoMarcaje.QR)
                .qrEntrada(qr)
                .build();

        return asistenciaRepo.save(asistencia);
    }

    /**
     * Registra una salida usando el token de un QR de tipo SALIDA.
     */
    @Transactional
    public Asistencia registrarSalidaPorQR(String tokenQR, String nieEstudiante) {
        CodigoQR qr = validarQR(tokenQR, CodigoQR.TipoQR.SALIDA);
        Usuario estudiante = usuarioRepo.findByNie(nieEstudiante)
                .orElseThrow(() -> new RuntimeException("Estudiante no encontrado"));
        validarInscripcion(estudiante.getId(), qr.getProyecto().getId());

        // Buscar asistencia abierta
        Asistencia asistencia = asistenciaRepo.findOpenAttendance(estudiante.getId(), qr.getProyecto().getId())
                .orElseThrow(() -> new RuntimeException("No tienes una entrada registrada para este proyecto."));

        asistencia.setHoraSalida(LocalDateTime.now());
        asistencia.setTipoMarcaje(Asistencia.TipoMarcaje.QR);
        asistencia.setQrSalida(qr);

        // Calcular horas y actualizar inscripción
        double horas = calcularHoras(asistencia.getHoraEntrada(), asistencia.getHoraSalida());
        Inscripcion inscripcion = inscripcionRepo.findByEstudianteIdAndProyectoId(estudiante.getId(), qr.getProyecto().getId())
                .orElseThrow(() -> new RuntimeException("Inscripción no encontrada"));
        inscripcion.setHorasAcumuladas(inscripcion.getHorasAcumuladas() + horas);
        inscripcionRepo.save(inscripcion);

        return asistenciaRepo.save(asistencia);
    }

    /**
     * Marcaje manual de entrada o salida por coordinador/admin.
     */
    @Transactional
    public Asistencia registrarManual(Long proyectoId, String nieEstudiante, boolean esEntrada, LocalDateTime hora) {
        Usuario estudiante = usuarioRepo.findByNie(nieEstudiante)
                .orElseThrow(() -> new RuntimeException("Estudiante no encontrado"));
        Proyecto proyecto = proyectoRepo.findById(proyectoId)
                .orElseThrow(() -> new RuntimeException("Proyecto no encontrado"));
        validarInscripcion(estudiante.getId(), proyectoId);

        if (esEntrada) {
            asistenciaRepo.findOpenAttendance(estudiante.getId(), proyectoId)
                    .ifPresent(a -> { throw new RuntimeException("El estudiante ya tiene una entrada abierta."); });
            Asistencia asistencia = Asistencia.builder()
                    .estudiante(estudiante)
                    .proyecto(proyecto)
                    .horaEntrada(hora != null ? hora : LocalDateTime.now())
                    .tipoMarcaje(Asistencia.TipoMarcaje.MANUAL)
                    .build();
            return asistenciaRepo.save(asistencia);
        } else {
            Asistencia asistencia = asistenciaRepo.findOpenAttendance(estudiante.getId(), proyectoId)
                    .orElseThrow(() -> new RuntimeException("No hay entrada registrada para marcar salida."));
            asistencia.setHoraSalida(hora != null ? hora : LocalDateTime.now());
            double horas = calcularHoras(asistencia.getHoraEntrada(), asistencia.getHoraSalida());
            Inscripcion inscripcion = inscripcionRepo.findByEstudianteIdAndProyectoId(estudiante.getId(), proyectoId)
                    .orElseThrow(() -> new RuntimeException("Inscripción no encontrada"));
            inscripcion.setHorasAcumuladas(inscripcion.getHorasAcumuladas() + horas);
            inscripcionRepo.save(inscripcion);
            return asistenciaRepo.save(asistencia);
        }
    }

    // Métodos auxiliares
    private CodigoQR validarQR(String token, CodigoQR.TipoQR tipoEsperado) {
        CodigoQR qr = codigoQRRepo.findByCodigoTokenAndActivoTrue(token)
                .orElseThrow(() -> new RuntimeException("QR no válido o expirado"));
        if (qr.getFechaExpiracion().isBefore(LocalDateTime.now())) {
            qr.setActivo(false);
            codigoQRRepo.save(qr);
            throw new RuntimeException("El QR ha expirado");
        }
        if (qr.getTipo() != tipoEsperado) {
            throw new RuntimeException("Tipo de QR incorrecto");
        }
        return qr;
    }

    private void validarInscripcion(Long estudianteId, Long proyectoId) {
        inscripcionRepo.findByEstudianteIdAndProyectoId(estudianteId, proyectoId)
                .orElseThrow(() -> new RuntimeException("El estudiante no está inscrito en este proyecto"));
    }

    private double calcularHoras(LocalDateTime entrada, LocalDateTime salida) {
        long minutos = Duration.between(entrada, salida).toMinutes();
        return Math.round((minutos / 60.0) * 100.0) / 100.0; // Redondear a 2 decimales
    }
}