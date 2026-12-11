package com.pasionviajera.api.Service;

import com.pasionviajera.api.Dto.DestinoRequest;
import com.pasionviajera.api.Dto.DestinoResponse;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import com.pasionviajera.api.model.Destino;
import com.pasionviajera.api.repository.DestinoRepository;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.List;
import java.util.UUID;
import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.MemoryCacheImageInputStream;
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
        destinos.save(destino);
        guardarImagen(destino, datos, null);
        return aRespuesta(destino);
    }

    @Transactional
    public DestinoResponse actualizar(Integer id, DestinoRequest datos) {
        Destino destino = buscarParaActualizar(id);
        String imagenAnterior = destino.getImagenUrl();
        destino.actualizar(datos.nombre().strip(), datos.pais().strip(), datos.ciudad().strip(),
                datos.descripcion(), datos.imagenUrl(), datos.activo());
        guardarImagen(destino, datos, imagenAnterior);
        return aRespuesta(destino);
    }

    @Transactional
    public void desactivar(Integer id) {
        buscarParaActualizar(id).desactivar();
    }

    public Optional<byte[]> buscarImagen(Integer id) {
        return destinos.buscarImagen(id);
    }

    private void guardarImagen(Destino destino, DestinoRequest datos, String anterior) {
        String url = datos.imagenUrl();
        if (datos.imagenArchivo() != null) {
            if (url != null && !url.isBlank()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Elige una foto o un enlace de imagen.");
            }
            validarFoto(datos.imagenArchivo());
            destinos.guardarImagen(destino.getId(), datos.imagenArchivo());
            // Cambiar la versión evita que el navegador siga mostrando la foto anterior.
            destino.cambiarImagen("/api/destinos/" + destino.getId() + "/imagen?v=" + UUID.randomUUID());
        } else if (url != null && url.startsWith("/")) {
            if (!url.equals(anterior)) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "La foto cambió. Recarga el destino antes de editarlo.");
            }
        } else if (anterior != null && anterior.startsWith("/")) {
            destinos.guardarImagen(destino.getId(), null);
        }
    }

    private void validarFoto(byte[] datos) {
        ImageReader lector = ImageIO.getImageReadersByFormatName("JPEG").next();
        try (var entrada = new MemoryCacheImageInputStream(new ByteArrayInputStream(datos))) {
            lector.setInput(entrada);
            if (lector.getWidth(0) > 1600 || lector.getHeight(0) > 1600) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La foto debe medir hasta 1600 píxeles por lado.");
            }
            lector.read(0);
        } catch (IOException | IllegalArgumentException error) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La foto recibida debe ser un JPEG válido.");
        } finally {
            lector.dispose();
        }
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
