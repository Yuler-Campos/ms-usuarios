package com.alertatemp.usuarios.repository;

import com.alertatemp.usuarios.model.Rol;
import com.alertatemp.usuarios.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface UsuarioRepository extends JpaRepository<Usuario, String> {

    List<Usuario> findByRolOrderByNombre(Rol rol);

    List<Usuario> findAllByOrderByUsuario();
}
