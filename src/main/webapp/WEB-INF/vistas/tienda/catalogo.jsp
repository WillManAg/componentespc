<%-- 
    Document   : catalogo
    Created on : 15 dic 2026, 13:13:38
    Author     : william.marin
--%>


<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html lang="es">

    <head>
        <meta charset="UTF-8">
        <title>ComponentesPC - Catálogo</title>
    </head>

    <body>

        <h1>ComponentesPC</h1>
        <h2>Catálogo de productos</h2>

        <c:choose>
            <c:when test="${empty sessionScope.usuarioSesion}">
                <a href="${pageContext.request.contextPath}/login">
                    Iniciar sesión
                </a>
                |
                <a href="${pageContext.request.contextPath}/registro">
                    Registrarse
                </a>
            </c:when>

            <c:otherwise>
                Bienvenido,
                <c:out value="${sessionScope.usuarioSesion.nombre}"/>

                <c:if test="${sessionScope.usuarioSesion.rol eq 'CLIENTE'}">
                    <a href="${pageContext.request.contextPath}/carrito">
                        Mi carrito
                    </a>
                </c:if>

                <form action="${pageContext.request.contextPath}/logout"
                      method="post">
                    <input type="hidden" name="csrfToken"
                           value="<c:out value='${sessionScope.csrfToken}'/>">
                    <button type="submit">Cerrar sesión</button>
                </form>
            </c:otherwise>
        </c:choose>

        <c:if test="${not empty sessionScope.mensajeExito}">
            <p><c:out value="${sessionScope.mensajeExito}"/></p>
            <c:remove var="mensajeExito" scope="session"/>
        </c:if>

        <c:if test="${not empty sessionScope.usuarioSesion
                      and sessionScope.usuarioSesion.admin}">

              <p>
                  <a href="${pageContext.request.contextPath}/admin/productos">
                      Administrar productos
                  </a>
              </p>

        </c:if>

        <form action="${pageContext.request.contextPath}/catalogo" method="get">

            <label>Buscar producto:</label>
            <input type="text" name="nombre"
                   value="<c:out value='${nombre}'/>">

            <label>Categoría:</label>

            <select name="idCategoria">
                <option value="">Todas</option>

                <c:forEach var="cat" items="${categorias}">
                    <option value="${cat.idCategoria}"
                            <c:if test="${cat.idCategoria eq idCategoria}">
                                selected
                            </c:if>>
                        <c:out value="${cat.nombre}"/>
                    </option>
                </c:forEach>

            </select>

            <label>Precio mínimo:</label>
            <input type="number" name="precioMin" min="0" step="0.01"
                   value="<c:out value='${precioMin}'/>">

            <label>Precio máximo:</label>
            <input type="number" name="precioMax" min="0" step="0.01"
                   value="<c:out value='${precioMax}'/>">

            <label>Disponibilidad:</label>

            <select name="disponibilidad">

                <option value="todos">Todos</option>

                <option value="disponible"
                        <c:if test="${disponibilidad eq 'disponible'}">
                            selected
                        </c:if>>
                    En stock
                </option>

                <option value="agotado"
                        <c:if test="${disponibilidad eq 'agotado'}">
                            selected
                        </c:if>>
                    Agotados
                </option>

            </select>

            <button type="submit">Buscar</button>

            <a href="${pageContext.request.contextPath}/catalogo">
                Limpiar filtros
            </a>

        </form>

        <c:if test="${not empty error}">
            <p><c:out value="${error}"/></p>
        </c:if>

        <hr>

        <c:if test="${empty productos and empty error}">
            <p>No se han encontrado productos.</p>
        </c:if>

        <c:if test="${not empty productos}">

            <table border="1">

                <thead>
                    <tr>
                        <th>ID</th>
                        <th>Producto</th>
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
                                <a href="${pageContext.request.contextPath}/producto?id=${p.idProducto}">
                                    Ver detalle
                                </a>
                            </td>
                        </tr>

                    </c:forEach>

                </tbody>

            </table>

        </c:if>

    </body>
</html>

