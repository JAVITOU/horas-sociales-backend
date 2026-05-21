package com.instituto.horassociales.service;

import com.instituto.horassociales.model.Evidencia;
import com.instituto.horassociales.model.Proyecto;
import com.instituto.horassociales.model.Usuario;
import com.instituto.horassociales.repository.EvidenciaRepository;
import com.instituto.horassociales.repository.InscripcionRepository;
import com.instituto.horassociales.repository.ProyectoRepository;
import com.instituto.horassociales.repository.UsuarioRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.UUID;

@Service
public class EvidenciaService {

    private final EvidenciaRepository evidenciaRepo;
    private final UsuarioRepository usuarioRepo;
    private final ProyectoRepository proyectoRepo;
    private final InscripcionRepository inscripcionRepo;
    private final Path uploadDir;

    public EvidenciaService(EvidenciaRepository evidenciaRepo,
                            UsuarioRepository usuarioRepo,
                            ProyectoRepository proyectoRepo,
                            InscripcionRepository inscripcionRepo,
                            @Value("${app.upload.dir}") String uploadDir) {
        this.evidenciaRepo = evidenciaRepo;
        this.usuarioRepo = usuarioRepo;
        this.proyectoRepo = proyectoRepo;
        this.inscripcionRepo = inscripcionRepo;
        this.uploadDir = Paths.get(uploadDir).toAbsolutePath().normalize();
        // Crear directorio si no existe
        try {
            Files.createDirectories(this.uploadDir);
        } catch (IOException e) {
            throw new RuntimeException("No se pudo crear el directorio de uploads", e);
        }
    }

    /**
     * Subir una evidencia (imagen) asociada a un proyecto.
     * @param archivo   archivo de imagen
     * @param proyectoId ID del proyecto al que pertenece
     * @param descripcion descripción opcional
     * @param nieEstudiante NIE del estudiante autenticado
     * @return la evidencia guardada
     */
    @Transactional
    public Evidencia subirEvidencia(MultipartFile archivo, Long proyectoId, String descripcion, String nieEstudiante) {
        // Validar estudiante
        Usuario estudiante = usuarioRepo.findByNie(nieEstudiante)
                .orElseThrow(() -> new RuntimeException("Estudiante no encontrado"));
        if (estudiante.getRol() != Usuario.Rol.ESTUDIANTE) {
            throw new RuntimeException("Solo estudiantes pueden subir evidencias");
        }
        // Validar inscripción
        inscripcionRepo.findByEstudianteIdAndProyectoId(estudiante.getId(), proyectoId)
                .orElseThrow(() -> new RuntimeException("No estás inscrito en este proyecto"));
        Proyecto proyecto = proyectoRepo.findById(proyectoId)
                .orElseThrow(() -> new RuntimeException("Proyecto no encontrado"));

        // Guardar archivo
        String nombreOriginal = archivo.getOriginalFilename();
        String extension = "";
        if (nombreOriginal != null && nombreOriginal.contains(".")) {
            extension = nombreOriginal.substring(nombreOriginal.lastIndexOf("."));
        }
        String nombreUnico = UUID.randomUUID().toString() + extension;
        Path destino = uploadDir.resolve(nombreUnico);
        try {
            Files.copy(archivo.getInputStream(), destino, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new RuntimeException("Error al guardar el archivo", e);
        }

        // Crear entidad Evidencia
        Evidencia evidencia = Evidencia.builder()
                .estudiante(estudiante)
                .proyecto(proyecto)
                .urlImagen(nombreUnico) // guardamos solo el nombre, la ruta completa se construye al servir
                .descripcion(descripcion)
                .build();

        return evidenciaRepo.save(evidencia);
    }

    /**
     * Listar evidencias del estudiante autenticado.
     */
    public List<Evidencia> listarMisEvidencias(String nieEstudiante) {
        Usuario estudiante = usuarioRepo.findByNie(nieEstudiante)
                .orElseThrow(() -> new RuntimeException("Estudiante no encontrado"));
        return evidenciaRepo.findByEstudianteIdOrderByFechaSubidaDesc(estudiante.getId());
    }

    /**
     * Obtener el archivo de imagen como recurso para servir en la web.
     * Solo el dueño de la evidencia o el admin pueden acceder.
     */
    public Resource obtenerImagen(Long evidenciaId, String nieSolicitante, boolean isAdmin) {
        Evidencia evidencia = evidenciaRepo.findById(evidenciaId)
                .orElseThrow(() -> new RuntimeException("Evidencia no encontrada"));

        // Verificar permisos: dueño o admin
        if (!isAdmin && !evidencia.getEstudiante().getNie().equals(nieSolicitante)) {
            throw new RuntimeException("No tienes permiso para ver esta imagen");
        }

        Path archivo = uploadDir.resolve(evidencia.getUrlImagen());
        try {
            Resource recurso = new UrlResource(archivo.toUri());
            if (recurso.exists() && recurso.isReadable()) {
                return recurso;
            } else {
                throw new RuntimeException("Archivo no encontrado o no legible");
            }
        } catch (MalformedURLException e) {
            throw new RuntimeException("Error al acceder al archivo", e);
        }
    }

    /**
     * Eliminar una evidencia (solo admin).
     */
    public void eliminarEvidencia(Long evidenciaId) {
        Evidencia evidencia = evidenciaRepo.findById(evidenciaId)
                .orElseThrow(() -> new RuntimeException("Evidencia no encontrada"));
        // Borrar archivo físico
        Path archivo = uploadDir.resolve(evidencia.getUrlImagen());
        try {
            Files.deleteIfExists(archivo);
        } catch (IOException e) {
            // Si falla el borrado físico, igual eliminamos el registro
            System.err.println("No se pudo borrar archivo: " + archivo);
        }
        evidenciaRepo.delete(evidencia);
    }
}