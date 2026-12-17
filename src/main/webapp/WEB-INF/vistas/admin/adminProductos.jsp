<%-- 
    Document   : adminProductos
    Created on : 17 dic 2026, 10:33:59
    Author     : william.marin
--%>


<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html lang="es">

<head>
    <meta charset="UTF-8">
    <title>Administración - ComponentesPC</title>
</head>

<body>

    <h1>ComponentesPC</h1>
    <h2>Administración de productos</h2>

    <a href="${pageContext.request.contextPath}/catalogo">
        Volver al catálogo
    </a>

    <p>
        <a href="${pageContext.request.contextPath}/admin/productos/formulario">
            Crear producto
        </a>
    </p>

    <c:choose>

        <c:when test="${param.resultado eq 'creado'}">
            <p>Producto creado correctamente.</p>
        </c:when>

        <c:when test="${param.resultado eq 'modificado'}">
            <p>Producto modificado correctamente.</p>
        </c:when>

        <c:when test="${param.resultado eq 'eliminado'}">
            <p>Producto eliminado correctamente.</p>
        </c:when>

    </c:choose>

    <c:if test="${not empty confirmarProducto}">

        <fieldset>

            <legend>Confirmar eliminación</legend>

            <p>
                ¿Deseas eliminar el producto
                <strong>
                    <c:out value="${confirmarProducto.nombre}"/>
                </strong>?
            </p>

            <form action="${pageContext.request.contextPath}/admin/productos"
                  method="post">

                <input type="hidden" name="accion" value="eliminar">

                <input type="hidden" name="idProducto"
                       value="${confirmarProducto.idProducto}">

                <input type="hidden" name="csrfToken"
                       value="<c:out value='${sessionScope.csrfToken}'/>">

                <button type="submit">Confirmar eliminación</button>

                <a href="${pageContext.request.contextPath}/admin/productos">
                    Cancelar
                </a>

            </form>

        </fieldset>

    </c:if>

    <hr>

    <c:if test="${empty productos}">
        <p>No existen productos registrados.</p>
    </c:if>

    <c:if test="${not empty productos}">

        <table border="1">

            <thead>
                <tr>
                    <th>ID</th>
                    <th>Nombre</th>
                    <th>Categoría</th>
                    <th>Precio</th>
                    <th>Stock</th>
                    <th>Acciones</th>
                </tr>
            </thead>

            <tbody>

                <c:forEach var="p" items="${productos}">

                    <tr>

                        <td>${p.idProducto}</td>
                        <td><c:out value="${p.nombre}"/></td>
                        <td><c:out value="${p.categoria.nombre}"/></td>
                        <td>${p.precio} €</td>
                        <td>${p.stock}</td>

                        <td>

                            <a href="${pageContext.request.contextPath}/admin/productos/formulario?id=${p.idProducto}">
                                Modificar
                            </a>

                            <a href="${pageContext.request.contextPath}/admin/productos?confirmar=${p.idProducto}">
                                Eliminar
                            </a>

                        </td>

                    </tr>

                </c:forEach>

            </tbody>

        </table>

    </c:if>

</body>
</html>
