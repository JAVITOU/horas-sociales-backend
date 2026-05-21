package com.instituto.horassociales.service;

import com.instituto.horassociales.model.Usuario;
import com.instituto.horassociales.repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepo;

    public UsuarioService(UsuarioRepository usuarioRepo) {
        this.usuarioRepo = usuarioRepo;
    }

    public List<Usuario> listarTodos() {
        return usuarioRepo.findAll();
    }

    public Usuario cambiarRol(Long id, Usuario.Rol nuevoRol) {
        Usuario u = usuarioRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
        u.setRol(nuevoRol);
        return usuarioRepo.save(u);
    }

    public Usuario toggleActivo(Long id) {
        Usuario u = usuarioRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
        u.setActivo(!u.getActivo());
        return usuarioRepo.save(u);
    }

    public void eliminarUsuario(Long id) {
        if (!usuarioRepo.existsById(id)) {
            throw new RuntimeException("Usuario no encontrado");
        }
        usuarioRepo.deleteById(id);
    }

    public List<Usuario> buscarEstudiantes(String query) {
        return usuarioRepo.buscarEstudiantes(query);
    }
}