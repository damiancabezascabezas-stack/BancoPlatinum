package com.platinum.controlador;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.platinum.dao.CuentaCorrienteDAO;
import com.platinum.dao.PersonaDAO;
import com.platinum.modelo.CuentaCorriente;
import com.platinum.modelo.Ejecutivo;

@WebServlet("/cuentas")
public class CuentaServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final CuentaCorrienteDAO cuentaDAO =
        new CuentaCorrienteDAO();

    private final PersonaDAO personaDAO =
        new PersonaDAO();

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        String filtro =
            request.getParameter("filtro");

        try {

            request.setAttribute(
                "clientes",
                personaDAO.listar()
            );

            if (filtro != null && !filtro.isBlank()) {

                filtro = filtro.trim()
                    .replace(".", "")
                    .toUpperCase(java.util.Locale.ROOT);

                request.setAttribute(
                    "cuentas",
                    cuentaDAO.buscarPorRut(filtro)
                );

            } else {

                request.setAttribute(
                    "cuentas",
                    cuentaDAO.listar()
                );
            }

            request.setAttribute(
                "filtro", filtro
            );

        } catch (SQLException e) {

            log("Error al consultar cuentas", e);

            request.setAttribute(
                "error",
                "No fue posible consultar las cuentas."
            );
        }

        request.setAttribute(
            "paginaActual", "cuentas"
        );

        request.getRequestDispatcher(
            "/WEB-INF/vistas/cuentas.jsp"
        ).forward(request, response);
    }

    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String rutCliente =
            request.getParameter("rutCliente");

        String montoTexto =
            request.getParameter("monto");

        Ejecutivo ejecutivo =
            (Ejecutivo) request.getSession()
                .getAttribute("ejecutivo");

        try {

            if (rutCliente == null
                    || rutCliente.isBlank()
                    || montoTexto == null
                    || montoTexto.isBlank()) {

                throw new IllegalArgumentException(
                    "Debe seleccionar un cliente "
                    + "e ingresar el monto inicial."
                );
            }

            rutCliente = rutCliente.trim();

            if (personaDAO.buscarPorRut(rutCliente) == null) {

                throw new IllegalArgumentException(
                    "El cliente seleccionado no existe."
                );
            }

            BigDecimal monto =
                new BigDecimal(montoTexto.trim());
            
            if (monto.stripTrailingZeros().scale() > 0) {

                throw new IllegalArgumentException(
                    "El monto debe expresarse en pesos "
                    + "chilenos sin decimales."
                );
            }

            if (monto.signum() < 0) {

                throw new IllegalArgumentException(
                    "El monto inicial no puede ser negativo."
                );
            }

            CuentaCorriente cuenta =
                new CuentaCorriente();

            cuenta.setRutCliente(rutCliente);

            cuenta.setMonto(monto);

            cuenta.setEjecutivo(
                ejecutivo.getRutEjecutivo()
            );

            if (!cuentaDAO.registrar(cuenta)) {

                throw new SQLException(
                    "No se pudo registrar la cuenta."
                );
            }

            response.sendRedirect(
                request.getContextPath()
                + "/cuentas?resultado=registrado"
            );

            return;

        } catch (NumberFormatException e) {

            request.setAttribute(
                "error",
                "Debe ingresar un monto válido."
            );

        } catch (IllegalArgumentException e) {

            request.setAttribute(
                "error", e.getMessage()
            );

        } catch (SQLException e) {

            log("Error al registrar cuenta", e);

            request.setAttribute(
                "error",
                "No fue posible registrar la cuenta."
            );
        }

        doGet(request, response);
    }
}