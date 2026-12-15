package com.alertatemp.usuarios.controller;

import com.alertatemp.usuarios.dto.CambioClaveRequest;
import com.alertatemp.usuarios.dto.LoginRequest;
import com.alertatemp.usuarios.dto.PerfilRequest;
import com.alertatemp.usuarios.model.Rol;
import com.alertatemp.usuarios.model.Usuario;
import com.alertatemp.usuarios.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/usuarios")
@CrossOrigin(origins = "*")
public class UsuarioController {

    private final UsuarioService service;

    public UsuarioController(UsuarioService service) {
        this.service = service;
    }

    // login: devuelve el usuario sin clave, o 401
    @PostMapping("/login")
    public Usuario login(@Valid @RequestBody LoginRequest request) {
        return service.login(request.usuario(), request.clave());
    }

    // todos, o por rol (?rol=SUPERVISOR para contactos)
    @GetMapping
    public List<Usuario> listar(@RequestParam(required = false) Rol rol) {
        return service.listar(rol);
    }

    @GetMapping("/{usuario}")
    public Usuario buscar(@PathVariable String usuario) {
        return service.buscar(usuario);
    }

    @PostMapping
    public ResponseEntity<Usuario> crear(@Valid @RequestBody Usuario usuario) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.crear(usuario));
    }

    // al editar la clave es opcional, si viene vacía queda la misma
    @PutMapping("/{usuario}")
    public Usuario actualizar(@PathVariable String usuario, @RequestBody Usuario datos) {
        datos.setUsuario(usuario);
        if (datos.getClave() == null || datos.getClave().isBlank()) {
            datos.setClave(null);
        }
        validarEdicion(datos);
        return service.actualizar(usuario, datos);
    }

    // modificación de perfil: solo nombre, teléfono y correo
    @PutMapping("/{usuario}/perfil")
    public Usuario actualizarPerfil(@PathVariable String usuario, @Valid @RequestBody PerfilRequest datos) {
        return service.actualizarPerfil(usuario, datos);
    }

    // cambio de clave desde el perfil, 204 si sale bien
    @PutMapping("/{usuario}/clave")
    public ResponseEntity<Void> cambiarClave(@PathVariable String usuario, @Valid @RequestBody CambioClaveRequest datos) {
        service.cambiarClave(usuario, datos.claveActual(), datos.claveNueva());
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{usuario}")
    public ResponseEntity<Void> eliminar(@PathVariable String usuario) {
        service.eliminar(usuario);
        return ResponseEntity.noContent().build();
    }

    // validación a mano para el put, porque la clave no es obligatoria
    private void validarEdicion(Usuario d) {
        if (d.getNombre() == null || d.getNombre().isBlank()
                || d.getRol() == null
                || d.getTelefono() == null || d.getTelefono().isBlank()
                || d.getCorreo() == null || !d.getCorreo().contains("@")) {
            throw new IllegalArgumentException("Nombre, rol, teléfono y correo válido son obligatorios");
        }
    }
}
