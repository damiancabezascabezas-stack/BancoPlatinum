<%@ page pageEncoding="UTF-8" %>

<%@ taglib prefix="c"
    uri="http://java.sun.com/jsp/jstl/core" %>

<aside class="sidebar">

    <!-- LOGOTIPO -->

    <a class="marca"
       href="${pageContext.request.contextPath}/dashboard">

        <div class="logo-simbolo"></div>

        <div class="logo-texto">

            <strong>PLATINUM</strong>

            <small>BANCO</small>

        </div>

    </a>

    <div class="menu-titulo">

        MENÚ PRINCIPAL

    </div>

    <!-- NAVEGACIÓN -->

    <nav class="menu-lateral"
         aria-label="Menú principal">

        <a href="${pageContext.request.contextPath}/dashboard"
           class="menu-link ${paginaActual eq 'dashboard' ? 'activo' : ''}">

            <span class="menu-icono">⌂</span>

            <span>Panel principal</span>

        </a>

        <a href="${pageContext.request.contextPath}/clientes"
           class="menu-link ${paginaActual eq 'clientes' ? 'activo' : ''}">

            <span class="menu-icono">♙</span>

            <span>Clientes</span>

        </a>

        <a href="${pageContext.request.contextPath}/cuentas"
           class="menu-link ${paginaActual eq 'cuentas' ? 'activo' : ''}">

            <span class="menu-icono">▤</span>

            <span>Cuentas corrientes</span>

        </a>

        <a href="${pageContext.request.contextPath}/transferencias"
           class="menu-link ${paginaActual eq 'transferencias' ? 'activo' : ''}">

            <span class="menu-icono">⇄</span>

            <span>Transferencias</span>

        </a>

        <a href="${pageContext.request.contextPath}/historial"
           class="menu-link ${paginaActual eq 'historial' ? 'activo' : ''}">

            <span class="menu-icono">◷</span>

            <span>Historial</span>

        </a>

    </nav>

    <!-- CIERRE DE SESIÓN -->

    <div class="sidebar-pie">

        <form action="${pageContext.request.contextPath}/logout"
              method="post">

            <input type="hidden"
                   name="csrfToken"
                   value="${sessionScope.csrfToken}">

            <button type="submit"
                    id="btnCerrarSesion"
                    class="menu-link logout-btn">

                <span class="menu-icono">↪</span>

                <span>Cerrar sesión</span>

            </button>

        </form>

        <div class="sidebar-version">

            Banco Platinum | Versión 1.0

        </div>

    </div>

</aside>