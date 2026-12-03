package com.loyaltyaccess.repository;
import com.loyaltyaccess.entity.MovimientoLealtad;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
public interface MovimientoLealtadRepository extends JpaRepository<MovimientoLealtad,Long> {
    Optional<MovimientoLealtad> findByNegocioIdAndClaveIdempotencia(Long negocioId, String clave);
    Optional<MovimientoLealtad> findByNegocioIdAndId(Long negocioId, Long id);
    boolean existsByNegocioIdAndMovimientoOriginalId(Long negocioId, Long movimientoOriginalId);
    java.util.List<MovimientoLealtad> findByNegocioIdOrderByFechaDesc(Long negocioId);
    Optional<MovimientoLealtad> findFirstByNegocioIdAndTarjetaIdAndTipoOrderByFechaDesc(
            Long negocioId, Long tarjetaId, String tipo);
}
