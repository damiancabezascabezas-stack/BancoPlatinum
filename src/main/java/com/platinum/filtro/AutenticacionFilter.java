package com.platinum.filtro;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@WebFilter(urlPatterns = {
    "/dashboard",
    "/clientes",
    "/cuentas",
    "/transferencias",
    "/historial",
    "/logout"
})
public class AutenticacionFilter implements Filter {

    @Override
    public void init(FilterConfig filterConfig)
            throws ServletException {

        // Inicialización del filtro.
    }

    @Override
    public void doFilter(
            ServletRequest request,
            ServletResponse response,
            FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req =
            (HttpServletRequest) request;

        HttpServletResponse res =
            (HttpServletResponse) response;

        req.setCharacterEncoding("UTF-8");

        res.setCharacterEncoding("UTF-8");

        HttpSession sesion =
            req.getSession(false);

        // VALIDAR SESIÓN

        if (sesion == null
                || sesion.getAttribute("ejecutivo") == null) {

            res.sendRedirect(
                req.getContextPath() + "/login"
            );

            return;
        }

        // EVITAR ALMACENAMIENTO DE PÁGINAS PRIVADAS

        res.setHeader(
            "Cache-Control",
            "no-cache, no-store, must-revalidate"
        );

        res.setHeader(
            "Pragma", "no-cache"
        );

        res.setDateHeader(
            "Expires", 0
        );

        // VALIDAR TOKEN CSRF EN SOLICITUDES POST

        if ("POST".equalsIgnoreCase(req.getMethod())) {

            String tokenSesion =
                (String) sesion.getAttribute("csrfToken");

            String tokenFormulario =
                req.getParameter("csrfToken");

            if (tokenSesion == null
                    || tokenFormulario == null
                    || !MessageDigest.isEqual(
                        tokenSesion.getBytes(
                            StandardCharsets.UTF_8
                        ),
                        tokenFormulario.getBytes(
                            StandardCharsets.UTF_8
                        )
                    )) {

                res.sendError(
                    HttpServletResponse.SC_FORBIDDEN,
                    "Solicitud no autorizada."
                );

                return;
            }
        }

        // CONTINUAR HACIA EL CONTROLADOR

        chain.doFilter(request, response);
    }

    @Override
    public void destroy() {

        // Liberación de recursos.
    }
}