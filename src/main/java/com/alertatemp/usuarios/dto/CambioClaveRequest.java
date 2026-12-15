package com.alertatemp.usuarios.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// pide la clave actual para que nadie la cambie con la sesión abierta de otro
public record CambioClaveRequest(
        @NotBlank(message = "La clave actual es obligatoria") String claveActual,
        @NotBlank(message = "La clave nueva es obligatoria")
        @Size(min = 6, message = "La clave nueva debe tener al menos 6 caracteres") String claveNueva
) {
}
