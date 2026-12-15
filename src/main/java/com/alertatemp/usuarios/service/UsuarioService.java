package com.alertatemp.usuarios.service;

import com.alertatemp.usuarios.dto.PerfilRequest;
import com.alertatemp.usuarios.exception.ClaveIncorrectaException;
import com.alertatemp.usuarios.exception.CredencialesInvalidasException;
import com.alertatemp.usuarios.exception.RecursoNoEncontradoException;
import com.alertatemp.usuarios.exception.UsuarioDuplicadoException;
import com.alertatemp.usuarios.model.Rol;
import com.alertatemp.usuarios.model.Usuario;
import com.alertatemp.usuarios.repository.UsuarioRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UsuarioService {

    private final UsuarioRepository repository;

    public UsuarioService(UsuarioRepository repository) {
        this.repository = repository;
    }

    public Usuario login(String usuario, String clave) {
        return repository.findById(usuario.trim())
                .filter(u -> u.getClave().equals(clave))
                .orElseThrow(CredencialesInvalidasException::new);
    }

    public List<Usuario> listar(Rol rol) {
        return rol == null ? repository.findAllByOrderByUsuario() : repository.findByRolOrderByNombre(rol);
    }

    public Usuario buscar(String usuario) {
        return repository.findById(usuario)
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el usuario " + usuario));
    }

    public Usuario crear(Usuario nuevo) {
        nuevo.setUsuario(nuevo.getUsuario().trim());
        if (repository.existsById(nuevo.getUsuario())) {
            throw new UsuarioDuplicadoException(nuevo.getUsuario());
        }
        return repository.save(nuevo);
    }

    // el usuario (id) no cambia, se actualiza lo demás
    public Usuario actualizar(String usuario, Usuario datos) {
        Usuario actual = buscar(usuario);
        actual.setNombre(datos.getNombre());
        actual.setRol(datos.getRol());
        actual.setTelefono(datos.getTelefono());
        actual.setCorreo(datos.getCorreo());
        if (datos.getClave() != null && !datos.getClave().isBlank()) {
            actual.setClave(datos.getClave());
        }
        return repository.save(actual);
    }

    public Usuario actualizarPerfil(String usuario, PerfilRequest datos) {
        Usuario actual = buscar(usuario);
        actual.setNombre(datos.nombre().trim());
        actual.setTelefono(datos.telefono().trim());
        actual.setCorreo(datos.correo().trim());
        return repository.save(actual);
    }

    // ojo: si la clave actual no calza no se cambia nada
    public void cambiarClave(String usuario, String claveActual, String claveNueva) {
        Usuario actual = buscar(usuario);
        if (!actual.getClave().equals(claveActual)) {
            throw new ClaveIncorrectaException();
        }
        actual.setClave(claveNueva);
        repository.save(actual);
    }

    public void eliminar(String usuario) {
        if (!repository.existsById(usuario)) {
            throw new RecursoNoEncontradoException("No existe el usuario " + usuario);
        }
        repository.deleteById(usuario);
    }
}
