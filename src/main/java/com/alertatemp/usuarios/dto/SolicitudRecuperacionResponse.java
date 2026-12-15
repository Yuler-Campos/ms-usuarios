package com.alertatemp.usuarios.dto;

// ojo: codigoSimulado es solo para la demo (la app lo muestra como notificación, como si fuera un sms)
// en producción el código se mandaría por correo o sms y nunca vendría en la respuesta
public record SolicitudRecuperacionResponse(String mensaje, int minutosValidez, String codigoSimulado) {
}
