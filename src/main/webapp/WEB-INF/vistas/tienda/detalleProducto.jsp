<%-- 
    Document   : detalleProducto
    Created on : 15 dic 2026, 13:28:16
    Author     : william.marin
--%>


<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html lang="es">

    <head>
        <meta charset="UTF-8">
        <title><c:out value="${producto.nombre}"/> - ComponentesPC</title>
    </head>

    <body>

        <h1>ComponentesPC</h1>

        <a href="${pageContext.request.contextPath}/catalogo">
            Volver al catálogo
        </a>

        <hr>

        <h2><c:out value="${producto.nombre}"/></h2>

        <p>
            Categoría:
            <c:out value="${producto.categoria.nombre}"/>
        </p>

        <p>
            Descripción:
            <c:out value="${producto.descripcion}"/>
        </p>

        <p>
            Imagen:
            <c:out value="${producto.imagen}"/>
        </p>

        <h3>${producto.precio} €</h3>

        <p>Unidades disponibles: ${producto.stock}</p>

        <c:choose>

            <c:when test="${producto.stock le 0}">
                <p>Producto agotado</p>
                <button disabled>Añadir al carrito</button>
            </c:when>

            <c:when test="${empty sessionScope.usuarioSesion}">
                <p>Debes iniciar sesión para añadir productos al carrito</p>

                <a href="${pageContext.request.contextPath}/login">
                    Iniciar sesión
                </a>
            </c:when>

            <c:when test="${sessionScope.usuarioSesion.rol eq 'CLIENTE'
                            and not empty sessionScope.csrfToken}">

                    <form action="${pageContext.request.contextPath}/carrito"
                          method="post">

                        <input type="hidden" name="accion" value="anadir">

                        <input type="hidden" name="idProducto"
                               value="${producto.idProducto}">

                        <input type="hidden" name="csrfToken"
                               value="<c:out value='${sessionScope.csrfToken}'/>">

                        <label for="cantidad">Cantidad:</label>

                        <input type="number" id="cantidad" name="cantidad"
                               min="1" max="${producto.stock}" value="1" required>

                        <button type="submit">Añadir al carrito</button>

                    </form>

            </c:when>

            <c:otherwise>
                <p>No se puede comprar en esta sesion</p>
            </c:otherwise>

        </c:choose>

    </body>
</html>

