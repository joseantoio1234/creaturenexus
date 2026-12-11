package com.joseantonio.creaturenexus.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.joseantonio.creaturenexus.models.Partida;

public interface PartidaRepository extends JpaRepository<Partida, Long> {

    List<Partida> findAllByOrderByFechaDesc();

    List<Partida> findByRondasOrderByFechaDesc(Integer rondas);
}