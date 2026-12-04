package com.pasionviajera.api.Service;

import com.pasionviajera.api.Dto.PaqueteRequest;
import com.pasionviajera.api.Dto.PaqueteResponse;
import com.pasionviajera.api.model.Destino;
import com.pasionviajera.api.model.PaqueteViaje;
import com.pasionviajera.api.repository.PaqueteRepository;
import java.util.List;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class PaqueteService {
    private final PaqueteRepository paquetes;
    private final DestinoService destinos;

    public PaqueteService(PaqueteRepository paquetes, DestinoService destinos) {
        this.paquetes = paquetes;
        this.destinos = destinos;
    }

    @Transactional(readOnly = true)
    public List<PaqueteResponse> listar() {
        return paquetes.findByDestinoActivoTrueOrderByTituloAsc().stream().map(PaqueteResponse::desde).toList();
    }

    @Transactional(readOnly = true)
    public PaqueteResponse buscar(Integer id) {
        return paquetes.findByIdAndDestinoActivoTrue(id).map(PaqueteResponse::desde)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Paquete no disponible."));
    }

    @Transactional
    public PaqueteResponse crear(PaqueteRequest datos) {
        Destino destino = destinos.encontrar(datos.destinoId());
        PaqueteViaje paquete = new PaqueteViaje(destino, datos.titulo().strip(), datos.descripcion(),
                datos.precioPorPersona(), datos.duracionDias(), datos.cuposDisponibles());
        return PaqueteResponse.desde(paquetes.save(paquete));
    }

    @Transactional
    public PaqueteResponse actualizar(Integer id, PaqueteRequest datos) {
        PaqueteViaje paquete = buscarParaActualizar(id);
        paquete.actualizar(destinos.encontrar(datos.destinoId()), datos.titulo().strip(), datos.descripcion(),
                datos.precioPorPersona(), datos.duracionDias(), datos.cuposDisponibles());
        return PaqueteResponse.desde(paquete);
    }

    @Transactional
    public void eliminar(Integer id) {
        PaqueteViaje paquete = buscarParaActualizar(id);
        try {
            paquetes.delete(paquete);
            paquetes.flush();
        } catch (DataIntegrityViolationException error) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "El paquete tiene reservas asociadas.");
        }
    }

    PaqueteViaje buscarParaActualizar(Integer id) {
        return paquetes.buscarParaActualizar(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Paquete inexistente."));
    }
}
