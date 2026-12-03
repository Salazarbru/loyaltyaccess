package com.loyaltyaccess.plantilla;

import com.loyaltyaccess.regla.ReglaAcumulacion;
import com.loyaltyaccess.regla.ReglaPorMonto;
import com.loyaltyaccess.regla.ReglaPorVisita;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/plantillas")
public class PlantillaController {
    private final com.loyaltyaccess.service.AutenticacionProvisionalService auth;

    public record SolicitudPlantilla(
            String codigo,
            String nombre,
            TipoReglaPlantilla tipo,
            String parametrosJson,
            Boolean activa
    ) {}

    public record SolicitudAplicarPlantilla(
            String codigoPlantilla,
            Integer sellosPorVisita,
            Integer metaSellos,
            BigDecimal montoPorPunto,
            Integer topePorCompra
    ) {}

    private final PlantillaRepository plantillaRepository;
    private final FabricaReglas fabricaReglas;

    public PlantillaController(PlantillaRepository plantillaRepository, FabricaReglas fabricaReglas,
            com.loyaltyaccess.service.AutenticacionProvisionalService auth) {
        this.auth = auth;
        this.plantillaRepository = plantillaRepository;
        this.fabricaReglas = fabricaReglas;
    }

    private String normalizarRol(String rolHeader) {
        if (rolHeader == null || rolHeader.isBlank()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Rol no autorizado");
        }
        return rolHeader.trim().toUpperCase();
    }

    private void exigirAdmin(String rolHeader) {
        String rol = normalizarRol(rolHeader);
        if (!"ADMIN_PLATAFORMA".equals(rol)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Solo el administrador de la plataforma puede gestionar plantillas");
        }
    }

    private void exigirDuenoOAdmin(String rolHeader) {
        String rol = normalizarRol(rolHeader);
        if (!"DUENO".equals(rol) && !"ADMIN_PLATAFORMA".equals(rol)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Acceso denegado para consultar plantillas");
        }
    }

    @GetMapping
    public List<Plantilla> listar(@RequestHeader(value = "X-Operador-Token", required = false) String token) {
        exigirDuenoOAdmin(auth.rolDe(token));
        return plantillaRepository.findAll();
    }

    @GetMapping("/{codigo}")
    public Plantilla obtenerPorCodigo(
            @PathVariable String codigo,
            @RequestHeader(value = "X-Operador-Token", required = false) String token
    ) {
        exigirDuenoOAdmin(auth.rolDe(token));
        return plantillaRepository.findByCodigoIgnoreCase(codigo)
                .orElseThrow(() -> new PlantillaNoEncontradaException("Plantilla no encontrada: " + codigo));
    }

    @PostMapping
    public ResponseEntity<Plantilla> crear(
            @Valid @RequestBody SolicitudPlantilla solicitud,
            @RequestHeader(value = "X-Operador-Token", required = false) String token
    ) {
        exigirAdmin(auth.rolDe(token));
        Plantilla nueva = new Plantilla(
                solicitud.codigo(),
                solicitud.nombre(),
                solicitud.tipo(),
                solicitud.parametrosJson(),
                solicitud.activa() == null || solicitud.activa()
        );
        Plantilla guardada = plantillaRepository.save(nueva);
        return ResponseEntity.status(HttpStatus.CREATED).body(guardada);
    }

    @PutMapping("/{id}")
    public Plantilla actualizar(
            @PathVariable Long id,
            @Valid @RequestBody SolicitudPlantilla solicitud,
            @RequestHeader(value = "X-Operador-Token", required = false) String token
    ) {
        exigirAdmin(auth.rolDe(token));
        Plantilla existente = plantillaRepository.findById(id)
                .orElseThrow(() -> new PlantillaNoEncontradaException("Plantilla no encontrada con id: " + id));

        if (solicitud.codigo() != null && !solicitud.codigo().isBlank()) {
            existente.setCodigo(solicitud.codigo());
        }
        if (solicitud.nombre() != null && !solicitud.nombre().isBlank()) {
            existente.setNombre(solicitud.nombre());
        }
        if (solicitud.tipo() != null) {
            existente.setTipo(solicitud.tipo());
        }
        if (solicitud.parametrosJson() != null && !solicitud.parametrosJson().isBlank()) {
            existente.setParametrosJson(solicitud.parametrosJson());
        }
        if (solicitud.activa() != null) {
            existente.setActiva(solicitud.activa());
        }
        return plantillaRepository.save(existente);
    }

    @PostMapping("/configurar-regla")
    public Map<String, Object> configurarReglaDesdePlantilla(
            @RequestBody SolicitudAplicarPlantilla solicitud,
            @RequestHeader(value = "X-Operador-Token", required = false) String token
    ) {
        exigirDuenoOAdmin(auth.rolDe(token));
        Plantilla base = plantillaRepository.findByCodigoIgnoreCase(solicitud.codigoPlantilla())
                .orElseThrow(() -> new PlantillaNoEncontradaException("Plantilla no encontrada: " + solicitud.codigoPlantilla()));

        ReglaAcumulacion regla;
        if (base.getTipo() == TipoReglaPlantilla.VISITA) {
            ReglaPorVisita porDefecto = (ReglaPorVisita) fabricaReglas.construirReglaDesdeEntidad(base);
            int sellos = solicitud.sellosPorVisita() != null ? solicitud.sellosPorVisita() : porDefecto.getSellosPorVisita();
            int meta = solicitud.metaSellos() != null ? solicitud.metaSellos() : porDefecto.getMetaSellos();
            regla = new ReglaPorVisita(sellos, meta);
        } else {
            ReglaPorMonto porDefecto = (ReglaPorMonto) fabricaReglas.construirReglaDesdeEntidad(base);
            BigDecimal monto = solicitud.montoPorPunto() != null ? solicitud.montoPorPunto() : porDefecto.getMontoPorPunto();
            Integer tope = solicitud.topePorCompra() != null ? solicitud.topePorCompra() : porDefecto.getTopePorCompra();
            regla = new ReglaPorMonto(monto, tope);
        }

        return Map.of(
                "plantillaBase", base.getCodigo(),
                "claseReglaGenerada", regla.getClass().getSimpleName()
        );
    }

    @ExceptionHandler(PlantillaNoEncontradaException.class)
public ResponseEntity<Map<String, String>> manejarNoEncontrada(
        PlantillaNoEncontradaException ex) {

    return ResponseEntity.status(HttpStatus.NOT_FOUND)
            .body(Map.of("error", ex.getMessage()));
}
}
