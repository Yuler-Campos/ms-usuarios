package com.alertatemp.usuarios.service;

import com.alertatemp.usuarios.dto.SolicitudRecuperacionResponse;
import com.alertatemp.usuarios.exception.CodigoInvalidoException;
import com.alertatemp.usuarios.exception.RecursoNoEncontradoException;
import com.alertatemp.usuarios.model.CodigoRecuperacion;
import com.alertatemp.usuarios.model.Rol;
import com.alertatemp.usuarios.model.Usuario;
import com.alertatemp.usuarios.repository.CodigoRecuperacionRepository;
import com.alertatemp.usuarios.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RecuperacionServiceTest {

    @Mock
    UsuarioRepository usuarios;

    @Mock
    CodigoRecuperacionRepository codigos;

    // hora fija para poder probar el vencimiento
    final Instant ahora = Instant.parse("2026-12-14T12:00:00Z");
    RecuperacionService service;
    Usuario carlos;

    @BeforeEach
    void setUp() {
        service = new RecuperacionService(usuarios, codigos, Clock.fixed(ahora, ZoneOffset.UTC));
        carlos = new Usuario("operario1", "Galpon123", "Carlos Rojas", Rol.OPERARIO, "+56 9 5555 0101", "carlos@ejemplo.cl");
    }

    private CodigoRecuperacion codigoActivo(Instant expira) {
        return new CodigoRecuperacion("operario1", "123456", expira);
    }

    @Test
    void solicitarGeneraUnCodigoDe6DigitosQueVenceEn10Minutos() {
        when(usuarios.findById("operario1")).thenReturn(Optional.of(carlos));
        when(codigos.findByUsuarioAndUsadoFalse("operario1")).thenReturn(List.of());

        SolicitudRecuperacionResponse r = service.solicitar(" operario1 ", "CARLOS@ejemplo.cl");

        ArgumentCaptor<CodigoRecuperacion> guardado = ArgumentCaptor.forClass(CodigoRecuperacion.class);
        verify(codigos).save(guardado.capture());
        assertThat(r.codigoSimulado()).matches("\\d{6}").isEqualTo(guardado.getValue().getCodigo());
        assertThat(guardado.getValue().getExpiraEn()).isEqualTo(ahora.plusSeconds(600));
        assertThat(r.minutosValidez()).isEqualTo(10);
    }

    @Test
    void solicitarInvalidaLosCodigosAnteriores() {
        CodigoRecuperacion viejo = codigoActivo(ahora.plusSeconds(300));
        when(usuarios.findById("operario1")).thenReturn(Optional.of(carlos));
        when(codigos.findByUsuarioAndUsadoFalse("operario1")).thenReturn(List.of(viejo));

        service.solicitar("operario1", "carlos@ejemplo.cl");

        assertThat(viejo.isUsado()).isTrue();
    }

    @Test
    void solicitarConCorreoQueNoCalzaFalla() {
        when(usuarios.findById("operario1")).thenReturn(Optional.of(carlos));

        assertThatThrownBy(() -> service.solicitar("operario1", "otro@ejemplo.cl"))
                .isInstanceOf(RecursoNoEncontradoException.class);
        verify(codigos, never()).save(any());
    }

    @Test
    void restablecerConCodigoCorrectoCambiaLaClave() {
        CodigoRecuperacion c = codigoActivo(ahora.plusSeconds(300));
        when(codigos.findFirstByUsuarioAndUsadoFalseOrderByIdDesc("operario1")).thenReturn(Optional.of(c));
        when(usuarios.findById("operario1")).thenReturn(Optional.of(carlos));

        service.restablecer("operario1", "123456", "Nueva1234");

        assertThat(carlos.getClave()).isEqualTo("Nueva1234");
        assertThat(c.isUsado()).isTrue();
    }

    @Test
    void restablecerSinCodigoActivoFalla() {
        when(codigos.findFirstByUsuarioAndUsadoFalseOrderByIdDesc("operario1")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.restablecer("operario1", "123456", "Nueva1234"))
                .isInstanceOf(CodigoInvalidoException.class)
                .hasMessageContaining("Solicita uno nuevo");
    }

    @Test
    void restablecerConCodigoVencidoFalla() {
        CodigoRecuperacion c = codigoActivo(ahora.minusSeconds(1));
        when(codigos.findFirstByUsuarioAndUsadoFalseOrderByIdDesc("operario1")).thenReturn(Optional.of(c));

        assertThatThrownBy(() -> service.restablecer("operario1", "123456", "Nueva1234"))
                .hasMessage("El código venció. Solicita uno nuevo");
        assertThat(c.isUsado()).isTrue();
        assertThat(carlos.getClave()).isEqualTo("Galpon123");
    }

    @Test
    void codigoIncorrectoDescuentaIntentosYAlQuintoSeBloquea() {
        CodigoRecuperacion c = codigoActivo(ahora.plusSeconds(300));
        when(codigos.findFirstByUsuarioAndUsadoFalseOrderByIdDesc("operario1")).thenReturn(Optional.of(c));

        assertThatThrownBy(() -> service.restablecer("operario1", "000000", "Nueva1234"))
                .hasMessage("Código incorrecto. Te quedan 4 intentos");
        for (int i = 0; i < 3; i++) {
            assertThatThrownBy(() -> service.restablecer("operario1", "000000", "Nueva1234"));
        }
        assertThatThrownBy(() -> service.restablecer("operario1", "000000", "Nueva1234"))
                .hasMessage("Demasiados intentos. Solicita un código nuevo");
        assertThat(c.isUsado()).isTrue();
        verify(usuarios, never()).save(any());
    }
}
