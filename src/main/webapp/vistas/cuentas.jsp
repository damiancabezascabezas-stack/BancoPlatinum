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

    <title>Banco Platinum | Cuentas corrientes</title>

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

                    <h1>Cuentas corrientes</h1>

                    <p>
                        Apertura, consulta y administración
                        de cuentas bancarias.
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

                <c:if test="${param.resultado eq 'registrado'}">

                    <div class="alerta alerta-exito"
                         id="mensajeExito">

                        Cuenta corriente registrada
                        correctamente.

                    </div>

                </c:if>

                <!-- APERTURA DE CUENTA -->

                <section class="panel">

                    <div class="panel-encabezado">

                        <h2>Abrir cuenta corriente</h2>

                        <p>
                            Seleccione un cliente registrado
                            e ingrese el monto inicial.
                        </p>

                    </div>

                    <div class="panel-cuerpo">

                        <c:if test="${empty clientes}">

                            <div class="alerta alerta-info">

                                Debe registrar al menos un
                                cliente antes de abrir una cuenta.

                                <a href="${pageContext.request.contextPath}/clientes">

                                    <strong>Registrar cliente.</strong>

                                </a>

                            </div>

                        </c:if>

                        <form action="${pageContext.request.contextPath}/cuentas"
                              method="post"
                              id="formCuenta">

                            <input type="hidden"
                                   name="csrfToken"
                                   value="${sessionScope.csrfToken}">

                            <div class="form-grid">

                                <!-- CLIENTE -->

                                <div class="form-grupo form-completo">

                                    <label for="rutCliente">

                                        Cliente titular
                                        <span class="campo-obligatorio">*</span>

                                    </label>

                                    <select id="rutCliente"
                                            name="rutCliente"
                                            class="form-control"
                                            required>

                                        <option value="">
                                            Seleccione un cliente
                                        </option>

                                        <c:forEach var="cliente"
                                                   items="${clientes}">

                                            <option
                                                value="<c:out value='${cliente.rut}'/>"
                                                ${not empty error
                                                  and param.rutCliente eq cliente.rut
                                                  ? 'selected' : ''}>

                                                <c:out value="${cliente.rut}"/>

                                                -

                                                <c:out value="${cliente.nombre}"/>

                                                <c:out value="${cliente.apellido}"/>

                                            </option>

                                        </c:forEach>

                                    </select>

                                </div>

                                <!-- MONTO -->

                                <div class="form-grupo">

                                    <label for="monto">

                                        Monto inicial (CLP)
                                        <span class="campo-obligatorio">*</span>

                                    </label>

                                    <input type="number"
                                           id="monto"
                                           name="monto"
                                           class="form-control"
                                           min="0"
                                           step="1"
                                           placeholder="0"
                                           value="<c:out value='${not empty error ? param.monto : 0}'/>"
                                           required>

                                    <small class="form-ayuda">

                                        Ingrese un monto en pesos
                                        chilenos, sin separadores.

                                    </small>

                                </div>

                                <!-- EJECUTIVO -->

                                <div class="form-grupo">

                                    <label for="ejecutivo">

                                        Ejecutivo responsable

                                    </label>

                                    <input type="text"
                                           id="ejecutivo"
                                           class="form-control"
                                           value="<c:out value='${sessionScope.ejecutivo.nombre}'/>"
                                           readonly>

                                </div>

                            </div>

                            <div class="form-acciones">

                                <button type="submit"
                                        id="btnAbrirCuenta"
                                        class="btn btn-primario"
                                        ${empty clientes ? 'disabled' : ''}>

                                    Abrir cuenta corriente

                                </button>

                                <a href="${pageContext.request.contextPath}/cuentas"
                                   class="btn btn-secundario">

                                    Limpiar formulario

                                </a>

                            </div>

                        </form>

                    </div>

                </section>

                <!-- LISTADO DE CUENTAS -->

                <section class="panel">

                    <div class="panel-encabezado">

                        <h2>Cuentas registradas</h2>

                        <p>
                            Consulte los saldos disponibles
                            de las cuentas corrientes.
                        </p>

                    </div>

                    <div class="panel-cuerpo">

                        <form action="${pageContext.request.contextPath}/cuentas"
                              method="get"
                              class="buscador">

                            <input type="text"
                                   id="filtroCuenta"
                                   name="filtro"
                                   class="form-control"
                                   placeholder="Buscar por RUT del cliente"
                                   value="<c:out value='${filtro}'/>">

                            <button type="submit"
                                    class="btn btn-primario">

                                Buscar

                            </button>

                            <a href="${pageContext.request.contextPath}/cuentas"
                               class="btn btn-secundario">

                                Mostrar todas

                            </a>

                        </form>

                        <div class="tabla-responsive">

                            <table class="tabla"
                                   id="tablaCuentas">

                                <thead>

                                    <tr>
                                        <th>N.º Cuenta</th>
                                        <th>RUT titular</th>
                                        <th class="texto-derecha">
                                            Saldo disponible
                                        </th>
                                        <th>RUT ejecutivo</th>
                                        <th>Acciones</th>
                                    </tr>

                                </thead>

                                <tbody>

                                    <c:forEach var="cuenta"
                                               items="${cuentas}">

                                        <c:url var="urlHistorial"
                                               value="/historial">

                                            <c:param name="idCuenta"
                                                     value="${cuenta.idCuenta}"/>

                                        </c:url>

                                        <tr>

                                            <td>
                                                <c:out value="${cuenta.idCuenta}"/>
                                            </td>

                                            <td>
                                                <c:out value="${cuenta.rutCliente}"/>
                                            </td>

                                            <td class="texto-derecha texto-verde">

                                                <fmt:formatNumber
                                                    value="${cuenta.monto}"
                                                    type="currency"
                                                    currencySymbol="$"
                                                    maxFractionDigits="2"
                                                    minFractionDigits="0"/>

                                            </td>

                                            <td>
                                                <c:out value="${cuenta.ejecutivo}"/>
                                            </td>

                                            <td>

                                                <a href="<c:out value='${urlHistorial}'/>"
                                                   class="btn btn-secundario btn-pequeno">

                                                    Ver historial

                                                </a>

                                            </td>

                                        </tr>

                                    </c:forEach>

                                    <c:if test="${empty cuentas}">

                                        <tr>

                                            <td colspan="5"
                                                class="tabla-vacia">

                                                No se encontraron
                                                cuentas corrientes.

                                            </td>

                                        </tr>

                                    </c:if>

                                </tbody>

                            </table>

                        </div>

                    </div>

                </section>

            </main>

            <jsp:include page="componentes/pie.jsp"/>

        </div>

    </div>

</body>

</html>