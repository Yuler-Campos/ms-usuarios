package com.alertatemp.usuarios.repository;

import com.alertatemp.usuarios.model.CodigoRecuperacion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CodigoRecuperacionRepository extends JpaRepository<CodigoRecuperacion, Long> {

    // el último código sin usar de ese usuario
    Optional<CodigoRecuperacion> findFirstByUsuarioAndUsadoFalseOrderByIdDesc(String usuario);

    List<CodigoRecuperacion> findByUsuarioAndUsadoFalse(String usuario);
}
