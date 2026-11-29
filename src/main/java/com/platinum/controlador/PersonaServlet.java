package com.platinum.controlador;

import java.io.IOException;
import java.sql.SQLException;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.platinum.dao.PersonaDAO;
import com.platinum.modelo.Persona;

@WebServlet("/clientes")
public class PersonaServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final PersonaDAO personaDAO =
        new PersonaDAO();

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        String accion =
            request.getParameter("accion");

        String filtro =
            request.getParameter("filtro");

        try {

            // CONSULTAR CLIENTE PARA EDICIÓN

            if ("editar".equals(accion)) {

                String rut =
                    request.getParameter("rut");

                Persona persona =
                    personaDAO.buscarPorRut(rut);

                if (persona != null) {

                    request.setAttribute(
                        "personaEditar", persona
                    );

                } else {

                    request.setAttribute(
                        "error",
                        "El cliente no fue encontrado."
                    );
                }
            }

            // LISTAR O BUSCAR CLIENTES

            if (filtro != null && !filtro.isBlank()) {

                request.setAttribute(
                    "clientes",
                    personaDAO.buscar(filtro)
                );

            } else {

                request.setAttribute(
                    "clientes",
                    personaDAO.listar()
                );
            }

            request.setAttribute(
                "filtro", filtro
            );

        } catch (SQLException e) {

            log("Error al consultar clientes", e);

            request.setAttribute(
                "error",
                "No fue posible consultar los clientes."
            );
        }

        request.setAttribute(
            "paginaActual", "clientes"
        );

        request.getRequestDispatcher(
            "/WEB-INF/vistas/clientes.jsp"
        ).forward(request, response);
    }

    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String accion =
            request.getParameter("accion");

        String rut =
            obtenerParametro(request, "rut")
                .replace(".", "")
                .toUpperCase(java.util.Locale.ROOT);

        String nombre =
            obtenerParametro(request, "nombre");

        String apellido =
            obtenerParametro(request, "apellido");

        String direccion =
            obtenerParametro(request, "direccion");

        String correo =
            obtenerParametro(request, "correo");

        String telefono =
            obtenerParametro(request, "telefono");

        Persona persona = new Persona(
            rut,
            nombre,
            apellido,
            direccion,
            correo,
            telefono
        );

        request.setAttribute(
            "formularioPersona", persona
        );

        request.setAttribute(
            "accionFormulario", accion
        );

        try {

            validarPersona(persona);

            if ("registrar".equals(accion)) {

                if (personaDAO.buscarPorRut(rut) != null) {

                    throw new IllegalArgumentException(
                        "El RUT ingresado ya está registrado."
                    );
                }

                if (!personaDAO.registrar(persona)) {

                    throw new SQLException(
                        "No se pudo registrar el cliente."
                    );
                }

                response.sendRedirect(
                    request.getContextPath()
                    + "/clientes?resultado=registrado"
                );

                return;

            } else if ("actualizar".equals(accion)) {

                if (!personaDAO.actualizar(persona)) {

                    throw new IllegalArgumentException(
                        "El cliente no fue encontrado."
                    );
                }

                response.sendRedirect(
                    request.getContextPath()
                    + "/clientes?resultado=actualizado"
                );

                return;

            } else {

                throw new IllegalArgumentException(
                    "La acción solicitada no es válida."
                );
            }

        } catch (IllegalArgumentException e) {

            request.setAttribute(
                "error", e.getMessage()
            );

        } catch (SQLException e) {

            log("Error al guardar cliente", e);

            request.setAttribute(
                "error",
                "No fue posible guardar los datos del cliente."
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

    private void validarPersona(Persona persona) {

        if (persona.getRut().isBlank()
                || persona.getNombre().isBlank()
                || persona.getApellido().isBlank()
                || persona.getDireccion().isBlank()
                || persona.getCorreo().isBlank()
                || persona.getTelefono().isBlank()) {

            throw new IllegalArgumentException(
                "Debe completar todos los campos."
            );
        }

        if (!validarRut(persona.getRut())) {

            throw new IllegalArgumentException(
                "El RUT ingresado no es válido."
            );
        }

        if (!persona.getCorreo().matches(
                "^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {

            throw new IllegalArgumentException(
                "El correo electrónico no es válido."
            );
        }

        if (!persona.getTelefono().matches(
                "^[+0-9()\\s-]{7,20}$")) {

            throw new IllegalArgumentException(
                "El teléfono ingresado no es válido."
            );
        }

        if (persona.getNombre().length() > 80
                || persona.getApellido().length() > 80
                || persona.getDireccion().length() > 200
                || persona.getCorreo().length() > 120
                || persona.getTelefono().length() > 20) {

            throw new IllegalArgumentException(
                "Uno o más campos superan "
                + "la longitud permitida."
            );
        }
    }

    // VALIDACIÓN DE RUT CHILENO

    private boolean validarRut(String rut) {

        if (!rut.matches("^[1-9][0-9]{6,7}-[0-9K]$")) {

            return false;
        }

        String[] partes = rut.split("-");

        int numero = Integer.parseInt(partes[0]);

        char digitoIngresado =
            partes[1].charAt(0);

        int suma = 0;
        int multiplicador = 2;

        while (numero > 0) {

            suma += (numero % 10) * multiplicador;

            numero /= 10;

            multiplicador++;

            if (multiplicador > 7) {

                multiplicador = 2;
            }
        }

        int resultado = 11 - (suma % 11);

        char digitoCalculado;

        if (resultado == 11) {

            digitoCalculado = '0';

        } else if (resultado == 10) {

            digitoCalculado = 'K';

        } else {

            digitoCalculado =
                Character.forDigit(resultado, 10);
        }

        return digitoIngresado == digitoCalculado;
    }
}