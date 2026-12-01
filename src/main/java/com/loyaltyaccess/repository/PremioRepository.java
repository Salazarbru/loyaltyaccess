package com.loyaltyaccess.repository;

import com.loyaltyaccess.entity.Premio;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;

public interface PremioRepository extends JpaRepository<Premio, Long> {

    Optional<Premio> findByIdAndNegocioId(Long id, Long negocioId);

    List<Premio> findByNegocioId(Long negocioId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        select p from Premio p
        where p.id = :premioId
          and p.negocioId = :negocioId
    """)
    Optional<Premio> bloquear(
            @Param("premioId") Long premioId,
            @Param("negocioId") Long negocioId
    );

    List<Premio> findByNegocioIdAndActivoTrue(Long negocioId);
}
