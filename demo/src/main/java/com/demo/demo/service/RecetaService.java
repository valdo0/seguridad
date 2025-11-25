package com.demo.demo.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.demo.demo.models.Receta;
import com.demo.demo.repository.RecetaRepository;

import java.util.List;
import java.util.Optional;

import com.demo.demo.dto.ComentarioDTO;
import com.demo.demo.dto.RecetaMediaDTO;
import com.demo.demo.dto.ValoracionDTO;
import com.demo.demo.models.Comentario;
import com.demo.demo.models.RecetaMedia;
import com.demo.demo.models.User;
import com.demo.demo.models.Valoracion;
import com.demo.demo.repository.ComentarioRepository;
import com.demo.demo.repository.RecetaMediaRepository;
import com.demo.demo.repository.UserRepository;
import com.demo.demo.repository.ValoracionRepository;

@Service
@Transactional
public class RecetaService {

    private final RecetaRepository recetaRepository;
    private final RecetaMediaRepository recetaMediaRepository;
    private final ComentarioRepository comentarioRepository;
    private final ValoracionRepository valoracionRepository;
    private final UserRepository userRepository;

    public RecetaService(RecetaRepository recetaRepository,
            RecetaMediaRepository recetaMediaRepository,
            ComentarioRepository comentarioRepository,
            ValoracionRepository valoracionRepository,
            UserRepository userRepository) {
        this.recetaRepository = recetaRepository;
        this.recetaMediaRepository = recetaMediaRepository;
        this.comentarioRepository = comentarioRepository;
        this.valoracionRepository = valoracionRepository;
        this.userRepository = userRepository;
    }

    public List<Receta> listarTodas() {
        return recetaRepository.findAll();
    }

    public List<Receta> listarPopulares() {
        return recetaRepository.findByPopularTrue();
    }

    public Optional<Receta> obtenerPorId(Long id) {
        return recetaRepository.findById(id);
    }

    public Receta guardar(Receta receta) {
        return recetaRepository.save(receta);
    }

    public List<Receta> buscar(String nombre, String tipoCocina, String ingredientes, String pais, String dificultad,
            Boolean popular) {
        if (popular != null)
            return recetaRepository.findByPopularTrue();
        if (nombre != null && !nombre.isEmpty())
            return recetaRepository.findByNombreContainingIgnoreCase(nombre);
        if (tipoCocina != null && !tipoCocina.isEmpty())
            return recetaRepository.findByTipoCocinaContainingIgnoreCase(tipoCocina);
        if (ingredientes != null && !ingredientes.isEmpty())
            return recetaRepository.findByIngredientesContainingIgnoreCase(ingredientes);
        if (pais != null && !pais.isEmpty())
            return recetaRepository.findByPaisOrigenContainingIgnoreCase(pais);
        if (dificultad != null && !dificultad.isEmpty())
            return recetaRepository.findByDificultadContainingIgnoreCase(dificultad);
        return recetaRepository.findAll();
    }

    public void agregarMedia(Long recetaId, List<RecetaMediaDTO> mediaDtos) {
        Receta receta = recetaRepository.findById(recetaId)
                .orElseThrow(() -> new RuntimeException("Receta no encontrada"));

        for (RecetaMediaDTO dto : mediaDtos) {
            RecetaMedia media = new RecetaMedia();
            media.setReceta(receta);
            media.setUrl(dto.getUrl());
            media.setTipo(dto.getTipo());
            recetaMediaRepository.save(media);
        }
    }

    public void agregarComentario(Long recetaId, Integer userId, ComentarioDTO comentarioDTO) {
        Receta receta = recetaRepository.findById(recetaId)
                .orElseThrow(() -> new RuntimeException("Receta no encontrada"));
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        Comentario comentario = new Comentario();
        comentario.setReceta(receta);
        comentario.setUsuario(user);
        comentario.setContenido(comentarioDTO.getContenido());
        comentarioRepository.save(comentario);
    }

    public void agregarValoracion(Long recetaId, Integer userId, ValoracionDTO valoracionDTO) {
        Receta receta = recetaRepository.findById(recetaId)
                .orElseThrow(() -> new RuntimeException("Receta no encontrada"));
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        Valoracion valoracion = new Valoracion();
        valoracion.setReceta(receta);
        valoracion.setUsuario(user);
        valoracion.setPuntuacion(valoracionDTO.getPuntuacion());
        valoracionRepository.save(valoracion);
    }

    public com.demo.demo.dto.RecetaDetalleDTO obtenerDetallePorId(Long id) {
        Receta receta = recetaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Receta no encontrada"));

        com.demo.demo.dto.RecetaDetalleDTO dto = new com.demo.demo.dto.RecetaDetalleDTO();
        dto.setId(receta.getId());
        dto.setNombre(receta.getNombre());
        dto.setTipoCocina(receta.getTipoCocina());
        dto.setIngredientes(receta.getIngredientes());
        dto.setPaisOrigen(receta.getPaisOrigen());
        dto.setDificultad(receta.getDificultad());
        dto.setTiempoCoccion(receta.getTiempoCoccion());
        dto.setInstrucciones(receta.getInstrucciones());
        dto.setImagenUrl(receta.getImagenUrl());
        dto.setPopular(receta.isPopular());

        // Map media
        dto.setMedia(receta.getMedia().stream()
                .map(m -> new com.demo.demo.dto.RecetaDetalleDTO.MediaDTO(m.getId(), m.getUrl(), m.getTipo()))
                .toList());

        // Map comentarios
        dto.setComentarios(receta.getComentarios().stream()
                .map(c -> new com.demo.demo.dto.RecetaDetalleDTO.ComentarioDetalleDTO(
                        c.getId(), c.getContenido(), c.getUsuario().getUsername(), c.getFechaCreacion()))
                .toList());

        // Map valoraciones
        dto.setValoraciones(receta.getValoraciones().stream()
                .map(v -> new com.demo.demo.dto.RecetaDetalleDTO.ValoracionDetalleDTO(
                        v.getId(), v.getPuntuacion(), v.getUsuario().getUsername()))
                .toList());

        return dto;
    }
}
