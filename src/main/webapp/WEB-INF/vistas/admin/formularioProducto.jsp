<%-- 
    Document   : formularioProducto
    Created on : 17 dic 2026, 10:45:20
    Author     : william.marin
--%>


<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html lang="es">

<head>
    <meta charset="UTF-8">
    <title>Formulario de producto - ComponentesPC</title>
</head>

<body>

    <h1>ComponentesPC</h1>

    <h2>
        ${empty idProducto ? 'Crear producto' : 'Modificar producto'}
    </h2>

    <c:if test="${not empty error}">
        <p><c:out value="${error}"/></p>
    </c:if>

    <form action="${pageContext.request.contextPath}/admin/productos"
          method="post">

        <input type="hidden" name="accion"
               value="${empty idProducto ? 'crear' : 'modificar'}">

        <input type="hidden" name="csrfToken"
               value="<c:out value='${sessionScope.csrfToken}'/>">

        <c:if test="${not empty idProducto}">

            <input type="hidden" name="idProducto"
                   value="${idProducto}">

            <input type="hidden" name="stockOriginal"
                   value="<c:out value='${valores.stockOriginal}'/>">

            <p>Identificador: ${idProducto}</p>

        </c:if>

        <p>
            <label for="nombre">Nombre:</label>

            <input type="text" id="nombre" name="nombre"
                   maxlength="150" required
                   value="<c:out value='${valores.nombre}'/>">
        </p>

        <p>
            <label for="descripcion">Descripción:</label>

            <textarea id="descripcion" name="descripcion"
                      rows="5" cols="50" maxlength="16000"
                      required><c:out value="${valores.descripcion}"/></textarea>
        </p>

        <p>
            <label for="precio">Precio:</label>

            <input type="number" id="precio" name="precio"
                   min="0" max="99999999.99" step="0.01" required
                   value="<c:out value='${valores.precio}'/>">
        </p>

        <p>
            <label for="stock">Stock:</label>

            <input type="number" id="stock" name="stock"
                   min="0" max="2147483647" step="1" required
                   value="<c:out value='${valores.stock}'/>">
        </p>

        <p>
            <label for="imagen">Ruta de la imagen:</label>

            <input type="text" id="imagen" name="imagen"
                   maxlength="255"
                   value="<c:out value='${valores.imagen}'/>">
        </p>

        <p>
            <label for="idCategoria">Categoría:</label>

            <select id="idCategoria" name="idCategoria" required>

                <option value="">Selecciona una categoría</option>

                <c:forEach var="cat" items="${categorias}">

                    <option value="${cat.idCategoria}"
                        <c:if test="${cat.idCategoria.toString() eq valores.idCategoria}">
                            selected
                        </c:if>>

                        <c:out value="${cat.nombre}"/>

                    </option>

                </c:forEach>

            </select>
        </p>

        <button type="submit">Guardar producto</button>

        <a href="${pageContext.request.contextPath}/admin/productos">
            Cancelar
        </a>

    </form>

</body>
</html>

