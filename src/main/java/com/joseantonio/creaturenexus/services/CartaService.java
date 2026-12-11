package com.joseantonio.creaturenexus.services;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import com.joseantonio.creaturenexus.models.Carta;
import com.joseantonio.creaturenexus.models.CartaForm;
import com.joseantonio.creaturenexus.models.Tipo;
import com.joseantonio.creaturenexus.repositories.CartaRepository;
import com.joseantonio.creaturenexus.repositories.MazoRepository;
import com.joseantonio.creaturenexus.repositories.TipoRepository;

@Service
public class CartaService {

    private static final long TAMANO_MAXIMO = 1024 * 1024;          // 1 MB
    private static final Path CARPETA_UPLOADS = Path.of("uploads");  // carpeta de imágenes subidas

    private final CartaRepository cartaRepository;
    private final MazoRepository mazoRepository;
    private final TipoRepository tipoRepository;

    public CartaService(CartaRepository cartaRepository, MazoRepository mazoRepository,
                        TipoRepository tipoRepository) {
        this.cartaRepository = cartaRepository;
        this.mazoRepository = mazoRepository;
        this.tipoRepository = tipoRepository;
    }

    // ================== CONSULTAS ==================

    public List<Carta> listar(String tipo) {
        if (tipo == null || tipo.isBlank()) {
            return cartaRepository.findAllByOrderByIdAsc();
        }
        return cartaRepository.findByTipoNombreOrderByIdAsc(tipo);
    }

    public long contarTodas() {
        return cartaRepository.count();
    }

    public List<Tipo> listarTipos() {
        return tipoRepository.findAll();
    }

    // Busca una carta por id; si no existe -> error 404
    public Carta buscar(Long id) {
        return cartaRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe la carta " + id));
    }

    // ¿Está la carta en algún mazo? Entonces no se puede editar ni borrar
    public boolean estaEnUso(Long cartaId) {
        return mazoRepository.existsByCartasId(cartaId);
    }

    public Set<Long> idsEnUso(List<Carta> cartas) {
        Set<Long> ids = new HashSet<>();
        for (Carta carta : cartas) {
            if (estaEnUso(carta.getId())) {
                ids.add(carta.getId());
            }
        }
        return ids;
    }

    // ================== VALIDACIONES EXTRA ==================

    // ¿Existe ya otra carta con ese nombre? (idExcluir = la propia carta al editar)
    public boolean existeNombre(String nombre, Long idExcluir) {
        if (nombre == null) return false;
        if (idExcluir == null) {
            return cartaRepository.existsByNombreIgnoreCase(nombre.trim());
        }
        return cartaRepository.existsByNombreIgnoreCaseAndIdNot(nombre.trim(), idExcluir);
    }

    // Devuelve un mensaje de error, o null si la imagen es válida (o no se ha subido)
    public String validarImagen(MultipartFile archivo) {
        if (archivo == null || archivo.isEmpty()) {
            return null;    // es opcional
        }
        String tipo = archivo.getContentType();
        if (!"image/jpeg".equals(tipo) && !"image/png".equals(tipo)) {
            return "La imagen debe ser JPG o PNG";
        }
        if (archivo.getSize() > TAMANO_MAXIMO) {
            return "La imagen no puede superar 1 MB";
        }
        return null;
    }

    // ================== OPERACIONES ==================

    public void crear(CartaForm form) {
        Carta carta = new Carta();
        copiarDatos(form, carta);

        if (tieneArchivo(form.getImagenArchivo())) {
            carta.setImagen(guardarImagen(form.getImagenArchivo()));
        } else {
            carta.setImagen(imagenPorDefecto(carta.getTipo()));   // sin imagen -> la del elemento
        }
        cartaRepository.save(carta);
    }

    public void actualizar(Long id, CartaForm form) {
        Carta carta = buscar(id);
        boolean teniaImagenPorDefecto = carta.getImagen().startsWith("/img/criaturas/imagen-defecto-");
        copiarDatos(form, carta);

        if (tieneArchivo(form.getImagenArchivo())) {
            carta.setImagen(guardarImagen(form.getImagenArchivo()));     // imagen nueva
        } else if (teniaImagenPorDefecto) {
            carta.setImagen(imagenPorDefecto(carta.getTipo()));        // por si cambió el elemento
        }
        // si tenía una imagen propia y no se sube otra, se conserva la que tenía
        cartaRepository.save(carta);
    }

    public void eliminar(Long id) {
        cartaRepository.deleteById(id);
    }

    // Rellena un formulario con los datos de una carta (para editar)
    public CartaForm crearFormulario(Carta carta) {
        CartaForm form = new CartaForm();
        form.setNombre(carta.getNombre());
        form.setTipoId(carta.getTipo().getId());
        form.setAtaque(carta.getAtaque());
        form.setDefensa(carta.getDefensa());
        return form;
    }

    // ================== MÉTODOS PRIVADOS ==================

    private void copiarDatos(CartaForm form, Carta carta) {
        Tipo tipo = tipoRepository.findById(form.getTipoId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Elemento no válido"));
        carta.setNombre(form.getNombre().trim());
        carta.setTipo(tipo);
        carta.setAtaque(form.getAtaque());
        carta.setDefensa(form.getDefensa());
    }

    private boolean tieneArchivo(MultipartFile archivo) {
        return archivo != null && !archivo.isEmpty();
    }

    // Fuego -> /img/criaturas/imagen-defecto-fuego.webp
    private String imagenPorDefecto(Tipo tipo) {
        return "/img/criaturas/imagen-defecto-" + tipo.getNombre().toLowerCase() + ".webp";
    }

    // Guarda el archivo en la carpeta uploads con un nombre único y devuelve su URL
    private String guardarImagen(MultipartFile archivo) {
        try {
            Files.createDirectories(CARPETA_UPLOADS);
            String extension = "image/png".equals(archivo.getContentType()) ? ".png" : ".jpg";
            String nombreArchivo = UUID.randomUUID() + extension;
            Files.copy(archivo.getInputStream(), CARPETA_UPLOADS.resolve(nombreArchivo),
                    StandardCopyOption.REPLACE_EXISTING);
            return "/uploads/" + nombreArchivo;
        } catch (IOException e) {
            throw new RuntimeException("No se ha podido guardar la imagen", e);
        }
    }
}