package com.pasionviajera.api.Service;

import com.pasionviajera.api.Dto.DestinoRequest;
import com.pasionviajera.api.Dto.DestinoResponse;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import com.pasionviajera.api.model.Destino;
import com.pasionviajera.api.repository.DestinoRepository;

import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;

@Service
public class DestinoService {
    private final DestinoRepository destinos;

    public DestinoService(DestinoRepository destinos) {
        this.destinos = destinos;
    }

    public List<DestinoResponse> listarActivos() {
        return destinos.findByActivoTrueOrderByNombreAsc().stream().map(this::aRespuesta).toList();
    }

    public Optional<DestinoResponse> buscarActivo(Integer id) {
        return destinos.findByIdAndActivoTrue(id).map(this::aRespuesta);
    }

    @Transactional
    public DestinoResponse crear(DestinoRequest datos) {
        Destino destino = new Destino(datos.nombre().strip(), datos.pais().strip(), datos.ciudad().strip(),
                datos.descripcion(), datos.imagenUrl());
        if (Boolean.FALSE.equals(datos.activo())) {
            destino.desactivar();
        }
        return aRespuesta(destinos.save(destino));
    }

    @Transactional
    public DestinoResponse actualizar(Integer id, DestinoRequest datos) {
        Destino destino = buscarParaActualizar(id);
        destino.actualizar(datos.nombre().strip(), datos.pais().strip(), datos.ciudad().strip(),
                datos.descripcion(), datos.imagenUrl(), datos.activo());
        return aRespuesta(destino);
    }

    @Transactional
    public void desactivar(Integer id) {
        buscarParaActualizar(id).desactivar();
    }

    Destino encontrar(Integer id) {
        return destinos.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Destino inexistente."));
    }

    private Destino buscarParaActualizar(Integer id) {
        return destinos.buscarParaActualizar(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Destino inexistente."));
    }

    private DestinoResponse aRespuesta(Destino destino) {
        return new DestinoResponse(
                destino.getId(), destino.getNombre(), destino.getPais(),
                destino.getCiudad(), destino.getDescripcion(), destino.getImagenUrl(),
                destino.getActivo()
        );
    }
}
