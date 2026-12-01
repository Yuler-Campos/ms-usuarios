package com.alertatemp.usuarios.config;

import com.alertatemp.usuarios.model.Rol;
import com.alertatemp.usuarios.model.Usuario;
import com.alertatemp.usuarios.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

// carga los 6 usuarios de prueba la primera vez que se levanta
@Component
public class DatosIniciales implements CommandLineRunner {

    public static final String CLAVE_DEMO = "Galpon123";

    private final UsuarioRepository repository;

    public DatosIniciales(UsuarioRepository repository) {
        this.repository = repository;
    }

    @Override
    public void run(String... args) {
        if (repository.count() > 0) return;
        repository.saveAll(List.of(
                new Usuario("operario1", CLAVE_DEMO, "Carlos Rojas", Rol.OPERARIO, "+56 9 5555 0101", "carlos.rojas@ejemplo.cl"),
                new Usuario("operario2", CLAVE_DEMO, "Marta Soto", Rol.OPERARIO, "+56 9 5555 0102", "marta.soto@ejemplo.cl"),
                new Usuario("operario3", CLAVE_DEMO, "Luis Pardo", Rol.OPERARIO, "+56 9 5555 0103", "luis.pardo@ejemplo.cl"),
                new Usuario("supervisor1", CLAVE_DEMO, "Andrea Fuentes", Rol.SUPERVISOR, "+56 9 5555 0201", "andrea.fuentes@ejemplo.cl"),
                new Usuario("supervisor2", CLAVE_DEMO, "Ricardo Núñez", Rol.SUPERVISOR, "+56 9 5555 0202", "ricardo.nunez@ejemplo.cl"),
                new Usuario("jefatura1", CLAVE_DEMO, "Patricia Vega", Rol.JEFATURA, "+56 9 5555 0301", "patricia.vega@ejemplo.cl")
        ));
    }
}
