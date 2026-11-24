package cl.duoc.msReportes.repository;

import cl.duoc.msReportes.model.EstadoReporte;
import cl.duoc.msReportes.model.Reporte;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ReporteRepository extends JpaRepository<Reporte, Long> {

    Optional<Reporte> findByFolio(String folio);

    boolean existsByFolio(String folio);

    List<Reporte> findAllByOrderByFechaReporteDescIdDesc();

    List<Reporte> findByUsuarioIdOrderByFechaReporteDescIdDesc(Long usuarioId);

    long countByEstado(EstadoReporte estado);
}
