package com.pasionviajera.api.Service;

import com.pasionviajera.api.Dto.DestinoResponse;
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

    private DestinoResponse aRespuesta(Destino destino) {
        return new DestinoResponse(
                destino.getId(), destino.getNombre(), destino.getPais(),
                destino.getCiudad(), destino.getDescripcion(), destino.getImagenUrl(),
                destino.getActivo()
        );
    }
}
