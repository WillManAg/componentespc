<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <title>Finalizar compra - ComponentesPC</title>
</head>
<body>
    <h1>ComponentesPC - Resumen del pedido</h1>

    <c:if test="${not empty carrito and not empty carrito.items}">
        <table border="1" cellpadding="6">
            <thead>
                <tr>
                    <th>Producto</th>
                    <th>Unidades</th>
                    <th>Precio unitario</th>
                    <th>Subtotal</th>
                </tr>
            </thead>
            <tbody>
                <c:forEach var="item" items="${carrito.items}">
                    <tr>
                        <td><c:out value="${item.producto.nombre}"/></td>
                        <td>${item.cantidad}</td>
                        <td>${item.producto.precio} €</td>
                        <td>${item.subtotal} €</td>
                    </tr>
                </c:forEach>
            </tbody>
        </table>

        <p><strong>Método de pago:</strong> SIMULADO</p>
        <h3>Total a pagar: ${carrito.total} €</h3>

        <form action="${pageContext.request.contextPath}/comprar" method="post">
            <input type="hidden" name="csrfToken" value="<c:out value='${sessionScope.csrfToken}'/>">
            <button type="submit">Confirmar y pagar</button>
        </form>

        <p><a href="${pageContext.request.contextPath}/carrito">Volver al carrito</a></p>
    </c:if>
</body>
</html>