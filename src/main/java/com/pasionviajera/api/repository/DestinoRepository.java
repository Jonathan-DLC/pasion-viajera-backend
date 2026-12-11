package com.pasionviajera.api.repository;

import com.pasionviajera.api.model.Destino;

import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface DestinoRepository extends JpaRepository<Destino, Integer> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select d from Destino d where d.id = :id")
    Optional<Destino> buscarParaActualizar(@Param("id") Integer id);

    // La lista del catálogo solo necesita la URL. Los bytes se consultan al pedir la foto.
    @Query(value = "SELECT imagen_datos FROM destinos WHERE id_destino = :id AND activo = true", nativeQuery = true)
    Optional<byte[]> buscarImagen(@Param("id") Integer id);

    @Modifying
    @Query(value = "UPDATE destinos SET imagen_datos = :datos WHERE id_destino = :id", nativeQuery = true)
    void guardarImagen(@Param("id") Integer id, @Param("datos") byte[] datos);

    List<Destino> findByActivoTrueOrderByNombreAsc();
    Optional<Destino> findByIdAndActivoTrue(Integer id);
}
