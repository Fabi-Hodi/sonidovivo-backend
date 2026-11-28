package cl.duoc.sonidovivo.repository;

import cl.duoc.sonidovivo.model.Pedido;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {
    List<Pedido> findByUsuario_IdOrderByFechaDesc(Long usuarioId);
    List<Pedido> findAllByOrderByFechaDesc();
}
