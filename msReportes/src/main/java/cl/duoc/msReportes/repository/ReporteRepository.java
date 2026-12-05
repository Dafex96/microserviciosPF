package cl.duoc.msReportes.repository;

import cl.duoc.msReportes.model.EstadoReporte;
import cl.duoc.msReportes.model.Reporte;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ReporteRepository extends JpaRepository<Reporte, Long> {

    Optional<Reporte> findByFolio(String folio);

    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @org.springframework.data.jpa.repository.Query("select r from Reporte r where r.folio = :folio")
    Optional<Reporte> bloquearPorFolio(String folio);

    boolean existsByFolio(String folio);

    List<Reporte> findAllByOrderByFechaReporteDescIdDesc();

    List<Reporte> findByUsuarioIdOrderByFechaReporteDescIdDesc(Long usuarioId);

    @org.springframework.data.jpa.repository.Query("""
            select r from Reporte r where lower(r.empresa) = lower(:empresa)
                and (:usuarioId is null or r.usuarioId = :usuarioId)
                and (:estado is null or r.estado = :estado)
            order by r.fechaReporte desc, r.id desc
            """)
    List<Reporte> listarEmpresa(String empresa, Long usuarioId, EstadoReporte estado);

    long countByEstadoAndEmpresaIgnoreCase(EstadoReporte estado, String empresa);

    long countByEstado(EstadoReporte estado);
}
