package com.alertatemp.usuarios.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RestablecerClaveRequest(
        @NotBlank(message = "El usuario es obligatorio") String usuario,
        @NotBlank(message = "El código es obligatorio")
        @Pattern(regexp = "\\d{6}", message = "El código tiene 6 dígitos") String codigo,
        @NotBlank(message = "La clave nueva es obligatoria")
        @Size(min = 6, message = "La clave nueva debe tener al menos 6 caracteres") String claveNueva
) {
}
