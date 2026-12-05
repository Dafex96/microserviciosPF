package cl.duoc.msReportes.repository;

import cl.duoc.msReportes.model.MensajeReporte;
import cl.duoc.msReportes.dto.MensajeResponse;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface MensajeReporteRepository extends JpaRepository<MensajeReporte, Long> {
    @Query("""
            select new cl.duoc.msReportes.dto.MensajeResponse(m.id, m.autor, m.texto, m.nombreArchivo, m.fecha)
            from MensajeReporte m where m.folio = :folio order by m.id
            """)
    List<MensajeResponse> historial(String folio);

    Optional<MensajeReporte> findByIdAndFolio(Long id, String folio);
}
