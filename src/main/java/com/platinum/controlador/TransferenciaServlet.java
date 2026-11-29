package com.platinum.controlador;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.platinum.dao.CuentaCorrienteDAO;
import com.platinum.dao.PersonaDAO;
import com.platinum.dao.TransaccionDAO;
import com.platinum.modelo.Transaccion;

@WebServlet("/transferencias")
public class TransferenciaServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final CuentaCorrienteDAO cuentaDAO =
        new CuentaCorrienteDAO();

    private final PersonaDAO personaDAO =
        new PersonaDAO();

    private final TransaccionDAO transaccionDAO =
        new TransaccionDAO();

    private static final List<String> BANCOS = List.of(
        "BancoEstado",
        "Banco de Chile",
        "Banco Santander",
        "Banco BCI",
        "Scotiabank",
        "Banco Itaú",
        "Banco Falabella",
        "Banco Ripley",
        "Banco Security",
        "Banco BICE",
        "Otro banco"
    );

    private static final List<String> TIPOS_CUENTA = List.of(
        "Cuenta Corriente",
        "Cuenta Vista",
        "Cuenta RUT",
        "Cuenta de Ahorro"
    );

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        try {

            request.setAttribute(
                "cuentas",
                cuentaDAO.listar()
            );

            request.setAttribute(
                "clientes",
                personaDAO.listar()
            );

        } catch (SQLException e) {

            log("Error al cargar transferencias", e);

            request.setAttribute(
                "error",
                "No fue posible cargar los datos."
            );
        }

        request.setAttribute(
            "bancos", BANCOS
        );

        request.setAttribute(
            "tiposCuenta", TIPOS_CUENTA
        );

        request.setAttribute(
            "paginaActual", "transferencias"
        );

        request.getRequestDispatcher(
            "/WEB-INF/vistas/transferencias.jsp"
        ).forward(request, response);
    }

    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        try {

            String idCuentaTexto =
                obtenerParametro(request, "idCuenta");

            String rutDueno =
                obtenerParametro(request, "rutDueno");

            String bancoDestino =
                obtenerParametro(request, "bancoDestino");

            String tipoCuenta =
                obtenerParametro(request, "tipoCuenta");

            String cuentaTransferencia =
                obtenerParametro(
                    request, "cuentaTransferencia"
                );

            String montoTexto =
                obtenerParametro(request, "monto");

            // VALIDAR CAMPOS OBLIGATORIOS

            if (idCuentaTexto.isBlank()
                    || rutDueno.isBlank()
                    || bancoDestino.isBlank()
                    || tipoCuenta.isBlank()
                    || cuentaTransferencia.isBlank()
                    || montoTexto.isBlank()) {

                throw new IllegalArgumentException(
                    "Debe completar todos los campos."
                );
            }

            // VALIDAR BANCO Y TIPO DE CUENTA

            if (!BANCOS.contains(bancoDestino)) {

                throw new IllegalArgumentException(
                    "El banco seleccionado no es válido."
                );
            }

            if (!TIPOS_CUENTA.contains(tipoCuenta)) {

                throw new IllegalArgumentException(
                    "El tipo de cuenta no es válido."
                );
            }

            // VALIDAR CUENTA DE DESTINO

            if (!cuentaTransferencia.matches(
                    "^[0-9]{1,30}$")) {

                throw new IllegalArgumentException(
                    "El número de cuenta de destino "
                    + "debe contener entre 1 y 30 dígitos."
                );
            }

            int idCuenta =
                Integer.parseInt(idCuentaTexto);

            BigDecimal monto =
                new BigDecimal(montoTexto);
            
            if (monto.stripTrailingZeros().scale() > 0) {

                throw new IllegalArgumentException(
                    "El monto debe expresarse en pesos "
                    + "chilenos sin decimales."
                );
            }

            if (personaDAO.buscarPorRut(rutDueno) == null) {

                throw new IllegalArgumentException(
                    "El destinatario seleccionado no existe."
                );
            }

            if (idCuenta <= 0) {

                throw new IllegalArgumentException(
                    "La cuenta de origen no es válida."
                );
            }

            if (monto.signum() <= 0) {

                throw new IllegalArgumentException(
                    "El monto debe ser superior a cero."
                );
            }

            // PREPARAR TRANSFERENCIA

            Transaccion transaccion =
                new Transaccion();

            transaccion.setIdCuenta(idCuenta);

            transaccion.setRutDueno(rutDueno);

            transaccion.setBancoDestino(bancoDestino);

            transaccion.setTipoCuenta(tipoCuenta);

            transaccion.setCuentaTransferencia(
                cuentaTransferencia
            );

            transaccion.setMontoTransferencia(monto);

            // EJECUTAR TRANSFERENCIA

            if (!transaccionDAO.transferir(transaccion)) {

                throw new SQLException(
                    "No se pudo completar la transferencia."
                );
            }

            response.sendRedirect(
                request.getContextPath()
                + "/transferencias?resultado=exitosa"
            );

            return;

        } catch (NumberFormatException e) {

            request.setAttribute(
                "error",
                "La cuenta o el monto ingresado no es válido."
            );

        } catch (IllegalArgumentException e) {

            request.setAttribute(
                "error", e.getMessage()
            );

        } catch (SQLException e) {

            log("Error durante la transferencia", e);

            request.setAttribute(
                "error",
                "No fue posible completar la transferencia."
            );
        }

        doGet(request, response);
    }

    private String obtenerParametro(
            HttpServletRequest request,
            String nombre) {

        String valor =
            request.getParameter(nombre);

        return valor == null ? "" : valor.trim();
    }
}
