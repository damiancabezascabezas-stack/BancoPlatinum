<%@ page contentType="text/html;charset=UTF-8"
    pageEncoding="UTF-8" %>

<%@ taglib prefix="c"
    uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html lang="es">

<head>

    <meta charset="UTF-8">

    <meta name="viewport"
          content="width=device-width, initial-scale=1.0">

    <title>Banco Platinum | Inicio de sesión</title>

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/css/estilos.css">

</head>

<body class="login-body">

    <!-- ENCABEZADO -->

    <header class="header-publico">

        <a href="${pageContext.request.contextPath}/"
           class="marca">

            <div class="logo-simbolo"></div>

            <div class="logo-texto">
                <strong>PLATINUM</strong>
                <small>BANCO</small>
            </div>

        </a>

        <a class="btn btn-outline"
           href="${pageContext.request.contextPath}/">

            Volver al inicio

        </a>

    </header>

    <!-- FORMULARIO DE ACCESO -->

    <main class="login-contenedor">

        <section class="login-card">

            <div class="login-encabezado">

                <div class="login-icono">

                    <svg width="30"
                         height="30"
                         viewBox="0 0 24 24"
                         fill="none"
                         stroke="currentColor"
                         stroke-width="1.7">

                        <path d="M12 22s8-4 8-11V5l-8-3-8 3v6c0 7 8 11 8 11z"/>

                        <path d="m9 12 2 2 4-4"/>

                    </svg>

                </div>

                <h1>Bienvenido</h1>

                <p>
                    Portal de acceso para ejecutivos
                    de Banco Platinum.
                </p>

            </div>

            <!-- MENSAJE DE ERROR -->

            <c:if test="${not empty error}">

                <div class="alerta alerta-error"
                     id="mensajeError"
                     role="alert">

                    <c:out value="${error}"/>

                </div>

            </c:if>

            <!-- FORMULARIO -->

            <form action="${pageContext.request.contextPath}/login"
                  method="post"
                  id="formLogin">

                <div class="form-grupo">

                    <label for="usuario">

                        Nombre de usuario

                    </label>

                    <input type="text"
                           id="usuario"
                           name="usuario"
                           class="form-control"
                           placeholder="Ingrese su usuario"
                           maxlength="50"
                           autocomplete="username"
                           required
                           autofocus>

                </div>

                <div class="form-grupo">

                    <label for="password">

                        Contraseña

                    </label>

                    <input type="password"
                           id="password"
                           name="password"
                           class="form-control"
                           placeholder="Ingrese su contraseña"
                           maxlength="72"
                           autocomplete="current-password"
                           required>

                </div>

                <button type="submit"
                        id="btnIngresar"
                        class="btn btn-primario btn-bloque">

                    Iniciar sesión

                </button>

            </form>

            <div class="login-pie">

                Acceso exclusivo para personal autorizado.

            </div>

        </section>

    </main>

    <!-- PIE DE PÁGINA -->

    <footer class="footer-publico">

        Banco Platinum |
        Sistema de gestión bancaria

    </footer>

</body>

</html>