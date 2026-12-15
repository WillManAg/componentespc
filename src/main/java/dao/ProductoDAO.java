/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;

/**
 *
 * @author william.marin
 */
import java.util.List;
import modelo.Producto;
import org.hibernate.Session;
import utilidades.HibernateUtil;
import modelo.Categoria;
import org.hibernate.Transaction;
import jakarta.persistence.LockModeType;
import java.math.BigDecimal;
import java.util.Locale;
import org.hibernate.query.SelectionQuery;

public class ProductoDAO {

    // READ desde la db los productos y su categoría, los ordena por nombre
    public List<Producto> listarTodos() {

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createSelectionQuery(
                    "FROM Producto p JOIN FETCH p.categoria ORDER BY p.nombre ASC",
                    Producto.class).getResultList();
        }

    }

    // CREATE en la db productos
    public Long crear(Producto producto) {

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Transaction tx = session.beginTransaction();

            try {
                producto.setCategoria(obtenerCategoria(session, producto));

                session.persist(producto);

                tx.commit();

                return producto.getIdProducto();

            } catch (RuntimeException e) {
                if (tx.isActive()) {
                    tx.rollback();
                }
                throw e;
            }

        }

    }

    // UPDATE los datos de un producto ya existente.
    public boolean modificar(Long id, Producto datos, int stockOriginal) {

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {

            Transaction tx = session.beginTransaction();

            try {
                Producto producto = buscarParaActualizar(session, id);

                if (producto == null) {
                    tx.rollback();
                    return false;
                }

                // Comprobación de si el stock ha cambiado desde que se abrió el formulario por si el cliente compra mientras tocamos
                if (producto.getStock() != stockOriginal) {
                    throw new IllegalStateException(
                            "El stock ha cambiado. Recarga el formulario.");
                }

                producto.setNombre(datos.getNombre());
                producto.setDescripcion(datos.getDescripcion());
                producto.setPrecio(datos.getPrecio());
                producto.setStock(datos.getStock());
                producto.setImagen(datos.getImagen());
                producto.setCategoria(obtenerCategoria(session, datos));

                tx.commit();

                return true;

            } catch (RuntimeException e) {
                if (tx.isActive()) {
                    tx.rollback();
                }
                throw e;
            }
        }
    }

    // DELETE un producto en la db
    public boolean eliminar(Long id) {

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {

            Transaction tx = session.beginTransaction();

            try {
                Producto producto = buscarParaActualizar(session, id);

                if (producto == null) {
                    tx.rollback();
                    return false;
                }

                // IMPROTANTEEE comprobar que no está en un pedido ya procesandose antes de eliminarlo
                Long referencias = session.createSelectionQuery(
                        "SELECT COUNT(l) FROM LineaPedido l "
                        + "WHERE l.producto.idProducto = :id",
                        Long.class
                ).setParameter("id", id).getSingleResult();

                if (referencias > 0) {
                    throw new IllegalStateException(
                            "No se puede eliminar porque se encuentra asociado a un pedido!");
                }

                session.remove(producto);

                tx.commit();

                return true;

            } catch (RuntimeException e) {
                if (tx.isActive()) {
                    tx.rollback();
                }
                throw e;
            }
        }
    }

    // Recupera la categoría en la sesion actual
    private Categoria obtenerCategoria(Session session, Producto producto) {

        if (producto.getCategoria() == null) {
            throw new IllegalArgumentException("Hay que tener una categoría.");
        }

        Categoria categoria = session.find(
                Categoria.class,
                producto.getCategoria().getIdCategoria()
        );

        if (categoria == null) {
            throw new IllegalArgumentException("Esta categoría no existe");
        }

        return categoria;
    }

    // Recupera y bloquea un producto durante una transacción para evitar error
    public Producto buscarParaActualizar(Session session, Long id) {

        return session.find(
                Producto.class,
                id,
                LockModeType.PESSIMISTIC_WRITE
        );
    }

    // buscar el producto por su pk
    public Producto buscarPorId(Long id) {

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createSelectionQuery(
                    "FROM Producto p JOIN FETCH p.categoria WHERE p.idProducto = :id", Producto.class)
                    .setParameter("id", id)
                    .getSingleResultOrNull();
        }

    }

    // Busqueda de productos por filtro y posibles combinaciones.
    public List<Producto> buscar(String nombre, Long idCategoria,
            BigDecimal precioMin, BigDecimal precioMax, Boolean conStock) {

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {

            StringBuilder hql = new StringBuilder(
                    "FROM Producto p JOIN FETCH p.categoria WHERE 1=1");

            // Añade los filtros seleccionados
            if (nombre != null && !nombre.isBlank()) {
                hql.append(" AND LOWER(p.nombre) LIKE :nombre ESCAPE '!'");
            }

            if (idCategoria != null) {
                hql.append(" AND p.categoria.idCategoria = :idCategoria");
            }

            if (precioMin != null) {
                hql.append(" AND p.precio >= :precioMin");
            }

            if (precioMax != null) {
                hql.append(" AND p.precio <= :precioMax");
            }

            if (conStock != null) {
                if (conStock) {
                    hql.append(" AND p.stock > 0");
                } else {
                    hql.append(" AND p.stock = 0");
                }
            }

            hql.append(" ORDER BY p.nombre ASC");

            // Crear la consulta con los filtros que corresponden
            SelectionQuery<Producto> consulta
                    = session.createSelectionQuery(hql.toString(), Producto.class);

            // Asigna los valores mediante parámetros
            if (nombre != null && !nombre.isBlank()) {

                String texto = nombre.strip().toLowerCase(Locale.ROOT)
                        .replace("!", "!!")
                        .replace("%", "!%")
                        .replace("_", "!_");

                consulta.setParameter("nombre", "%" + texto + "%");
            }

            if (idCategoria != null) {
                consulta.setParameter("idCategoria", idCategoria);
            }

            if (precioMin != null) {
                consulta.setParameter("precioMin", precioMin);
            }

            if (precioMax != null) {
                consulta.setParameter("precioMax", precioMax);
            }

            return consulta.getResultList();
        }
    }

}
