package com.gatry.api.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.gatry.api.model.Rol;

/**
 * Gestiona las operaciones de acceso a datos de la entidad Rol.
 */
@Repository
public interface RolRepository extends JpaRepository<Rol, Integer> {

    /**
     * Busca un rol por su nombre.
     */
    Optional<Rol> findByNombreRol(String nombreRol);
}
