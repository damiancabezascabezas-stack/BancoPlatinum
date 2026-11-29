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

    <title>Banco Platinum | Transferencias</title>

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

                    <h1>Transferencias bancarias</h1>

                    <p>
                        Registro de transferencias hacia
                        distintas instituciones bancarias.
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

                <c:if test="${param.resultado eq 'exitosa'}">

                    <div class="alerta alerta-exito"
                         id="mensajeExito">

                        Transferencia realizada correctamente.

                        <a href="${pageContext.request.contextPath}/historial">

                            <strong>Consultar historial.</strong>

                        </a>

                    </div>

                </c:if>

                <!-- FORMULARIO -->

                <section class="panel">

                    <div class="panel-encabezado">

                        <h2>Nueva transferencia</h2>

                        <p>
                            Complete los datos de origen,
                            destino y monto de la operación.
                        </p>

                    </div>

                    <div class="panel-cuerpo">

                        <c:if test="${empty cuentas}">

                            <div class="alerta alerta-info">

                                No existen cuentas corrientes
                                disponibles.

                                <a href="${pageContext.request.contextPath}/cuentas">

                                    <strong>Abrir cuenta corriente.</strong>

                                </a>

                            </div>

                        </c:if>

                        <form action="${pageContext.request.contextPath}/transferencias"
                              method="post"
                              id="formTransferencia">

                            <input type="hidden"
                                   name="csrfToken"
                                   value="${sessionScope.csrfToken}">

                            <div class="form-grid">

                                <!-- CUENTA DE ORIGEN -->

                                <div class="form-grupo form-completo">

                                    <label for="idCuenta">

                                        Cuenta de origen
                                        <span class="campo-obligatorio">*</span>

                                    </label>

                                    <select id="idCuenta"
                                            name="idCuenta"
                                            class="form-control"
                                            required>

                                        <option value="">

                                            Seleccione una cuenta corriente

                                        </option>

                                        <c:forEach var="cuenta"
                                                   items="${cuentas}">

                                            <option
                                                value="${cuenta.idCuenta}"
                                                data-saldo="${cuenta.monto}"
                                                ${not empty error
                                                  and param.idCuenta eq cuenta.idCuenta
                                                  ? 'selected' : ''}>

                                                Cuenta N.º

                                                <c:out value="${cuenta.idCuenta}"/>

                                                -

                                                <c:out value="${cuenta.rutCliente}"/>

                                            </option>

                                        </c:forEach>

                                    </select>

                                </div>

                                <!-- SALDO DISPONIBLE -->

                                <div class="form-grupo form-completo">

                                    <div class="alerta alerta-info">

                                        <p>Saldo disponible</p>

                                        <h2 id="saldoDisponible"
                                            aria-live="polite">

                                            $0

                                        </h2>

                                    </div>

                                </div>

                                <!-- DESTINATARIO -->

                                <div class="form-grupo form-completo">

                                    <label for="rutDueno">

                                        Destinatario
                                        <span class="campo-obligatorio">*</span>

                                    </label>

                                    <select id="rutDueno"
                                            name="rutDueno"
                                            class="form-control"
                                            required>

                                        <option value="">

                                            Seleccione un destinatario

                                        </option>

                                        <c:forEach var="cliente"
                                                   items="${clientes}">

                                            <option
                                                value="<c:out value='${cliente.rut}'/>"
                                                ${not empty error
                                                  and param.rutDueno eq cliente.rut
                                                  ? 'selected' : ''}>

                                                <c:out value="${cliente.rut}"/>

                                                -

                                                <c:out value="${cliente.nombre}"/>

                                                <c:out value="${cliente.apellido}"/>

                                            </option>

                                        </c:forEach>

                                    </select>

                                </div>

                                <!-- BANCO DESTINO -->

                                <div class="form-grupo">

                                    <label for="bancoDestino">

                                        Banco de destino
                                        <span class="campo-obligatorio">*</span>

                                    </label>

                                    <select id="bancoDestino"
                                            name="bancoDestino"
                                            class="form-control"
                                            required>

                                        <option value="">
                                            Seleccione un banco
                                        </option>

                                        <c:forEach var="banco"
                                                   items="${bancos}">

                                            <option
                                                value="<c:out value='${banco}'/>"
                                                ${not empty error
                                                  and param.bancoDestino eq banco
                                                  ? 'selected' : ''}>

                                                <c:out value="${banco}"/>

                                            </option>

                                        </c:forEach>

                                    </select>

                                </div>

                                <!-- TIPO DE CUENTA -->

                                <div class="form-grupo">

                                    <label for="tipoCuenta">

                                        Tipo de cuenta
                                        <span class="campo-obligatorio">*</span>

                                    </label>

                                    <select id="tipoCuenta"
                                            name="tipoCuenta"
                                            class="form-control"
                                            required>

                                        <option value="">
                                            Seleccione tipo de cuenta
                                        </option>

                                        <c:forEach var="tipo"
                                                   items="${tiposCuenta}">

                                            <option
                                                value="<c:out value='${tipo}'/>"
                                                ${not empty error
                                                  and param.tipoCuenta eq tipo
                                                  ? 'selected' : ''}>

                                                <c:out value="${tipo}"/>

                                            </option>

                                        </c:forEach>

                                    </select>

                                </div>

                                <!-- NÚMERO DE CUENTA DESTINO -->

                                <div class="form-grupo">

                                    <label for="cuentaTransferencia">

                                        Número de cuenta de destino
                                        <span class="campo-obligatorio">*</span>

                                    </label>

                                    <input type="text"
                                           id="cuentaTransferencia"
                                           name="cuentaTransferencia"
                                           class="form-control"
                                           maxlength="30"
                                           pattern="[0-9]{1,30}"
                                           inputmode="numeric"
                                           placeholder="Ingrese número de cuenta"
                                           value="<c:out value='${not empty error ? param.cuentaTransferencia : ""}'/>"
                                           required>

                                </div>

                                <!-- MONTO TRANSFERENCIA -->

                                <div class="form-grupo">

                                    <label for="monto">

                                        Monto a transferir (CLP)
                                        <span class="campo-obligatorio">*</span>

                                    </label>

                                    <input type="number"
                                           id="monto"
                                           name="monto"
                                           class="form-control"
                                           min="1"
                                           step="1"
                                           placeholder="0"
                                           value="<c:out value='${not empty error ? param.monto : ""}'/>"
                                           required>

                                </div>

                            </div>

                            <!-- SALDO PROYECTADO -->

                            <div class="alerta alerta-info">

                                <p>
                                    Saldo estimado después
                                    de la transferencia:
                                </p>

                                <strong id="saldoRestante"
                                        aria-live="polite">

                                    $0

                                </strong>

                            </div>

                            <div class="alerta alerta-error"
                                 id="alertaSaldo"
                                 role="alert"
                                 hidden>

                                El monto ingresado supera
                                el saldo disponible.

                            </div>

                            <div class="form-acciones">

                                <button type="submit"
                                        id="btnTransferir"
                                        class="btn btn-primario"
                                        ${empty cuentas or empty clientes
                                          ? 'disabled' : ''}>

                                    Confirmar transferencia

                                </button>

                                <a href="${pageContext.request.contextPath}/transferencias"
                                   class="btn btn-secundario">

                                    Cancelar

                                </a>

                            </div>

                        </form>

                    </div>

                </section>

                <div class="alerta alerta-info">

                    Las transferencias realizadas en esta
                    plataforma corresponden a operaciones
                    simuladas y no generan movimientos
                    bancarios reales.

                </div>

            </main>

            <jsp:include page="componentes/pie.jsp"/>

        </div>

    </div>

    <script src="${pageContext.request.contextPath}/js/transferencias.js"></script>

</body>

</html>