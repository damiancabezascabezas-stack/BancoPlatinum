<%@ page contentType="text/html;charset=UTF-8"
    pageEncoding="UTF-8" %>

<%@ taglib prefix="c"
    uri="http://java.sun.com/jsp/jstl/core" %>

<%@ taglib prefix="fmt"
    uri="http://java.sun.com/jsp/jstl/fmt" %>

<!DOCTYPE html>
<html lang="es">

<head>

    <meta charset="UTF-8">

    <meta name="viewport"
          content="width=device-width, initial-scale=1.0">

    <title>Banco Platinum | Panel principal</title>

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/css/estilos.css">

</head>

<body>

    <fmt:setLocale value="es_CL"/>

    <div class="app-layout">

        <!-- MENÚ LATERAL -->

        <jsp:include page="componentes/menu.jsp"/>

        <div class="app-principal">

            <!-- ENCABEZADO -->

            <jsp:include page="componentes/encabezado.jsp"/>

            <!-- CONTENIDO PRINCIPAL -->

            <main class="contenido">

                <div class="pagina-encabezado">

                    <h1 id="tituloDashboard">

                        Panel principal

                    </h1>

                    <p>

                        Bienvenido,

                        <c:out value="${sessionScope.ejecutivo.nombre}"/>.

                        Administre las operaciones
                        de Banco Platinum.

                    </p>

                </div>

                <!-- MENSAJE DE ERROR -->

                <c:if test="${not empty error}">

                    <div class="alerta alerta-error"
                         role="alert">

                        <c:out value="${error}"/>

                    </div>

                </c:if>

                <!-- INDICADORES -->

                <section class="indicadores-grid">

                    <!-- CLIENTES -->

                    <article class="indicador">

                        <div class="indicador-superior">

                            <span class="indicador-etiqueta">

                                Clientes registrados

                            </span>

                            <div class="indicador-icono">

                                ♙

                            </div>

                        </div>

                        <strong class="indicador-valor"
                                id="totalClientes">

                            <c:out value="${totalClientes}"
                                   default="—"/>

                        </strong>

                        <p class="indicador-detalle">

                            Total de clientes del banco

                        </p>

                    </article>

                    <!-- CUENTAS -->

                    <article class="indicador">

                        <div class="indicador-superior">

                            <span class="indicador-etiqueta">

                                Cuentas corrientes

                            </span>

                            <div class="indicador-icono">

                                ▤

                            </div>

                        </div>

                        <strong class="indicador-valor"
                                id="totalCuentas">

                            <c:out value="${totalCuentas}"
                                   default="—"/>

                        </strong>

                        <p class="indicador-detalle">

                            Total de cuentas registradas

                        </p>

                    </article>

                    <!-- TRANSFERENCIAS -->

                    <article class="indicador">

                        <div class="indicador-superior">

                            <span class="indicador-etiqueta">

                                Transferencias

                            </span>

                            <div class="indicador-icono">

                                ⇄

                            </div>

                        </div>

                        <strong class="indicador-valor"
                                id="totalTransferencias">

                            <c:out value="${totalTransferencias}"
                                   default="—"/>

                        </strong>

                        <p class="indicador-detalle">

                            Operaciones realizadas

                        </p>

                    </article>

                </section>

                <!-- RESUMEN FINANCIERO -->

                <section class="resumen-grid">

                    <article class="resumen-financiero">

                        <p>

                            Saldo total administrado

                        </p>

                        <strong id="saldoTotal">

                            <c:choose>

                                <c:when test="${not empty saldoTotal}">

                                    <fmt:formatNumber
                                        value="${saldoTotal}"
                                        type="currency"
                                        currencySymbol="$"
                                        minFractionDigits="0"
                                        maxFractionDigits="2"/>

                                </c:when>

                                <c:otherwise>—</c:otherwise>

                            </c:choose>

                        </strong>

                        <small>

                            Saldo acumulado de cuentas corrientes

                        </small>

                    </article>

                    <article class="resumen-financiero">

                        <p>

                            Total transferido

                        </p>

                        <strong id="totalTransferido">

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

                            Monto acumulado de transferencias

                        </small>

                    </article>

                </section>

                <!-- ACCESOS RÁPIDOS -->

                <section class="panel">

                    <div class="panel-encabezado">

                        <h2>Operaciones frecuentes</h2>

                        <p>

                            Acceda directamente a las
                            principales funcionalidades.

                        </p>

                    </div>

                    <div class="panel-cuerpo">

                        <div class="acciones-grid">

                            <a class="accion-rapida"
                               href="${pageContext.request.contextPath}/clientes">

                                <strong>

                                    Registrar cliente

                                </strong>

                                <p>

                                    Ingresar los datos de
                                    un nuevo cliente.

                                </p>

                            </a>

                            <a class="accion-rapida"
                               href="${pageContext.request.contextPath}/cuentas">

                                <strong>

                                    Abrir cuenta corriente

                                </strong>

                                <p>

                                    Crear una cuenta para
                                    un cliente registrado.

                                </p>

                            </a>

                            <a class="accion-rapida"
                               href="${pageContext.request.contextPath}/transferencias">

                                <strong>

                                    Nueva transferencia

                                </strong>

                                <p>

                                    Registrar una operación
                                    bancaria simulada.

                                </p>

                            </a>

                        </div>

                    </div>

                </section>

                <div class="alerta alerta-info">

                    Banco Platinum es una plataforma de
                    demostración. Las operaciones registradas
                    no generan movimientos bancarios reales.

                </div>

            </main>

            <!-- PIE DE PÁGINA -->

            <jsp:include page="componentes/pie.jsp"/>

        </div>

    </div>

</body>

</html>