package servicio;

import dao.PedidoDAO;
import dao.ProductoDAO;
import modelo.Carrito;
import modelo.ItemCarrito;
import modelo.LineaPedido;
import modelo.Pedido;
import modelo.Producto;
import modelo.Usuario;
import org.hibernate.Session;
import org.hibernate.Transaction;
import utilidades.HibernateUtil;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class CompraServicio {

    private final ProductoDAO productoDAO = new ProductoDAO();
    private final PedidoDAO pedidoDAO = new PedidoDAO();

    public Long procesarCompra(Long idUsuario, Carrito carrito) {
        if (idUsuario == null) {
            throw new IllegalArgumentException("Debes iniciar sesión para confirmar la compra.");
        }
        if (carrito == null || carrito.estaVacio()) {
            throw new IllegalArgumentException("El carrito está vacío.");
        }

        // Copiamos y ordenamos por idProducto antes de abrir la transacción para evitar deadlocks
        List<ItemCarrito> itemsOrdenados = new ArrayList<>();
        for (ItemCarrito item : carrito.getItems()) {
            if (item == null || item.getProducto() == null || item.getProducto().getIdProducto() == null) {
                throw new IllegalArgumentException("El carrito contiene un producto no válido.");
            }
            itemsOrdenados.add(item);
        }
        itemsOrdenados.sort(Comparator.comparing(item -> item.getProducto().getIdProducto()));

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Transaction tx = session.beginTransaction();

            try {
                Usuario usuario = session.find(Usuario.class, idUsuario);
                if (usuario == null) {
                    throw new IllegalStateException("El usuario autenticado no existe en la base de datos.");
                }

                Pedido pedido = new Pedido();
                pedido.setFecha(LocalDateTime.now());
                pedido.setMetodoPago("SIMULADO");
                pedido.setUsuario(usuario);

                BigDecimal totalCalculado = BigDecimal.ZERO;

                for (ItemCarrito item : itemsOrdenados) {
                    Long idProducto = item.getProducto().getIdProducto();
                    int cantidadSolicitada = item.getCantidad();

                    if (cantidadSolicitada <= 0) {
                        throw new IllegalArgumentException("Cantidad no válida para el producto con ID: " + idProducto);
                    }

                    // Bloqueo pesimista sobre la fila del producto en MariaDB
                    Producto productoBD = productoDAO.buscarParaActualizar(session, idProducto);
                    if (productoBD == null) {
                        throw new IllegalStateException("Uno de los productos del carrito ya no está disponible.");
                    }

                    Integer stockDisponible = productoBD.getStock();
                    if (stockDisponible == null || stockDisponible < cantidadSolicitada) {
                        throw new IllegalStateException(
                                "Stock insuficiente para '" + productoBD.getNombre()
                                        + "'. Disponibles: " + (stockDisponible != null ? stockDisponible : 0)
                                        + " unidades.");
                    }

                    BigDecimal precioUnitario = productoBD.getPrecio();
                    if (precioUnitario == null || precioUnitario.compareTo(BigDecimal.ZERO) < 0) {
                        throw new IllegalStateException(
                                "Precio no válido para '" + productoBD.getNombre() + "'.");
                    }

                    // Descontar existencias en la misma transacción
                    productoBD.setStock(stockDisponible - cantidadSolicitada);

                    // Calcular importes en el servidor usando el precio actual de BD
                    BigDecimal subtotalLinea = precioUnitario.multiply(BigDecimal.valueOf(cantidadSolicitada));
                    totalCalculado = totalCalculado.add(subtotalLinea);

                    LineaPedido linea = new LineaPedido();
                    linea.setPedido(pedido);
                    linea.setProducto(productoBD);
                    linea.setCantidad(cantidadSolicitada);
                    linea.setPrecioUnitario(precioUnitario);

                    // Añadimos directamente a la lista ya inicializada dentro de Pedido
                    pedido.getLineas().add(linea);
                }

                pedido.setTotal(totalCalculado);
                pedidoDAO.guardar(session, pedido);

                tx.commit();
                return pedido.getIdPedido();

            } catch (RuntimeException e) {
                if (tx != null && tx.isActive()) {
                    tx.rollback();
                }
                throw e;
            }
        }
    }
}