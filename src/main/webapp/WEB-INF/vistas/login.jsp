<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="es">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1">
        <title>Iniciar sesión - ComponentesPC</title>
        <style>
            body { font-family: system-ui, sans-serif; background: #f3f4f6; margin: 0; }
            main { max-width: 380px; margin: 60px auto; background: #fff; padding: 28px; border-radius: 8px; box-shadow: 0 1px 4px rgba(0,0,0,.15); }
            h1 { margin-top: 0; font-size: 1.4rem; }
            label { display: block; margin-top: 14px; font-weight: 600; }
            input { width: 100%; box-sizing: border-box; padding: 8px; margin-top: 4px; }
            button { margin-top: 20px; width: 100%; padding: 10px; background: #1d4ed8; color: #fff; border: 0; border-radius: 4px; font-size: 1rem; cursor: pointer; }
            .error { background: #fee2e2; color: #991b1b; padding: 8px; border-radius: 4px; margin-bottom: 8px; }
            .ok { background: #dcfce7; color: #166534; padding: 8px; border-radius: 4px; margin-bottom: 8px; }
            p.pie { text-align: center; margin-bottom: 0; }
        </style>
    </head>
    <body>
        <main>
            <h1>Iniciar sesión</h1>

            <c:if test="${param.registrado == '1'}"><div class="ok">Cuenta creada. Ya puedes iniciar sesión.</div></c:if>
            <c:if test="${param.salida == '1'}"><div class="ok">Has cerrado la sesión.</div></c:if>
            <c:if test="${not empty error}"><div class="error"><c:out value="${error}"/></div></c:if>

            <form method="post" action="${pageContext.request.contextPath}/login" autocomplete="on">
                <label for="nomUsuario">Usuario</label>
                <input id="nomUsuario" name="nomUsuario" maxlength="50" required autofocus
                       value="<c:out value='${v_nomUsuario}'/>">

                <label for="password">Contraseña</label>
                <input id="password" name="password" type="password" maxlength="128" required>

                <button type="submit">Entrar</button>
            </form>

            <p class="pie">¿No tienes cuenta? <a href="${pageContext.request.contextPath}/registro">Regístrate</a></p>
        </main>
    </body>
</html>