package com.alertatemp.usuarios.service;

import com.alertatemp.usuarios.dto.SolicitudRecuperacionResponse;
import com.alertatemp.usuarios.exception.CodigoInvalidoException;
import com.alertatemp.usuarios.exception.RecursoNoEncontradoException;
import com.alertatemp.usuarios.model.CodigoRecuperacion;
import com.alertatemp.usuarios.model.Usuario;
import com.alertatemp.usuarios.repository.CodigoRecuperacionRepository;
import com.alertatemp.usuarios.repository.UsuarioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;

// recuperación de contraseña con código de verificación
// 1. solicitar: usuario + correo -> código de 6 dígitos que vence en 10 min
// 2. restablecer: usuario + código + clave nueva
@Service
public class RecuperacionService {

    public static final int MINUTOS_VALIDEZ = 10;
    public static final int MAX_INTENTOS = 5;

    private static final Logger log = LoggerFactory.getLogger(RecuperacionService.class);

    private final UsuarioRepository usuarios;
    private final CodigoRecuperacionRepository codigos;
    private final Clock reloj;
    private final SecureRandom azar = new SecureRandom();

    public RecuperacionService(UsuarioRepository usuarios, CodigoRecuperacionRepository codigos, Clock reloj) {
        this.usuarios = usuarios;
        this.codigos = codigos;
        this.reloj = reloj;
    }

    @Transactional
    public SolicitudRecuperacionResponse solicitar(String usuario, String correo) {
        Usuario u = usuarios.findById(usuario.trim())
                .filter(x -> x.getCorreo().equalsIgnoreCase(correo.trim()))
                .orElseThrow(() -> new RecursoNoEncontradoException("No hay ninguna cuenta con ese usuario y correo"));

        // si pide otro código, los anteriores dejan de servir
        codigos.findByUsuarioAndUsadoFalse(u.getUsuario()).forEach(c -> c.setUsado(true));

        String codigo = String.format("%06d", azar.nextInt(1_000_000));
        Instant expira = Instant.now(reloj).plus(Duration.ofMinutes(MINUTOS_VALIDEZ));
        codigos.save(new CodigoRecuperacion(u.getUsuario(), codigo, expira));

        // envío simulado: queda en la consola del microservicio (acá iría el correo o sms)
        log.info("Código de recuperación para {} ({}): {}", u.getUsuario(), u.getCorreo(), codigo);
        return new SolicitudRecuperacionResponse(
                "Te enviamos un código de verificación. Vence en " + MINUTOS_VALIDEZ + " minutos.",
                MINUTOS_VALIDEZ, codigo);
    }

    @Transactional(noRollbackFor = CodigoInvalidoException.class)
    public void restablecer(String usuario, String codigo, String claveNueva) {
        CodigoRecuperacion c = codigos.findFirstByUsuarioAndUsadoFalseOrderByIdDesc(usuario.trim())
                .orElseThrow(() -> new CodigoInvalidoException("No hay un código activo. Solicita uno nuevo"));

        if (c.vencido(Instant.now(reloj))) {
            c.setUsado(true);
            codigos.save(c);
            throw new CodigoInvalidoException("El código venció. Solicita uno nuevo");
        }
        if (!c.getCodigo().equals(codigo)) {
            c.setIntentos(c.getIntentos() + 1);
            int quedan = MAX_INTENTOS - c.getIntentos();
            if (quedan <= 0) c.setUsado(true);
            codigos.save(c);
            throw new CodigoInvalidoException(quedan <= 0
                    ? "Demasiados intentos. Solicita un código nuevo"
                    : "Código incorrecto. Te quedan " + quedan + " intentos");
        }

        Usuario u = usuarios.findById(c.getUsuario())
                .orElseThrow(() -> new RecursoNoEncontradoException("No existe el usuario " + usuario));
        u.setClave(claveNueva);
        usuarios.save(u);
        c.setUsado(true);
        codigos.save(c);
    }
}
