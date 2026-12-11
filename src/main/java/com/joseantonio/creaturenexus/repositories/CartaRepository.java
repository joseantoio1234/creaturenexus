package com.joseantonio.creaturenexus.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.joseantonio.creaturenexus.models.Carta;

public interface CartaRepository extends JpaRepository<Carta, Long> {

    List<Carta> findAllByOrderByIdAsc();

    List<Carta> findByTipoNombreOrderByIdAsc(String nombre);

    boolean existsByNombreIgnoreCase(String nombre);

    boolean existsByNombreIgnoreCaseAndIdNot(String nombre, Long id);
}