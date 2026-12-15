package com.alertatemp.usuarios.dto;

import jakarta.validation.constraints.NotBlank;

public record SolicitudRecuperacionRequest(
        @NotBlank(message = "El usuario es obligatorio") String usuario,
        @NotBlank(message = "El correo es obligatorio") String correo
) {
}
