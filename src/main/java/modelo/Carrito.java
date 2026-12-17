package modelo;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;

public class Carrito implements Serializable {

    private static final long serialVersionUID = 1L;

    private final Map<Long, ItemCarrito> items = new LinkedHashMap<>();

    public void agregarProducto(Producto producto, int cantidad) {
        if (producto == null || producto.getIdProducto() == null || cantidad <= 0) {
            return;
        }
        Long idProducto = producto.getIdProducto();
        if (items.containsKey(idProducto)) {
            ItemCarrito itemExistente = items.get(idProducto);
            itemExistente.setProducto(producto);
            itemExistente.setCantidad(itemExistente.getCantidad() + cantidad);
        } else {
            items.put(idProducto, new ItemCarrito(producto, cantidad));
        }
    }

    public void actualizarCantidad(Long idProducto, int nuevaCantidad) {
        if (idProducto == null) {
            return;
        }
        if (nuevaCantidad <= 0) {
            eliminarProducto(idProducto);
            return;
        }
        ItemCarrito item = items.get(idProducto);
        if (item != null) {
            item.setCantidad(nuevaCantidad);
        }
    }

    public void actualizarProducto(Producto producto) {
        if (producto == null || producto.getIdProducto() == null) {
            return;
        }
        ItemCarrito item = items.get(producto.getIdProducto());
        if (item != null) {
            item.setProducto(producto);
        }
    }

    public void eliminarProducto(Long idProducto) {
        if (idProducto == null) {
            return;
        }
        items.remove(idProducto);
    }

    public void vaciar() {
        items.clear();
    }

    public BigDecimal getTotal() {
        BigDecimal total = BigDecimal.ZERO;
        for (ItemCarrito item : items.values()) {
            total = total.add(item.getSubtotal());
        }
        return total;
    }

    public Collection<ItemCarrito> getItems() {
        return items.values();
    }

    public boolean estaVacio() {
        return items.isEmpty();
    }

    public int getTotalArticulos() {
        int total = 0;
        for (ItemCarrito item : items.values()) {
            total += item.getCantidad();
        }
        return total;
    }
}