package com.pasionviajera.api.repository;

import com.pasionviajera.api.model.MensajeContacto;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ContactoRepository extends JpaRepository<MensajeContacto, Integer> {
    List<MensajeContacto> findAllByOrderByIdDesc();
}
