<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="es">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1">
        <title>Crear cuenta - ComponentesPC</title>
        <style>
            body { font-family: system-ui, sans-serif; background: #f3f4f6; margin: 0; }
            main { max-width: 460px; margin: 40px auto; background: #fff; padding: 28px; border-radius: 8px; box-shadow: 0 1px 4px rgba(0,0,0,.15); }
            h1 { margin-top: 0; font-size: 1.4rem; }
            label { display: block; margin-top: 14px; font-weight: 600; }
            input { width: 100%; box-sizing: border-box; padding: 8px; margin-top: 4px; }
            button { margin-top: 20px; width: 100%; padding: 10px; background: #1d4ed8; color: #fff; border: 0; border-radius: 4px; font-size: 1rem; cursor: pointer; }
            .error { background: #fee2e2; color: #991b1b; padding: 8px; border-radius: 4px; margin-bottom: 8px; }
            .campo-error { color: #b91c1c; font-size: .85rem; margin-top: 2px; }
            p.pie { text-align: center; margin-bottom: 0; }
        </style>
    </head>
    <body>
        <main>
            <h1>Crear cuenta</h1>

            <c:if test="${not empty errorGeneral}"><div class="error"><c:out value="${errorGeneral}"/></div></c:if>

            <form method="post" action="${pageContext.request.contextPath}/registro" autocomplete="on">
                <label for="nomUsuario">Nombre de usuario</label>
                <input id="nomUsuario" name="nomUsuario" maxlength="50" required value="<c:out value='${v_nomUsuario}'/>">
                <c:if test="${not empty errores.nomUsuario}"><div class="campo-error"><c:out value="${errores.nomUsuario}"/></div></c:if>

                <label for="correo">Correo electrónico</label>
                <input id="correo" name="correo" type="email" maxlength="254" required value="<c:out value='${v_correo}'/>">
                <c:if test="${not empty errores.correo}"><div class="campo-error"><c:out value="${errores.correo}"/></div></c:if>

                <label for="nombre">Nombre</label>
                <input id="nombre" name="nombre" maxlength="80" required value="<c:out value='${v_nombre}'/>">
                <c:if test="${not empty errores.nombre}"><div class="campo-error"><c:out value="${errores.nombre}"/></div></c:if>

                <label for="apellidos">Apellidos</label>
                <input id="apellidos" name="apellidos" maxlength="120" required value="<c:out value='${v_apellidos}'/>">
                <c:if test="${not empty errores.apellidos}"><div class="campo-error"><c:out value="${errores.apellidos}"/></div></c:if>

                <label for="dirUsuario">Dirección</label>
                <input id="dirUsuario" name="dirUsuario" maxlength="255" required value="<c:out value='${v_dirUsuario}'/>">
                <c:if test="${not empty errores.dirUsuario}"><div class="campo-error"><c:out value="${errores.dirUsuario}"/></div></c:if>

                <label for="telefono">Teléfono (opcional)</label>
                <input id="telefono" name="telefono" type="tel" maxlength="25" value="<c:out value='${v_telefono}'/>">
                <c:if test="${not empty errores.telefono}"><div class="campo-error"><c:out value="${errores.telefono}"/></div></c:if>

                <label for="password">Contraseña</label>
                <input id="password" name="password" type="password" maxlength="128" required autocomplete="new-password">
                <c:if test="${not empty errores.password}"><div class="campo-error"><c:out value="${errores.password}"/></div></c:if>

                <label for="confirmacion">Repite la contraseña</label>
                <input id="confirmacion" name="confirmacion" type="password" maxlength="128" required autocomplete="new-password">
                <c:if test="${not empty errores.confirmacion}"><div class="campo-error"><c:out value="${errores.confirmacion}"/></div></c:if>

                <button type="submit">Registrarme</button>
            </form>

            <p class="pie">¿Ya tienes cuenta? <a href="${pageContext.request.contextPath}/login">Inicia sesión</a></p>
        </main>
    </body>
</html>