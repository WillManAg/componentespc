<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="modelo.Carrito" %>
<%@ page import="modelo.ItemCarrito" %>
<%
    Carrito carrito = (Carrito) session.getAttribute("carrito");
    String errorCarrito = (String) session.getAttribute("errorCarrito");
    if (errorCarrito != null) {
        session.removeAttribute("errorCarrito");
    }
%>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <title>Carrito de compra - ComponentesPC</title>
</head>
<body>
    <h1>Tu carrito de compra</h1>

    <% if (errorCarrito != null) { %>
        <p style="color: red;"><%= errorCarrito %></p>
    <% } %>

    <% if (carrito == null || carrito.estaVacio()) { %>
        <p>El carrito está vacío.</p>
        <a href="<%= request.getContextPath() %>/catalogo">Volver al catálogo</a>
    <% } else { %>
        <table border="1" cellpadding="8">
            <thead>
                <tr>
                    <th>Producto</th>
                    <th>Precio unitario</th>
                    <th>Cantidad</th>
                    <th>Subtotal</th>
                    <th>Acciones</th>
                </tr>
            </thead>
            <tbody>
                <% for (ItemCarrito item : carrito.getItems()) { %>
                    <tr>
                        <td><%= item.getProducto().getNombre() %></td>
                        <td><%= item.getProducto().getPrecio() %> €</td>
                        <td>
                            <form action="<%= request.getContextPath() %>/carrito" method="post">
                                <input type="hidden" name="accion" value="actualizar">
                                <input type="hidden" name="idProducto" value="<%= item.getProducto().getIdProducto() %>">
                                <input type="number" name="cantidad" value="<%= item.getCantidad() %>"
                                       min="1" max="<%= item.getProducto().getStock() %>" required>
                                <button type="submit">Actualizar</button>
                            </form>
                        </td>
                        <td><%= item.getSubtotal() %> €</td>
                        <td>
                            <form action="<%= request.getContextPath() %>/carrito" method="post">
                                <input type="hidden" name="accion" value="eliminar">
                                <input type="hidden" name="idProducto" value="<%= item.getProducto().getIdProducto() %>">
                                <button type="submit">Eliminar</button>
                            </form>
                        </td>
                    </tr>
                <% } %>
            </tbody>
        </table>

        <h3>Total: <%= carrito.getTotal() %> €</h3>

        <p>
            <a href="<%= request.getContextPath() %>/catalogo">Seguir comprando</a> |
            <a href="<%= request.getContextPath() %>/comprar">Tramitar pedido</a>
        </p>
    <% } %>
</body>
</html>