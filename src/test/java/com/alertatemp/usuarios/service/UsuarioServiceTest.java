package com.alertatemp.usuarios.service;

import com.alertatemp.usuarios.dto.PerfilRequest;
import com.alertatemp.usuarios.exception.ClaveIncorrectaException;
import com.alertatemp.usuarios.exception.CredencialesInvalidasException;
import com.alertatemp.usuarios.exception.RecursoNoEncontradoException;
import com.alertatemp.usuarios.exception.UsuarioDuplicadoException;
import com.alertatemp.usuarios.model.Rol;
import com.alertatemp.usuarios.model.Usuario;
import com.alertatemp.usuarios.repository.UsuarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceTest {

    @Mock
    UsuarioRepository repository;

    @InjectMocks
    UsuarioService service;

    Usuario carlos;

    @BeforeEach
    void setUp() {
        carlos = new Usuario("operario1", "Galpon123", "Carlos Rojas", Rol.OPERARIO, "+56 9 5555 0101", "carlos@ejemplo.cl");
    }

    @Test
    void loginCorrectoDevuelveUsuario() {
        when(repository.findById("operario1")).thenReturn(Optional.of(carlos));
        assertThat(service.login(" operario1 ", "Galpon123").getNombre()).isEqualTo("Carlos Rojas");
    }

    @Test
    void loginConClaveIncorrectaFalla() {
        when(repository.findById("operario1")).thenReturn(Optional.of(carlos));
        assertThatThrownBy(() -> service.login("operario1", "otra")).isInstanceOf(CredencialesInvalidasException.class);
    }

    @Test
    void loginConUsuarioInexistenteFalla() {
        when(repository.findById("nadie")).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.login("nadie", "x")).isInstanceOf(CredencialesInvalidasException.class);
    }

    @Test
    void listarSinRolDevuelveTodos() {
        when(repository.findAllByOrderByUsuario()).thenReturn(List.of(carlos));
        assertThat(service.listar(null)).hasSize(1);
    }

    @Test
    void listarPorRolFiltra() {
        when(repository.findByRolOrderByNombre(Rol.SUPERVISOR)).thenReturn(List.of());
        assertThat(service.listar(Rol.SUPERVISOR)).isEmpty();
    }

    @Test
    void buscarInexistenteLanza404() {
        when(repository.findById("x")).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.buscar("x")).isInstanceOf(RecursoNoEncontradoException.class);
    }

    @Test
    void crearUsuarioDuplicadoFalla() {
        when(repository.existsById("operario1")).thenReturn(true);
        assertThatThrownBy(() -> service.crear(carlos)).isInstanceOf(UsuarioDuplicadoException.class);
        verify(repository, never()).save(any());
    }

    @Test
    void crearUsuarioNuevoGuarda() {
        when(repository.existsById("operario1")).thenReturn(false);
        when(repository.save(carlos)).thenReturn(carlos);
        assertThat(service.crear(carlos)).isSameAs(carlos);
    }

    @Test
    void actualizarSinClaveMantieneLaAnterior() {
        when(repository.findById("operario1")).thenReturn(Optional.of(carlos));
        when(repository.save(any())).thenAnswer(i -> i.getArgument(0));
        Usuario datos = new Usuario("operario1", null, "Carlos R.", Rol.SUPERVISOR, "+56 9 1111 1111", "nuevo@ejemplo.cl");

        Usuario r = service.actualizar("operario1", datos);

        assertThat(r.getNombre()).isEqualTo("Carlos R.");
        assertThat(r.getRol()).isEqualTo(Rol.SUPERVISOR);
        assertThat(r.getClave()).isEqualTo("Galpon123");
    }

    @Test
    void actualizarConClaveNuevaLaCambia() {
        when(repository.findById("operario1")).thenReturn(Optional.of(carlos));
        when(repository.save(any())).thenAnswer(i -> i.getArgument(0));
        Usuario datos = new Usuario("operario1", "NuevaClave1", "Carlos", Rol.OPERARIO, "+56", "c@ejemplo.cl");
        assertThat(service.actualizar("operario1", datos).getClave()).isEqualTo("NuevaClave1");
    }

    @Test
    void eliminarInexistenteFalla() {
        when(repository.existsById("x")).thenReturn(false);
        assertThatThrownBy(() -> service.eliminar("x")).isInstanceOf(RecursoNoEncontradoException.class);
    }

    @Test
    void eliminarExistenteBorra() {
        when(repository.existsById("operario1")).thenReturn(true);
        service.eliminar("operario1");
        verify(repository).deleteById("operario1");
    }

    @Test
    void actualizarPerfilNoTocaRolNiClave() {
        when(repository.findById("operario1")).thenReturn(Optional.of(carlos));
        when(repository.save(any())).thenAnswer(i -> i.getArgument(0));

        Usuario r = service.actualizarPerfil("operario1", new PerfilRequest(" Carlos Rojas P. ", "+56 9 2222 2222", "nuevo@ejemplo.cl"));

        assertThat(r.getNombre()).isEqualTo("Carlos Rojas P.");
        assertThat(r.getCorreo()).isEqualTo("nuevo@ejemplo.cl");
        assertThat(r.getRol()).isEqualTo(Rol.OPERARIO);
        assertThat(r.getClave()).isEqualTo("Galpon123");
    }

    @Test
    void cambiarClaveConLaActualCorrecta() {
        when(repository.findById("operario1")).thenReturn(Optional.of(carlos));

        service.cambiarClave("operario1", "Galpon123", "OtraClave9");

        assertThat(carlos.getClave()).isEqualTo("OtraClave9");
        verify(repository).save(carlos);
    }

    @Test
    void cambiarClaveConLaActualIncorrectaFalla() {
        when(repository.findById("operario1")).thenReturn(Optional.of(carlos));

        assertThatThrownBy(() -> service.cambiarClave("operario1", "mala", "OtraClave9"))
                .isInstanceOf(ClaveIncorrectaException.class);
        assertThat(carlos.getClave()).isEqualTo("Galpon123");
        verify(repository, never()).save(any());
    }

    @Test
    void existeElRolAdministrador() {
        Usuario admin = new Usuario("admin1", "Galpon123", "Daniela", Rol.ADMINISTRADOR, "+56", "d@ejemplo.cl");
        when(repository.findByRolOrderByNombre(Rol.ADMINISTRADOR)).thenReturn(List.of(admin));
        assertThat(service.listar(Rol.ADMINISTRADOR)).extracting(Usuario::getUsuario).containsExactly("admin1");
    }
}
