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

    <title>Banco Platinum | Clientes</title>

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/css/estilos.css">

</head>

<body>

    <!-- DETERMINAR MODO DEL FORMULARIO -->

    <c:set var="persona"
           value="${not empty formularioPersona
                    ? formularioPersona : personaEditar}"/>

    <c:set var="editando"
           value="${not empty formularioPersona
                    ? accionFormulario eq 'actualizar'
                    : not empty personaEditar}"/>

    <div class="app-layout">

        <jsp:include page="componentes/menu.jsp"/>

        <div class="app-principal">

            <jsp:include page="componentes/encabezado.jsp"/>

            <main class="contenido">

                <div class="pagina-encabezado">

                    <h1>Administración de clientes</h1>

                    <p>
                        Registro, consulta y actualización
                        de los datos personales.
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

                        Cliente registrado correctamente.

                    </div>

                </c:if>

                <c:if test="${param.resultado eq 'actualizado'}">

                    <div class="alerta alerta-exito"
                         id="mensajeExito">

                        Datos del cliente actualizados
                        correctamente.

                    </div>

                </c:if>

                <!-- FORMULARIO DE CLIENTES -->

                <section class="panel">

                    <div class="panel-encabezado">

                        <h2>

                            ${editando
                              ? 'Editar cliente'
                              : 'Registrar nuevo cliente'}

                        </h2>

                        <p>
                            Complete los datos solicitados.
                        </p>

                    </div>

                    <div class="panel-cuerpo">

                        <form action="${pageContext.request.contextPath}/clientes"
                              method="post"
                              id="formCliente">

                            <input type="hidden"
                                   name="csrfToken"
                                   value="${sessionScope.csrfToken}">

                            <input type="hidden"
                                   name="accion"
                                   value="${editando
                                            ? 'actualizar'
                                            : 'registrar'}">

                            <div class="form-grid">

                                <!-- RUT -->

                                <div class="form-grupo">

                                    <label for="rut">

                                        RUT
                                        <span class="campo-obligatorio">*</span>

                                    </label>

                                    <input type="text"
                                           id="rut"
                                           name="rut"
                                           class="form-control"
                                           placeholder="12345678-5"
                                           maxlength="12"
                                           value="<c:out value='${persona.rut}'/>"
                                           ${editando ? 'readonly' : ''}
                                           required>

                                    <small class="form-ayuda">
                                        Ingrese el RUT sin puntos
                                        y con guion.
                                    </small>

                                </div>

                                <!-- NOMBRE -->

                                <div class="form-grupo">

                                    <label for="nombre">

                                        Nombre
                                        <span class="campo-obligatorio">*</span>

                                    </label>

                                    <input type="text"
                                           id="nombre"
                                           name="nombre"
                                           class="form-control"
                                           maxlength="80"
                                           placeholder="Ingrese nombre"
                                           value="<c:out value='${persona.nombre}'/>"
                                           required>

                                </div>

                                <!-- APELLIDO -->

                                <div class="form-grupo">

                                    <label for="apellido">

                                        Apellido
                                        <span class="campo-obligatorio">*</span>

                                    </label>

                                    <input type="text"
                                           id="apellido"
                                           name="apellido"
                                           class="form-control"
                                           maxlength="80"
                                           placeholder="Ingrese apellido"
                                           value="<c:out value='${persona.apellido}'/>"
                                           required>

                                </div>

                                <!-- TELÉFONO -->

                                <div class="form-grupo">

                                    <label for="telefono">

                                        Teléfono
                                        <span class="campo-obligatorio">*</span>

                                    </label>

                                    <input type="tel"
                                           id="telefono"
                                           name="telefono"
                                           class="form-control"
                                           maxlength="20"
                                           placeholder="+56912345678"
                                           value="<c:out value='${persona.telefono}'/>"
                                           required>

                                </div>

                                <!-- CORREO -->

                                <div class="form-grupo">

                                    <label for="correo">

                                        Correo electrónico
                                        <span class="campo-obligatorio">*</span>

                                    </label>

                                    <input type="email"
                                           id="correo"
                                           name="correo"
                                           class="form-control"
                                           maxlength="120"
                                           placeholder="cliente@correo.cl"
                                           value="<c:out value='${persona.correo}'/>"
                                           required>

                                </div>

                                <!-- DIRECCIÓN -->

                                <div class="form-grupo">

                                    <label for="direccion">

                                        Dirección
                                        <span class="campo-obligatorio">*</span>

                                    </label>

                                    <input type="text"
                                           id="direccion"
                                           name="direccion"
                                           class="form-control"
                                           maxlength="200"
                                           placeholder="Ingrese dirección"
                                           value="<c:out value='${persona.direccion}'/>"
                                           required>

                                </div>

                            </div>

                            <div class="form-acciones">

                                <button type="submit"
                                        id="btnGuardarCliente"
                                        class="btn btn-primario">

                                    ${editando
                                      ? 'Guardar cambios'
                                      : 'Registrar cliente'}

                                </button>

                                <a href="${pageContext.request.contextPath}/clientes"
                                   class="btn btn-secundario">

                                    ${editando
                                      ? 'Cancelar'
                                      : 'Limpiar formulario'}

                                </a>

                            </div>

                        </form>

                    </div>

                </section>

                <!-- LISTADO DE CLIENTES -->

                <section class="panel">

                    <div class="panel-encabezado">

                        <h2>Clientes registrados</h2>

                        <p>
                            Consulte y administre los clientes
                            existentes.
                        </p>

                    </div>

                    <div class="panel-cuerpo">

                        <!-- BUSCADOR -->

                        <form action="${pageContext.request.contextPath}/clientes"
                              method="get"
                              class="buscador">

                            <input type="text"
                                   name="filtro"
                                   id="filtroCliente"
                                   class="form-control"
                                   placeholder="Buscar por RUT o nombre"
                                   value="<c:out value='${filtro}'/>">

                            <button type="submit"
                                    class="btn btn-primario">

                                Buscar

                            </button>

                            <a href="${pageContext.request.contextPath}/clientes"
                               class="btn btn-secundario">

                                Mostrar todos

                            </a>

                        </form>

                        <!-- TABLA -->

                        <div class="tabla-responsive">

                            <table class="tabla"
                                   id="tablaClientes">

                                <thead>

                                    <tr>
                                        <th>RUT</th>
                                        <th>Nombre</th>
                                        <th>Apellido</th>
                                        <th>Dirección</th>
                                        <th>Correo</th>
                                        <th>Teléfono</th>
                                        <th>Acciones</th>
                                    </tr>

                                </thead>

                                <tbody>

                                    <c:forEach var="cliente"
                                               items="${clientes}">

                                        <c:url var="urlEditar"
                                               value="/clientes">

                                            <c:param name="accion"
                                                     value="editar"/>

                                            <c:param name="rut"
                                                     value="${cliente.rut}"/>

                                        </c:url>

                                        <tr>

                                            <td>
                                                <c:out value="${cliente.rut}"/>
                                            </td>

                                            <td>
                                                <c:out value="${cliente.nombre}"/>
                                            </td>

                                            <td>
                                                <c:out value="${cliente.apellido}"/>
                                            </td>

                                            <td>
                                                <c:out value="${cliente.direccion}"/>
                                            </td>

                                            <td>
                                                <c:out value="${cliente.correo}"/>
                                            </td>

                                            <td>
                                                <c:out value="${cliente.telefono}"/>
                                            </td>

                                            <td>

                                                <a href="<c:out value='${urlEditar}'/>"
                                                   class="btn btn-secundario btn-pequeno">

                                                    Editar

                                                </a>

                                            </td>

                                        </tr>

                                    </c:forEach>

                                    <c:if test="${empty clientes}">

                                        <tr>

                                            <td colspan="7"
                                                class="tabla-vacia">

                                                No se encontraron clientes.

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