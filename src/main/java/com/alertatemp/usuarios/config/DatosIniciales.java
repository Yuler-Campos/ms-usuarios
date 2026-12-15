package com.alertatemp.usuarios.config;

import com.alertatemp.usuarios.model.Rol;
import com.alertatemp.usuarios.model.Usuario;
import com.alertatemp.usuarios.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.List;

// carga los usuarios de prueba que falten (no pisa los que ya existen)
@Component
public class DatosIniciales implements CommandLineRunner {

    public static final String CLAVE_DEMO = "Galpon123";

    private final UsuarioRepository repository;
    private final JdbcTemplate jdbc;

    public DatosIniciales(UsuarioRepository repository, JdbcTemplate jdbc) {
        this.repository = repository;
        this.jdbc = jdbc;
    }

    @Override
    public void run(String... args) {
        ampliarColumnaRol();
        List.of(
                new Usuario("operario1", CLAVE_DEMO, "Carlos Rojas", Rol.OPERARIO, "+56 9 5555 0101", "carlos.rojas@ejemplo.cl"),
                new Usuario("operario2", CLAVE_DEMO, "Marta Soto", Rol.OPERARIO, "+56 9 5555 0102", "marta.soto@ejemplo.cl"),
                new Usuario("operario3", CLAVE_DEMO, "Luis Pardo", Rol.OPERARIO, "+56 9 5555 0103", "luis.pardo@ejemplo.cl"),
                new Usuario("supervisor1", CLAVE_DEMO, "Andrea Fuentes", Rol.SUPERVISOR, "+56 9 5555 0201", "andrea.fuentes@ejemplo.cl"),
                new Usuario("supervisor2", CLAVE_DEMO, "Ricardo Núñez", Rol.SUPERVISOR, "+56 9 5555 0202", "ricardo.nunez@ejemplo.cl"),
                new Usuario("jefatura1", CLAVE_DEMO, "Patricia Vega", Rol.JEFATURA, "+56 9 5555 0301", "patricia.vega@ejemplo.cl"),
                new Usuario("admin1", CLAVE_DEMO, "Daniela Muñoz", Rol.ADMINISTRADOR, "+56 9 5555 0401", "daniela.munoz@ejemplo.cl")
        ).forEach(u -> {
            if (!repository.existsById(u.getUsuario())) repository.save(u);
        });
    }

    // ojo: las bases creadas antes del rol administrador tienen rol como enum de mysql
    // y no aceptan ADMINISTRADOR, así que se pasa a varchar (en h2 falla y se ignora)
    private void ampliarColumnaRol() {
        try {
            jdbc.execute("ALTER TABLE usuarios MODIFY rol VARCHAR(20) NOT NULL");
        } catch (Exception ignorada) {
            // tabla nueva o base que no es mysql: no hay nada que cambiar
        }
    }
}
