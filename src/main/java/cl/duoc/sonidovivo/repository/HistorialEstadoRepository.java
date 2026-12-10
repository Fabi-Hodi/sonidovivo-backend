package cl.duoc.sonidovivo.repository;

import cl.duoc.sonidovivo.model.HistorialEstado;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface HistorialEstadoRepository extends JpaRepository<HistorialEstado, Long> {
    List<HistorialEstado> findByPedido_IdOrderByFechaAsc(Long pedidoId);
}