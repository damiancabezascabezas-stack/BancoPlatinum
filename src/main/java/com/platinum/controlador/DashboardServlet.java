package com.platinum.controlador;

import java.io.IOException;
import java.sql.SQLException;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.platinum.dao.PersonaDAO;
import com.platinum.dao.CuentaCorrienteDAO;
import com.platinum.dao.TransaccionDAO;

@WebServlet("/dashboard")
public class DashboardServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final PersonaDAO personaDAO =
        new PersonaDAO();

    private final CuentaCorrienteDAO cuentaDAO =
        new CuentaCorrienteDAO();

    private final TransaccionDAO transaccionDAO =
        new TransaccionDAO();

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        try {

            request.setAttribute(
                "totalClientes",
                personaDAO.contar()
            );

            request.setAttribute(
                "totalCuentas",
                cuentaDAO.contar()
            );

            request.setAttribute(
                "totalTransferencias",
                transaccionDAO.contar()
            );

            request.setAttribute(
                "saldoTotal",
                cuentaDAO.obtenerSaldoTotal()
            );

            request.setAttribute(
                "totalTransferido",
                transaccionDAO.obtenerTotalTransferido()
            );

            request.setAttribute(
                "paginaActual", "dashboard"
            );

        } catch (SQLException e) {

            log("Error al cargar el dashboard", e);

            request.setAttribute(
                "error",
                "No fue posible cargar los indicadores."
            );
        }

        request.getRequestDispatcher(
            "/WEB-INF/vistas/dashboard.jsp"
        ).forward(request, response);
    }
}