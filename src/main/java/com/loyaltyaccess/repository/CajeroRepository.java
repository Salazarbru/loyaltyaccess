package com.loyaltyaccess.repository;

import com.loyaltyaccess.entity.Cajero;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CajeroRepository extends JpaRepository<Cajero, Long> {
	List<Cajero> findByNegocioIdOrderByNombreAsc(Long negocioId);
	Optional<Cajero> findByIdAndNegocioId(Long id, Long negocioId);
	List<Cajero> findByNegocioIdAndActivoTrue(Long negocioId);
}
