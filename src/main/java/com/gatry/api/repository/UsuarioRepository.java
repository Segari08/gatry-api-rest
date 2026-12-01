package com.gatry.api.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.gatry.api.model.Usuario;

/**
 * Gestiona las operaciones de acceso a datos de la entidad Usuario.
 */
@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Integer> {

    /**
     * Busca un usuario por su nombre de usuario.
     */
    Optional<Usuario> findByNombreUsuario(String nombreUsuario);

    /**
     * Comprueba si un nombre de usuario ya está registrado.
     */
    boolean existsByNombreUsuario(String nombreUsuario);
}
