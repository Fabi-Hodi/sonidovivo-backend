package cl.duoc.sonidovivo.repository;

import cl.duoc.sonidovivo.model.Producto;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ProductoRepository extends JpaRepository<Producto, Long> {

    Optional<Producto> findByCodigoIgnoreCase(String codigo);

    boolean existsByCodigoIgnoreCase(String codigo);

    List<Producto> findByActivoTrueOrderByCodigoAsc();

    List<Producto> findByActivoTrueAndCategoria_IdOrderByCodigoAsc(Long categoriaId);

    /**
     * bloquea la fila del producto (SELECT ... FOR UPDATE) mientras se confirma un pedido,
     * para que dos compras simultaneas no vendan el mismo stock.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Producto p where p.id = :id")
    Optional<Producto> findByIdParaActualizar(@Param("id") Long id);

    List<Producto> findByActivoTrueAndStockLessThanEqualOrderByStockAsc(Integer umbral);

    boolean existsByCategoria_Id(Long categoriaId);
}
