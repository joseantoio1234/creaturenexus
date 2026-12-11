package com.joseantonio.creaturenexus.services;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.joseantonio.creaturenexus.models.Carta;
import com.joseantonio.creaturenexus.models.Mazo;
import com.joseantonio.creaturenexus.models.MazoForm;
import com.joseantonio.creaturenexus.models.Tipo;
import com.joseantonio.creaturenexus.repositories.CartaRepository;
import com.joseantonio.creaturenexus.repositories.MazoRepository;
import com.joseantonio.creaturenexus.repositories.TipoRepository;

@Service
public class MazoService {

    // Reglas de un mazo válido
    public static final int CARTAS_POR_MAZO = 8;
    public static final int COSTE_MAXIMO = 100;
    public static final int MINIMO_POR_ELEMENTO = 2;

    private final MazoRepository mazoRepository;
    private final CartaRepository cartaRepository;
    private final TipoRepository tipoRepository;

    public MazoService(MazoRepository mazoRepository, CartaRepository cartaRepository,
                       TipoRepository tipoRepository) {
        this.mazoRepository = mazoRepository;
        this.cartaRepository = cartaRepository;
        this.tipoRepository = tipoRepository;
    }

    // ================== CONSULTAS ==================

    public List<Mazo> listarPersonales() {
        return mazoRepository.findByPredefinidoOrderByNombreAsc(false);
    }

    public List<Mazo> listarPredefinidos() {
        return mazoRepository.findByPredefinidoOrderByNombreAsc(true);
    }

    // Todas las cartas, para los checkbox del formulario
    public List<Carta> listarCartasDisponibles() {
        return cartaRepository.findAllByOrderByIdAsc();
    }

    public Mazo buscar(Long id) {
        return mazoRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No existe el mazo " + id));
    }

    // ================== REGLAS DEL MAZO ==================

    // Devuelve la lista de errores (vacía si el mazo es válido)
    public List<String> validar(MazoForm form) {
        List<String> errores = new ArrayList<>();
        List<Long> ids = (form.getCartaIds() == null) ? new ArrayList<>() : form.getCartaIds();

        // 1) Sin cartas repetidas
        Set<Long> idsDistintos = new HashSet<>(ids);
        if (idsDistintos.size() != ids.size()) {
            errores.add("No puedes repetir una carta en el mismo mazo");
        }

        // Cargamos las cartas reales de la base de datos (los ids que no existen se ignoran)
        List<Carta> cartas = cartaRepository.findAllById(idsDistintos);

        // 2) Exactamente 8 cartas
        if (cartas.size() != CARTAS_POR_MAZO) {
            errores.add("El mazo debe tener exactamente " + CARTAS_POR_MAZO
                    + " cartas distintas (has elegido " + cartas.size() + ")");
        }

        // 3) Coste total máximo 100
        int costeTotal = 0;
        for (Carta carta : cartas) {
            costeTotal += carta.getCoste();
        }
        if (costeTotal > COSTE_MAXIMO) {
            errores.add("El coste total es " + costeTotal + " y el máximo es " + COSTE_MAXIMO);
        }

        // 4) Al menos 2 cartas de cada elemento
        for (Tipo tipo : tipoRepository.findAll()) {
            int cantidad = 0;
            for (Carta carta : cartas) {
                if (carta.getTipo().getId().equals(tipo.getId())) {
                    cantidad++;
                }
            }
            if (cantidad < MINIMO_POR_ELEMENTO) {
                errores.add("Necesitas al menos " + MINIMO_POR_ELEMENTO + " cartas de "
                        + tipo.getNombre() + " (tienes " + cantidad + ")");
            }
        }
        return errores;
    }

    // ================== OPERACIONES ==================

    public void crear(MazoForm form) {
        Mazo mazo = new Mazo();
        mazo.setPredefinido(false);           // los mazos que crea el usuario nunca son del ordenador
        copiarDatos(form, mazo);
        mazoRepository.save(mazo);
    }

    public void actualizar(Long id, MazoForm form) {
        Mazo mazo = buscar(id);
        copiarDatos(form, mazo);
        mazoRepository.save(mazo);
    }

    public void eliminar(Long id) {
        mazoRepository.deleteById(id);        // borra el mazo y sus filas de mazo_carta (no las cartas)
    }

    // Rellena el formulario con los datos de un mazo (para editar)
    public MazoForm crearFormulario(Mazo mazo) {
        MazoForm form = new MazoForm();
        form.setNombre(mazo.getNombre());
        List<Long> ids = new ArrayList<>();
        for (Carta carta : mazo.getCartas()) {
            ids.add(carta.getId());
        }
        form.setCartaIds(ids);
        return form;
    }

    private void copiarDatos(MazoForm form, Mazo mazo) {
        mazo.setNombre(form.getNombre().trim());
        mazo.setCartas(new HashSet<>(cartaRepository.findAllById(form.getCartaIds())));
    }
}