package com.joseantonio.creaturenexus.services;

import com.joseantonio.creaturenexus.models.*;
import com.joseantonio.creaturenexus.repositories.MazoRepository;
import com.joseantonio.creaturenexus.repositories.PartidaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

@Service
public class PartidaService {

    public static final int CARTAS_EN_MANO = 3;
    public static final int BONUS_ELEMENTO = 3;
    public static final List<Integer> RONDAS_PERMITIDAS = List.of(3, 5, 7);

    private final MazoRepository mazoRepository;
    private final PartidaRepository partidaRepository;
    private final Random random = new Random();

    public PartidaService(MazoRepository mazoRepository, PartidaRepository partidaRepository) {
        this.mazoRepository = mazoRepository;
        this.partidaRepository = partidaRepository;
    }

    // ================== ANTES DE EMPEZAR ==================

    public List<Mazo> listarMazosJugador() {
        return mazoRepository.findByPredefinidoOrderByNombreAsc(false);
    }

    // Solo se puede jugar 3, 5 o 7 rondas
    public boolean rondasValidas(Integer rondas) {
        return rondas != null && RONDAS_PERMITIDAS.contains(rondas);
    }

    // El mazo tiene que existir, ser del jugador (no del ordenador) y tener 8 cartas
    public boolean esMazoDelJugador(Long mazoId) {
        if (mazoId == null) return false;
        return mazoRepository.findById(mazoId)
                .map(m -> !m.isPredefinido() && m.getCartas().size() == MazoService.CARTAS_POR_MAZO)
                .orElse(false);
    }

    // ================== EMPEZAR LA PARTIDA ==================

    @Transactional(readOnly = true)
    public PartidaEnCurso iniciar(String alias, Long mazoId, int rondas) {
        Mazo mazoJugador = mazoRepository.findById(mazoId).orElseThrow();

        // El ordenador elige uno de sus mazos al azar
        List<Mazo> mazosOrdenador = mazoRepository.findByPredefinidoOrderByNombreAsc(true);
        Mazo mazoRival = mazosOrdenador.get(random.nextInt(mazosOrdenador.size()));

        PartidaEnCurso partida = new PartidaEnCurso();
        partida.setAlias(alias.trim());
        partida.setNombreMazoJugador(mazoJugador.getNombre());
        partida.setNombreMazoRival(mazoRival.getNombre());
        partida.setRondas(rondas);

        // Barajamos las cartas del jugador y repartimos la mano de 3
        List<Carta> cartasJugador = new ArrayList<>(mazoJugador.getCartas());
        Collections.shuffle(cartasJugador);
        partida.getPorRepartir().addAll(cartasJugador);
        reponerMano(partida);

        // Las cartas del ordenador (elegirá una al azar en cada ronda)
        partida.getCartasRival().addAll(mazoRival.getCartas());
        return partida;
    }

    // ================== JUGAR UNA RONDA ==================

    public void jugarRonda(PartidaEnCurso partida, Long cartaId, int ronda) {
        // Controles: no se puede jugar si ya terminó, ni repetir una ronda, ni usar una carta que no está en la mano
        if (partida.isTerminada()) {
            throw new IllegalStateException("La partida ya ha terminado");
        }
        if (ronda != partida.getRondaActual()) {
            throw new IllegalStateException("Esa ronda ya se ha jugado");
        }
        Carta cartaJugador = null;
        for (Carta carta : partida.getMano()) {
            if (carta.getId().equals(cartaId)) {
                cartaJugador = carta;
            }
        }
        if (cartaJugador == null) {
            throw new IllegalStateException("Esa carta no está en tu mano");
        }

        // La carta del jugador pasa de la mano a los descartes
        partida.getMano().remove(cartaJugador);
        partida.getDescartes().add(cartaJugador);

        // El ordenador saca al azar una carta que no haya usado (se quita de su lista)
        int indice = random.nextInt(partida.getCartasRival().size());
        Carta cartaRival = partida.getCartasRival().remove(indice);

        // Se resuelve el combate y se actualiza el marcador
        ResultadoRonda resultado = resolverCombate(ronda, cartaJugador, cartaRival);
        partida.setUltimaRonda(resultado);
        partida.getResultadosRondas().add(resultado.getResultado());

        if (resultado.getResultado().equals("GANADA")) {
            partida.setVictoriasJugador(partida.getVictoriasJugador() + 1);
        } else if (resultado.getResultado().equals("PERDIDA")) {
            partida.setVictoriasRival(partida.getVictoriasRival() + 1);
        } else {
            partida.setEmpates(partida.getEmpates() + 1);
        }

        // ¿Era la última ronda?
        if (ronda == partida.getRondas()) {
            partida.setTerminada(true);
            guardarResultado(partida);        // solo las terminadas se guardan, y una sola vez
        } else {
            partida.setRondaActual(ronda + 1);
            reponerMano(partida);
        }
    }

    // ================== REGLAS DE COMBATE ==================
    // 1) Ventaja de elemento: Fuego > Planta > Agua > Fuego. Quien tiene ventaja suma +3 al ataque.
    // 2) Margen = ataque (con bonus) - defensa del rival.
    // 3) Gana el mayor margen. Si son iguales, empate.

    public ResultadoRonda resolverCombate(int ronda, Carta jugador, Carta rival) {
        List<String> explicacion = new ArrayList<>();
        int ataqueJugador = jugador.getAtaque();
        int ataqueRival = rival.getAtaque();

        // 1) Ventaja de elemento
        if (tieneVentaja(jugador, rival)) {
            ataqueJugador += BONUS_ELEMENTO;
            explicacion.add(jugador.getTipo().getNombre() + " gana a " + rival.getTipo().getNombre()
                    + ": " + jugador.getNombre() + " suma +" + BONUS_ELEMENTO + " al ataque.");
        } else if (tieneVentaja(rival, jugador)) {
            ataqueRival += BONUS_ELEMENTO;
            explicacion.add(rival.getTipo().getNombre() + " gana a " + jugador.getTipo().getNombre()
                    + ": " + rival.getNombre() + " suma +" + BONUS_ELEMENTO + " al ataque.");
        } else {
            explicacion.add("Ninguna criatura tiene ventaja de elemento.");
        }

        // 2) Márgenes
        int margenJugador = ataqueJugador - rival.getDefensa();
        int margenRival = ataqueRival - jugador.getDefensa();
        explicacion.add(jugador.getNombre() + ": ataque " + ataqueJugador + " − defensa rival "
                + rival.getDefensa() + " = " + margenJugador);
        explicacion.add(rival.getNombre() + ": ataque " + ataqueRival + " − defensa rival "
                + jugador.getDefensa() + " = " + margenRival);

        // 3) Resultado
        String resultado;
        if (margenJugador > margenRival) {
            resultado = "GANADA";
            explicacion.add("Gana " + jugador.getNombre() + " por tener mayor margen ("
                    + margenJugador + " frente a " + margenRival + ").");
        } else if (margenJugador < margenRival) {
            resultado = "PERDIDA";
            explicacion.add("Gana " + rival.getNombre() + " por tener mayor margen ("
                    + margenRival + " frente a " + margenJugador + ").");
        } else {
            resultado = "EMPATE";
            explicacion.add("Los dos márgenes son iguales (" + margenJugador + "): la ronda es un empate.");
        }
        return new ResultadoRonda(ronda, jugador, rival, resultado, explicacion);
    }

    // ¿El elemento de "a" gana al elemento de "b"?
    private boolean tieneVentaja(Carta a, Carta b) {
        String tipoA = a.getTipo().getNombre();
        String tipoB = b.getTipo().getNombre();
        return (tipoA.equals("Fuego") && tipoB.equals("Planta"))
            || (tipoA.equals("Planta") && tipoB.equals("Agua"))
            || (tipoA.equals("Agua") && tipoB.equals("Fuego"));
    }

    // ================== HISTORIAL ==================

    // Todas las partidas terminadas (rondas = null) o solo las de 3, 5 o 7 rondas, de la más reciente a la más antigua
    public List<Partida> listarHistorial(Integer rondas) {
        if (rondas == null) {
            return partidaRepository.findAllByOrderByFechaDesc();
        }
        return partidaRepository.findByRondasOrderByFechaDesc(rondas);
    }

    // ================== AUXILIARES ==================

    // Rellena la mano hasta 3 cartas, si quedan cartas por repartir
    private void reponerMano(PartidaEnCurso partida) {
        while (partida.getMano().size() < CARTAS_EN_MANO && !partida.getPorRepartir().isEmpty()) {
            partida.getMano().add(partida.getPorRepartir().remove(0));
        }
    }

    // Guarda en MySQL la partida terminada (con los nombres de los mazos copiados como texto)
    private void guardarResultado(PartidaEnCurso enCurso) {
        Partida partida = new Partida();
        partida.setFecha(LocalDateTime.now());
        partida.setAlias(enCurso.getAlias());
        partida.setMazoJugador(enCurso.getNombreMazoJugador());
        partida.setMazoRival(enCurso.getNombreMazoRival());
        partida.setRondas(enCurso.getRondas());
        partida.setVictoriasJugador(enCurso.getVictoriasJugador());
        partida.setVictoriasRival(enCurso.getVictoriasRival());
        partida.setEmpates(enCurso.getEmpates());
        partida.setResultado(enCurso.getResultadoFinal());
        partidaRepository.save(partida);
    }
}
