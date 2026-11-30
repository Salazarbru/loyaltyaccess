package com.loyaltyaccess.repository;
import com.loyaltyaccess.entity.PremioLealtad;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface PremioLealtadRepository extends JpaRepository<PremioLealtad,Long> {
    List<PremioLealtad> findByNegocioIdAndActivoTrueOrderByCostoAsc(Long negocioId);
    Optional<PremioLealtad> findByIdAndNegocioIdAndActivoTrue(Long id, Long negocioId);
}
