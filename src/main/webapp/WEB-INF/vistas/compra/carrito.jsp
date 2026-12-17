<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <title>Carrito de compra - ComponentesPC</title>
</head>
<body>
    <h1>ComponentesPC - Carrito de compra</h1>

    <c:if test="${not empty errorCarrito}">
        <p style="color: red;"><strong><c:out value="${errorCarrito}"/></strong></p>
    </c:if>

    <c:choose>
        <c:when test="${empty carrito or empty carrito.items}">
            <p>Tu carrito está vacío.</p>
            <a href="${pageContext.request.contextPath}/catalogo">Volver al catálogo</a>
        </c:when>
        <c:otherwise>
            <table border="1" cellpadding="6">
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
                    <c:forEach var="item" items="${carrito.items}">
                        <tr>
                            <td><c:out value="${item.producto.nombre}"/></td>
                            <td>${item.producto.precio} €</td>
                            <td>
                                <form action="${pageContext.request.contextPath}/carrito" method="post">
                                    <input type="hidden" name="accion" value="actualizar">
                                    <input type="hidden" name="idProducto" value="${item.producto.idProducto}">
                                    <input type="hidden" name="csrfToken" value="<c:out value='${sessionScope.csrfToken}'/>">
                                    <input type="number" name="cantidad" value="${item.cantidad}"
                                           min="1" max="${item.producto.stock}" required>
                                    <button type="submit">Actualizar</button>
                                </form>
                            </td>
                            <td>${item.subtotal} €</td>
                            <td>
                                <form action="${pageContext.request.contextPath}/carrito" method="post">
                                    <input type="hidden" name="accion" value="eliminar">
                                    <input type="hidden" name="idProducto" value="${item.producto.idProducto}">
                                    <input type="hidden" name="csrfToken" value="<c:out value='${sessionScope.csrfToken}'/>">
                                    <button type="submit">Eliminar</button>
                                </form>
                            </td>
                        </tr>
                    </c:forEach>
                </tbody>
            </table>

            <h3>Total: ${carrito.total} €</h3>

            <p>
                <a href="${pageContext.request.contextPath}/catalogo">Seguir comprando</a> |
                <a href="${pageContext.request.contextPath}/comprar">Tramitar compra</a>
            </p>
        </c:otherwise>
    </c:choose>
</body>
</html>