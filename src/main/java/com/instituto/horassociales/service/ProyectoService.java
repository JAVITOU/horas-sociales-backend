package com.instituto.horassociales.service;

import com.instituto.horassociales.dto.InscripcionDTO;
import com.instituto.horassociales.dto.ProyectoDTO;
import com.instituto.horassociales.model.Inscripcion;
import com.instituto.horassociales.model.Proyecto;
import com.instituto.horassociales.model.Usuario;
import com.instituto.horassociales.repository.InscripcionRepository;
import com.instituto.horassociales.repository.ProyectoRepository;
import com.instituto.horassociales.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ProyectoService {

    private final ProyectoRepository proyectoRepo;
    private final UsuarioRepository usuarioRepo;
    private final InscripcionRepository inscripcionRepo;

    public ProyectoService(ProyectoRepository proyectoRepo, UsuarioRepository usuarioRepo,
                           InscripcionRepository inscripcionRepo) {
        this.proyectoRepo = proyectoRepo;
        this.usuarioRepo = usuarioRepo;
        this.inscripcionRepo = inscripcionRepo;
    }

    public ProyectoDTO crearProyecto(Proyecto proyecto, String nieCoordinador) {
        Usuario coordinador = usuarioRepo.findByNie(nieCoordinador)
                .orElseThrow(() -> new RuntimeException("Coordinador no encontrado"));
        proyecto.setCoordinador(coordinador);
        Proyecto guardado = proyectoRepo.save(proyecto);
        return convertirADTO(guardado);
    }

    public List<ProyectoDTO> listarProyectos() {
        return proyectoRepo.findAll().stream()
                .map(this::convertirADTO)
                .collect(Collectors.toList());
    }

    public ProyectoDTO obtenerProyecto(Long id) {
        Proyecto proyecto = proyectoRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Proyecto no encontrado"));
        return convertirADTO(proyecto);
    }

    public ProyectoDTO editarProyecto(Long id, Proyecto datosActualizados) {
        Proyecto proyecto = proyectoRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Proyecto no encontrado"));
        proyecto.setNombre(datosActualizados.getNombre());
        proyecto.setDescripcion(datosActualizados.getDescripcion());
        proyecto.setCupos(datosActualizados.getCupos());
        proyecto.setFechaInicio(datosActualizados.getFechaInicio());
        proyecto.setFechaFin(datosActualizados.getFechaFin());
        proyectoRepo.save(proyecto);
        return convertirADTO(proyecto);
    }

    public void eliminarProyecto(Long id) {
        proyectoRepo.deleteById(id);
    }

    @Transactional
    public InscripcionDTO inscribirEstudiante(Long proyectoId, String nieEstudiante) {
        Proyecto proyecto = proyectoRepo.findById(proyectoId)
                .orElseThrow(() -> new RuntimeException("Proyecto no encontrado"));
        Usuario estudiante = usuarioRepo.findByNie(nieEstudiante)
                .orElseThrow(() -> new RuntimeException("Estudiante no encontrado"));

        if (estudiante.getRol() != Usuario.Rol.ESTUDIANTE) {
            throw new RuntimeException("Solo los estudiantes pueden inscribirse");
        }
        if (inscripcionRepo.findByEstudianteIdAndProyectoId(estudiante.getId(), proyectoId).isPresent()) {
            throw new RuntimeException("Ya estás inscrito en este proyecto");
        }
        long inscritos = inscripcionRepo.countByProyectoId(proyectoId);
        if (inscritos >= proyecto.getCupos()) {
            throw new RuntimeException("No hay cupos disponibles");
        }

        Inscripcion inscripcion = Inscripcion.builder()
                .estudiante(estudiante)
                .proyecto(proyecto)
                .horasAcumuladas(0.0)
                .build();
        inscripcion = inscripcionRepo.save(inscripcion);
        return convertirInscripcionADTO(inscripcion);
    }

    public List<InscripcionDTO> listarInscripcionesDeEstudiante(String nieEstudiante) {
        Usuario estudiante = usuarioRepo.findByNie(nieEstudiante)
                .orElseThrow(() -> new RuntimeException("Estudiante no encontrado"));
        return inscripcionRepo.findByEstudianteId(estudiante.getId()).stream()
                .map(this::convertirInscripcionADTO)
                .collect(Collectors.toList());
    }

    public double calcularHorasTotales(String nieEstudiante) {
        Usuario estudiante = usuarioRepo.findByNie(nieEstudiante)
                .orElseThrow(() -> new RuntimeException("Estudiante no encontrado"));
        List<Inscripcion> inscripciones = inscripcionRepo.findByEstudianteId(estudiante.getId());
        return inscripciones.stream().mapToDouble(Inscripcion::getHorasAcumuladas).sum();
    }

    private ProyectoDTO convertirADTO(Proyecto p) {
        long inscritos = inscripcionRepo.countByProyectoId(p.getId());
        return new ProyectoDTO(
                p.getId(),
                p.getNombre(),
                p.getDescripcion(),
                p.getCupos(),
                p.getFechaInicio(),
                p.getFechaFin(),
                p.getCoordinador().getId(),
                p.getCoordinador().getNombre() + " " + p.getCoordinador().getApellido(),
                inscritos
        );
    }

    private InscripcionDTO convertirInscripcionADTO(Inscripcion i) {
        return new InscripcionDTO(
                i.getId(),
                i.getEstudiante().getId(),
                i.getEstudiante().getNie(),
                i.getProyecto().getId(),
                i.getProyecto().getNombre(),
                i.getFechaInsripcion(),
                i.getHorasAcumuladas()
        );
    }
}