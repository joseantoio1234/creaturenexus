package com.joseantonio.creaturenexus.repositories;

import com.joseantonio.creaturenexus.models.Tipo;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TipoRepository extends JpaRepository<Tipo, Long> {
}