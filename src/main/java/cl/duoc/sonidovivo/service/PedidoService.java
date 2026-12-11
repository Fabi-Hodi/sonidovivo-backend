package cl.duoc.sonidovivo.service;

import cl.duoc.sonidovivo.dto.ItemPedidoRequest;
import cl.duoc.sonidovivo.dto.PedidoRequest;
import cl.duoc.sonidovivo.dto.PedidoResponse;
import cl.duoc.sonidovivo.exception.ConflictoException;
import cl.duoc.sonidovivo.exception.RecursoNoEncontradoException;
import cl.duoc.sonidovivo.exception.SolicitudInvalidaException;
import cl.duoc.sonidovivo.model.*;
import cl.duoc.sonidovivo.repository.PedidoRepository;
import cl.duoc.sonidovivo.repository.ProductoRepository;
import cl.duoc.sonidovivo.repository.TipoEntregaRepository;
import cl.duoc.sonidovivo.dto.TipoEntregaResponse;
import cl.duoc.sonidovivo.repository.UsuarioRepository;
import cl.duoc.sonidovivo.security.UsuarioAutenticado;
import cl.duoc.sonidovivo.dto.HistorialEstadoResponse;
import cl.duoc.sonidovivo.repository.HistorialEstadoRepository;
import java.util.ArrayList;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * logica de pedidos. REGLA DE NEGOCIO DEL CASO:
 * "un pedido no puede superar el stock disponible" -> 409 Conflict.
 * el cliente ve solo sus pedidos, Administrador y Vendedor ven todos y actualizan estados.
 */
@Service
public class PedidoService {

    /** transiciones de estado permitidas. un pedido entregado o cancelado ya no cambia. */
    private static final Map<EstadoPedido, Set<EstadoPedido>> TRANSICIONES = Map.of(
            EstadoPedido.PENDIENTE, Set.of(EstadoPedido.PAGADO, EstadoPedido.CANCELADO),
            EstadoPedido.PAGADO, Set.of(EstadoPedido.ENVIADO, EstadoPedido.CANCELADO),
            EstadoPedido.ENVIADO, Set.of(EstadoPedido.ENTREGADO),
            EstadoPedido.ENTREGADO, Set.of(),
            EstadoPedido.CANCELADO, Set.of()
    );

    private final PedidoRepository pedidoRepository;
    private final ProductoRepository productoRepository;
    private final UsuarioRepository usuarioRepository;
    private final TipoEntregaRepository tipoEntregaRepository;

    private final HistorialEstadoRepository historialRepository;

    public PedidoService(PedidoRepository pedidoRepository, ProductoRepository productoRepository,
                         UsuarioRepository usuarioRepository, TipoEntregaRepository tipoEntregaRepository,
                         HistorialEstadoRepository historialRepository) {
        this.pedidoRepository = pedidoRepository;
        this.productoRepository = productoRepository;
        this.usuarioRepository = usuarioRepository;
        this.tipoEntregaRepository = tipoEntregaRepository;
        this.historialRepository = historialRepository;
    }

    @Transactional(readOnly = true)
    public List<TipoEntregaResponse> listarTiposEntrega() {
        return tipoEntregaRepository.findAll().stream().map(TipoEntregaResponse::desde).toList();
    }

    /**
     * crea el pedido en una sola transaccion. si un producto no tiene stock no se guarda nada (rollback).
     * el dueño del pedido es el usuario del token y los precios salen de la base de datos.
     */
    @Transactional
    public PedidoResponse crear(PedidoRequest req, UsuarioAutenticado yo) {
        TipoEntrega tipoEntrega = tipoEntregaRepository.findByCodigo(req.tipoEntrega().trim().toUpperCase())
                .orElseThrow(() -> new SolicitudInvalidaException("Tipo de entrega no válido: usa RETIRO o DOMICILIO"));

        // si el mismo producto viene dos veces, se suman las cantidades.
        Map<Long, Integer> cantidades = new LinkedHashMap<>();
        for (ItemPedidoRequest item : req.items()) {
            cantidades.merge(item.productoId(), item.cantidad(), Integer::sum);
        }

        Usuario usuario = usuarioRepository.findById(yo.id())
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado"));

        // para despacho se usa la direccion enviada o si no viene, la guardada en la cuenta del usuario.
        String direccion = null;
        if (tipoEntrega.esDomicilio()) {
            direccion = (req.direccionDespacho() != null && !req.direccionDespacho().isBlank())
                    ? req.direccionDespacho().trim()
                    : usuario.getDireccion();
            if (direccion == null || direccion.isBlank()) {
                throw new SolicitudInvalidaException("La dirección es obligatoria para despacho a domicilio");
            }
        }

        Pedido pedido = new Pedido();
        pedido.setUsuario(usuario);
        pedido.setTipoEntrega(tipoEntrega);
        pedido.setDireccionDespacho(direccion);

        int total = 0;
        for (Map.Entry<Long, Integer> e : cantidades.entrySet()) {
            Producto producto = productoRepository.findByIdParaActualizar(e.getKey())
                    .filter(Producto::isActivo)
                    .orElseThrow(() -> new RecursoNoEncontradoException("Producto " + e.getKey() + " no encontrado"));
            int cantidad = e.getValue();

            // ---- regla de negocio. el pedido no puede superar el stock disponible ----
            if (cantidad > producto.getStock()) {
                throw new ConflictoException("Stock insuficiente para " + producto.getNombre()
                        + ": solicitaste " + cantidad + " y hay " + producto.getStock() + " disponible(s)");
            }
            producto.setStock(producto.getStock() - cantidad);

            DetallePedido detalle = new DetallePedido(producto, cantidad);
            pedido.agregarDetalle(detalle);
            total += detalle.getSubtotal();
        }
        pedido.setTotal(total);

        // pago simulado. se registra aprobado por el total calculado en el servidor.
        pedido.registrarPago(new Pago(req.ultimosDigitosTarjeta(), total));
        return PedidoResponse.desde(pedidoRepository.save(pedido));
    }

    
    @Transactional(readOnly = true)
    public List<PedidoResponse> listar(UsuarioAutenticado yo, Long usuarioId) {
    List<Pedido> pedidos;
    if (yo.esPersonalTienda()) {
        pedidos = usuarioId != null
                ? pedidoRepository.findByUsuario_IdOrderByFechaDesc(usuarioId)
                : pedidoRepository.findAllByOrderByFechaDesc();
        } else {
            pedidos = pedidoRepository.findByUsuario_IdOrderByFechaDesc(yo.id());
        }
        return pedidos.stream().map(PedidoResponse::desde).toList();
    }

    @Transactional(readOnly = true)
    public PedidoResponse obtener(Long id, UsuarioAutenticado yo) {
        Pedido pedido = buscar(id);
        if (!yo.esPersonalTienda() && !pedido.getUsuario().getId().equals(yo.id())) {
            throw new AccessDeniedException("El pedido pertenece a otro usuario");
        }
        return PedidoResponse.desde(pedido);
    }

    /** administrador o Vendedor cambian el estado. Si se cancela, el stock vuelve al inventario. */
    @Transactional
    public PedidoResponse cambiarEstado(Long id, EstadoPedido nuevo, UsuarioAutenticado yo) {
        Pedido pedido = buscar(id);
        EstadoPedido actual = pedido.getEstado();
        if (!TRANSICIONES.get(actual).contains(nuevo)) {
            throw new ConflictoException("No se puede pasar un pedido de " + actual + " a " + nuevo);
        }
        if (nuevo == EstadoPedido.CANCELADO) {
            if (pedido.getPago() != null) {
                pedido.getPago().setEstado(EstadoPago.ANULADO);
            }
            for (DetallePedido d : pedido.getDetalles()) {
                Producto p = productoRepository.findByIdParaActualizar(d.getProducto().getId()).orElseThrow();
                p.setStock(p.getStock() + d.getCantidad());
            }
        }
        if (nuevo == EstadoPedido.ENVIADO && "DOMICILIO".equals(pedido.getTipoEntrega().getCodigo())
                && pedido.getCodigoSeguimiento() == null) {
            pedido.setCodigoSeguimiento(String.format("SV-%d-%06d", pedido.getFecha().getYear(), pedido.getId()));
        }
        pedido.setEstado(nuevo);
        String quien = usuarioRepository.findById(yo.id()).map(Usuario::getNombre).orElse(yo.correo());
        historialRepository.save(new HistorialEstado(pedido, nuevo, quien));
        return PedidoResponse.desde(pedido);
    }

    /** el cliente puede cancelar su propio pedido mientras este PENDIENTE. */
    @Transactional
    public PedidoResponse cancelarPropio(Long id, UsuarioAutenticado yo) {
        Pedido pedido = buscar(id);
        if (!pedido.getUsuario().getId().equals(yo.id())) {
            throw new AccessDeniedException("El pedido pertenece a otro usuario");
        }
        if (pedido.getEstado() != EstadoPedido.PENDIENTE) {
            throw new ConflictoException("Solo puedes cancelar pedidos en estado PENDIENTE");
        }
        return cambiarEstado(id, EstadoPedido.CANCELADO, yo);
    }

    @Transactional(readOnly = true)
    public List<HistorialEstadoResponse> historial(Long id, UsuarioAutenticado yo) {
        obtener(id, yo); 
        Pedido pedido = buscar(id);
        List<HistorialEstadoResponse> lista = new ArrayList<>();
        lista.add(new HistorialEstadoResponse("PENDIENTE", pedido.getFecha(), pedido.getUsuario().getNombre()));
        historialRepository.findByPedido_IdOrderByFechaAsc(id)
                .forEach(h -> lista.add(HistorialEstadoResponse.desde(h)));
        return lista;
    }

    private Pedido buscar(Long id) {
        return pedidoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Pedido " + id + " no encontrado"));
    }
}
