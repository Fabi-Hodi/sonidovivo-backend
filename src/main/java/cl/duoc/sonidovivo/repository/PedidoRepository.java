package cl.duoc.sonidovivo.repository;

import cl.duoc.sonidovivo.model.Pedido;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;

import java.util.List;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {
    List<Pedido> findByUsuario_IdOrderByFechaDesc(Long usuarioId);
    List<Pedido> findAllByOrderByFechaDesc();
    List<Pedido> findByFechaBetweenOrderByFechaAsc(LocalDateTime desde, LocalDateTime hasta);
}
