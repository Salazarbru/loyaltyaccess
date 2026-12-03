package com.loyaltyaccess.repository;

import com.loyaltyaccess.entity.ProgramaLealtad;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ProgramaLealtadRepository extends JpaRepository<ProgramaLealtad, Long> {
    Optional<ProgramaLealtad> findByNegocioId(Long negocioId);
}
