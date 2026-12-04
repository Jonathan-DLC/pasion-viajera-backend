package com.pasionviajera.api.repository;

import com.pasionviajera.api.model.Rol;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

public interface RolRepository extends JpaRepository<Rol, Integer> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Rol> findByNombre(String nombre);
}
