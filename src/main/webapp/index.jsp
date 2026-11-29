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

    <title>Banco Platinum | Inicio</title>

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/css/estilos.css">

</head>

<body>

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

        <nav class="navegacion-publica">

            <a href="#servicios">Servicios</a>

            <c:choose>

                <c:when test="${not empty sessionScope.ejecutivo}">

                    <a class="btn btn-outline"
                       href="${pageContext.request.contextPath}/dashboard">

                        Mi panel

                    </a>

                </c:when>

                <c:otherwise>

                    <a class="btn btn-outline"
                       href="${pageContext.request.contextPath}/login">

                        Acceso ejecutivos

                    </a>

                </c:otherwise>

            </c:choose>

        </nav>

    </header>

    <!-- PRESENTACIÓN PRINCIPAL -->

    <main>

        <section class="hero">

            <div class="hero-contenido">

                <span class="hero-etiqueta">
                    BANCO PLATINUM
                </span>

                <h1>
                    Una nueva forma de gestionar
                    tus operaciones bancarias.
                </h1>

                <p>
                    Comprometidos con entregar un servicio
                    confiable, eficiente y seguro, mediante
                    soluciones tecnológicas orientadas a
                    las necesidades de nuestros clientes.
                </p>

                <div class="hero-acciones">

                    <a class="btn btn-claro"
                       href="${pageContext.request.contextPath}/login">

                        Ingresar a la plataforma

                    </a>

                    <a class="btn btn-outline"
                       href="#servicios">

                        Conocer servicios

                    </a>

                </div>

            </div>

            <div class="hero-tarjeta"
                 aria-label="Tarjeta bancaria ilustrativa">

                <h2>PLATINUM</h2>

                <div class="chip-tarjeta"></div>

                <div class="tarjeta-numero">
                    •••• •••• •••• 0000
                </div>

                <div class="tarjeta-pie">

                    <span>BANCO PLATINUM</span>

                    <span>PLATINUM</span>

                </div>

            </div>

        </section>

        <!-- SERVICIOS -->

        <section class="seccion-publica"
                 id="servicios">

            <div class="titulo-seccion">

                <h2>Nuestros servicios</h2>

                <p>
                    Gestión bancaria centralizada
                    en una sola plataforma.
                </p>

            </div>

            <div class="servicios-grid">

                <article class="servicio">

                    <div class="servicio-icono">♙</div>

                    <h3>Gestión de clientes</h3>

                    <p>
                        Registro y administración de la
                        información de nuestros clientes,
                        facilitando la atención de los
                        ejecutivos del banco.
                    </p>

                </article>

                <article class="servicio">

                    <div class="servicio-icono">▤</div>

                    <h3>Cuentas corrientes</h3>

                    <p>
                        Apertura y consulta de cuentas
                        corrientes, administración de saldos
                        y seguimiento de las cuentas
                        registradas.
                    </p>

                </article>

                <article class="servicio">

                    <div class="servicio-icono">⇄</div>

                    <h3>Transferencias bancarias</h3>

                    <p>
                        Gestión de transferencias hacia
                        distintas instituciones bancarias
                        y consulta del historial de
                        operaciones.
                    </p>

                </article>

            </div>

        </section>

    </main>

    <!-- PIE DE PÁGINA -->

    <footer class="footer-publico">

        <p>
            Banco Platinum |
            Sistema de gestión bancaria
        </p>

        <p>
            Plataforma de demostración académica.
        </p>

    </footer>

</body>

</html>