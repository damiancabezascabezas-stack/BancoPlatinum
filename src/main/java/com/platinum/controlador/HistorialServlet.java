package com.platinum.controlador;

import java.io.IOException;
import java.sql.SQLException;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.platinum.dao.CuentaCorrienteDAO;
import com.platinum.dao.TransaccionDAO;

@WebServlet("/historial")
public class HistorialServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final TransaccionDAO transaccionDAO =
        new TransaccionDAO();

    private final CuentaCorrienteDAO cuentaDAO =
        new CuentaCorrienteDAO();

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        String idCuentaTexto =
            request.getParameter("idCuenta");

        try {

            request.setAttribute(
                "cuentas",
                cuentaDAO.listar()
            );

            if (idCuentaTexto != null
                    && !idCuentaTexto.isBlank()) {

                int idCuenta =
                    Integer.parseInt(idCuentaTexto);

                if (idCuenta <= 0) {

                    throw new NumberFormatException();
                }

                request.setAttribute(
                    "transacciones",
                    transaccionDAO.buscarPorCuenta(idCuenta)
                );

                request.setAttribute(
                    "cuentaSeleccionada", idCuenta
                );

            } else {

                request.setAttribute(
                    "transacciones",
                    transaccionDAO.listar()
                );
            }

            request.setAttribute(
                "totalTransferido",
                transaccionDAO.obtenerTotalTransferido()
            );

        } catch (NumberFormatException e) {

            request.setAttribute(
                "error",
                "El número de cuenta no es válido."
            );

        } catch (SQLException e) {

            log("Error al consultar historial", e);

            request.setAttribute(
                "error",
                "No fue posible consultar las transferencias."
            );
        }

        request.setAttribute(
            "paginaActual", "historial"
        );

        request.getRequestDispatcher(
            "/WEB-INF/vistas/historial.jsp"
        ).forward(request, response);
    }
}