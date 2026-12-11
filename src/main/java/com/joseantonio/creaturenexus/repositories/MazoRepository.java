package com.joseantonio.creaturenexus.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.joseantonio.creaturenexus.models.Mazo;

public interface MazoRepository extends JpaRepository<Mazo, Long> {

    List<Mazo> findByPredefinidoOrderByNombreAsc(boolean predefinido);

    boolean existsByCartasId(Long cartaId);
}