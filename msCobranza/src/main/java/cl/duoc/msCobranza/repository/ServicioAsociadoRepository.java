package cl.duoc.msCobranza.repository;

import cl.duoc.msCobranza.model.ServicioAsociado;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ServicioAsociadoRepository extends JpaRepository<ServicioAsociado, Long> {
    List<ServicioAsociado> findByUsuarioIdOrderByIdDesc(Long usuarioId);
}
