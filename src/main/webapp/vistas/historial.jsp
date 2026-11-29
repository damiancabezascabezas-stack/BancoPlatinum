<%@ page contentType="text/html;charset=UTF-8"
    pageEncoding="UTF-8" %>

<%@ taglib prefix="c"
    uri="http://java.sun.com/jsp/jstl/core" %>

<%@ taglib prefix="fmt"
    uri="http://java.sun.com/jsp/jstl/fmt" %>

<%@ taglib prefix="fn"
    uri="http://java.sun.com/jsp/jstl/functions" %>

<!DOCTYPE html>
<html lang="es">

<head>

    <meta charset="UTF-8">

    <meta name="viewport"
          content="width=device-width, initial-scale=1.0">

    <title>Banco Platinum | Historial</title>

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/css/estilos.css">

</head>

<body>

    <fmt:setLocale value="es_CL"/>

    <div class="app-layout">

        <jsp:include page="componentes/menu.jsp"/>

        <div class="app-principal">

            <jsp:include page="componentes/encabezado.jsp"/>

            <main class="contenido">

                <div class="pagina-encabezado">

                    <h1>Historial de transferencias</h1>

                    <p>
                        Consulta y seguimiento de las
                        operaciones bancarias registradas.
                    </p>

                </div>

                <!-- MENSAJES -->

                <c:if test="${not empty error}">

                    <div class="alerta alerta-error"
                         id="mensajeError"
                         role="alert">

                        <c:out value="${error}"/>

                    </div>

                </c:if>

                <!-- RESUMEN -->

                <section class="resumen-grid">

                    <article class="indicador">

                        <div class="indicador-superior">

                            <span class="indicador-etiqueta">

                                Operaciones mostradas

                            </span>

                            <div class="indicador-icono">

                                ⇄

                            </div>

                        </div>

                        <strong class="indicador-valor"
                                id="cantidadOperaciones">

                            <c:choose>

                                <c:when test="${not empty error}">

                                    —

                                </c:when>

                                <c:otherwise>

                                    ${fn:length(transacciones)}

                                </c:otherwise>

                            </c:choose>

                        </strong>

                        <p class="indicador-detalle">

                            Transferencias según el filtro aplicado

                        </p>

                    </article>

                    <article class="resumen-financiero">

                        <p>Total general transferido</p>

                        <strong>

                            <c:choose>

                                <c:when test="${not empty totalTransferido}">

                                    <fmt:formatNumber
                                        value="${totalTransferido}"
                                        type="currency"
                                        currencySymbol="$"
                                        minFractionDigits="0"
                                        maxFractionDigits="2"/>

                                </c:when>

                                <c:otherwise>—</c:otherwise>

                            </c:choose>

                        </strong>

                        <small>

                            Monto acumulado de todas
                            las transferencias

                        </small>

                    </article>

                </section>

                <!-- LISTADO DE TRANSFERENCIAS -->

                <section class="panel">

                    <div class="panel-encabezado">

                        <h2>Operaciones registradas</h2>

                        <p>
                            Consulte el detalle de las
                            transferencias realizadas.
                        </p>

                    </div>

                    <div class="panel-cuerpo">

                        <!-- FILTRO -->

                        <form action="${pageContext.request.contextPath}/historial"
                              method="get"
                              class="buscador">

                            <select id="filtroHistorial"
                                    name="idCuenta"
                                    class="form-control">

                                <option value="">

                                    Todas las cuentas

                                </option>

                                <c:forEach var="cuenta"
                                           items="${cuentas}">

                                    <option
                                        value="${cuenta.idCuenta}"
                                        ${cuentaSeleccionada eq cuenta.idCuenta
                                          ? 'selected' : ''}>

                                        Cuenta N.º

                                        <c:out value="${cuenta.idCuenta}"/>

                                        -

                                        <c:out value="${cuenta.rutCliente}"/>

                                    </option>

                                </c:forEach>

                            </select>

                            <button type="submit"
                                    class="btn btn-primario">

                                Filtrar

                            </button>

                            <a href="${pageContext.request.contextPath}/historial"
                               class="btn btn-secundario">

                                Mostrar todas

                            </a>

                        </form>

                        <!-- TABLA -->

                        <div class="tabla-responsive">

                            <table class="tabla"
                                   id="tablaHistorial">

                                <thead>

                                    <tr>

                                        <th>ID</th>

                                        <th>Fecha</th>

                                        <th>Cuenta origen</th>

                                        <th>RUT origen</th>

                                        <th>RUT destinatario</th>

                                        <th>Banco destino</th>

                                        <th>Tipo de cuenta</th>

                                        <th>Cuenta destino</th>

                                        <th class="texto-derecha">

                                            Monto

                                        </th>

                                        <th>Estado</th>

                                    </tr>

                                </thead>

                                <tbody>

                                    <c:forEach var="transaccion"
                                               items="${transacciones}">

                                        <tr>

                                            <td>

                                                <c:out value="${transaccion.id}"/>

                                            </td>

                                            <td>

                                                <c:out value="${transaccion.fecha}"/>

                                            </td>

                                            <td>

                                                <c:out value="${transaccion.idCuenta}"/>

                                            </td>

                                            <td>

                                                <c:out value="${transaccion.rutCliente}"/>

                                            </td>

                                            <td>

                                                <c:out value="${transaccion.rutDueno}"/>

                                            </td>

                                            <td>

                                                <c:out value="${transaccion.bancoDestino}"/>

                                            </td>

                                            <td>

                                                <c:out value="${transaccion.tipoCuenta}"/>

                                            </td>

                                            <td>

                                                <c:out value="${transaccion.cuentaTransferencia}"/>

                                            </td>

                                            <td class="texto-derecha texto-verde">

                                                <fmt:formatNumber
                                                    value="${transaccion.montoTransferencia}"
                                                    type="currency"
                                                    currencySymbol="$"
                                                    minFractionDigits="0"
                                                    maxFractionDigits="2"/>

                                            </td>

                                            <td>

                                                <span class="etiqueta-estado">

                                                    Realizada

                                                </span>

                                            </td>

                                        </tr>

                                    </c:forEach>

                                    <c:if test="${empty transacciones}">

                                        <tr>

                                            <td colspan="10"
                                                class="tabla-vacia">

                                                No se encontraron
                                                transferencias registradas.

                                            </td>

                                        </tr>

                                    </c:if>

                                </tbody>

                            </table>

                        </div>

                    </div>

                </section>

                <a href="${pageContext.request.contextPath}/transferencias"
                   class="btn btn-primario">

                    Realizar nueva transferencia

                </a>

            </main>

            <jsp:include page="componentes/pie.jsp"/>

        </div>

    </div>

</body>

</html>