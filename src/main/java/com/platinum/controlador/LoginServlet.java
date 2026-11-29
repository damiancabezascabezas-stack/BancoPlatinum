package com.platinum.controlador;

import java.io.IOException;
import java.sql.SQLException;
import java.util.UUID;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import com.platinum.dao.UsuarioDAO;
import com.platinum.modelo.Ejecutivo;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private final UsuarioDAO usuarioDAO =
        new UsuarioDAO();

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession sesion = request.getSession(false);

        if (sesion != null
                && sesion.getAttribute("ejecutivo") != null) {

            response.sendRedirect(
                request.getContextPath() + "/dashboard"
            );

            return;
        }

        request.getRequestDispatcher(
            "/login.jsp"
        ).forward(request, response);
    }

    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String usuario =
            request.getParameter("usuario");

        String password =
            request.getParameter("password");

        if (usuario == null || usuario.isBlank()
                || password == null || password.isBlank()) {

            request.setAttribute(
                "error",
                "Debe ingresar el usuario y la contraseña."
            );

            request.getRequestDispatcher(
                "/login.jsp"
            ).forward(request, response);

            return;
        }

        try {

            Ejecutivo ejecutivo =
                usuarioDAO.autenticar(usuario, password);

            if (ejecutivo != null) {

                HttpSession sesionAnterior =
                    request.getSession(false);

                if (sesionAnterior != null) {
                    sesionAnterior.invalidate();
                }

                HttpSession sesion =
                    request.getSession(true);

                sesion.setAttribute(
                    "ejecutivo", ejecutivo
                );

                sesion.setAttribute(
                    "nombreUsuario", usuario.trim()
                );

                sesion.setAttribute(
                    "csrfToken", UUID.randomUUID().toString()
                );

                // Sesión válida durante 30 minutos
                // de inactividad.

                sesion.setMaxInactiveInterval(30 * 60);

                response.sendRedirect(
                    request.getContextPath()
                    + "/dashboard"
                );

            } else {

                request.setAttribute(
                    "error",
                    "Usuario o contraseña incorrectos."
                );

                request.getRequestDispatcher(
                    "/login.jsp"
                ).forward(request, response);
            }

        } catch (SQLException e) {

            log("Error durante la autenticación", e);

            request.setAttribute(
                "error",
                "No fue posible iniciar sesión. "
                + "Intente nuevamente."
            );

            request.getRequestDispatcher(
                "/login.jsp"
            ).forward(request, response);
        }
    }
}