<%@ page pageEncoding="UTF-8" %>

<%@ taglib prefix="c"
    uri="http://java.sun.com/jsp/jstl/core" %>

<header class="topbar">

    <div class="topbar-titulo">

        Banco Platinum / Portal de ejecutivos

    </div>

    <div class="perfil">

        <div class="perfil-avatar">

            EP

        </div>

        <div class="perfil-datos">

            <strong>

                <c:out value="${sessionScope.ejecutivo.nombre}"/>

            </strong>

            <small>

                <c:out value="${sessionScope.ejecutivo.departamento}"/>

            </small>

        </div>

    </div>

</header>