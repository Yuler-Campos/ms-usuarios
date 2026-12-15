package com.alertatemp.usuarios.controller;

import com.alertatemp.usuarios.dto.RestablecerClaveRequest;
import com.alertatemp.usuarios.dto.SolicitudRecuperacionRequest;
import com.alertatemp.usuarios.dto.SolicitudRecuperacionResponse;
import com.alertatemp.usuarios.service.RecuperacionService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// recuperación de contraseña desde el login (sin sesión)
@RestController
@RequestMapping("/api/usuarios/recuperacion")
@CrossOrigin(origins = "*")
public class RecuperacionController {

    private final RecuperacionService service;

    public RecuperacionController(RecuperacionService service) {
        this.service = service;
    }

    // 200 con el código simulado, o 404 si usuario y correo no calzan
    @PostMapping("/solicitar")
    public SolicitudRecuperacionResponse solicitar(@Valid @RequestBody SolicitudRecuperacionRequest r) {
        return service.solicitar(r.usuario(), r.correo());
    }

    // 204 si se cambió, 400 si el código está malo o vencido
    @PostMapping("/restablecer")
    public ResponseEntity<Void> restablecer(@Valid @RequestBody RestablecerClaveRequest r) {
        service.restablecer(r.usuario(), r.codigo(), r.claveNueva());
        return ResponseEntity.noContent().build();
    }
}
