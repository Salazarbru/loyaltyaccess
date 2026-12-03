package com.loyaltyaccess.repository;

import com.loyaltyaccess.entity.TarjetaCliente;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;

public interface TarjetaClienteRepository extends JpaRepository<TarjetaCliente, Long> {
    Optional<TarjetaCliente> findByCodigoCorto(String codigoCorto);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select t from TarjetaCliente t where t.negocioId = :negocioId and t.id = :tarjetaId")
    Optional<TarjetaCliente> bloquear(@Param("negocioId") Long negocioId, @Param("tarjetaId") Long tarjetaId);
    Optional<TarjetaCliente> findByNegocioIdAndCodigoQr(Long negocioId, String codigoQr);
    Optional<TarjetaCliente> findByNegocioIdAndCodigoCorto(Long negocioId, String codigoCorto);
    java.util.List<TarjetaCliente> findByNegocioId(Long negocioId);
    boolean existsByNegocioIdAndTelefono(Long negocioId, String telefono);
    boolean existsByCodigoCorto(String codigoCorto);
    boolean existsByCodigoQr(String codigoQr);
    Optional<TarjetaCliente> findFirstByNegocioIdAndTelefono(Long negocioId, String telefono);
}
