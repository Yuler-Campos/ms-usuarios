package com.alertatemp.usuarios.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

// lo que cada uno puede cambiar de su perfil (rol y usuario no)
public record PerfilRequest(
        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 80, message = "El nombre no puede superar 80 caracteres") String nombre,
        @NotBlank(message = "El teléfono es obligatorio")
        @Size(max = 20, message = "El teléfono no puede superar 20 caracteres") String telefono,
        @NotBlank(message = "El correo es obligatorio")
        @Email(message = "El correo no es válido") String correo
) {
}
