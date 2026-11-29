package com.platinum.config;

import java.sql.SQLException;

import com.platinum.dao.UsuarioDAO;
import com.platinum.dao.PersonaDAO;
import com.platinum.dao.CuentaCorrienteDAO;
import com.platinum.dao.TransaccionDAO;
import com.platinum.modelo.Ejecutivo;

public class PruebaDAO {

    public static void main(String[] args) {

        UsuarioDAO usuarioDAO = new UsuarioDAO();
        PersonaDAO personaDAO = new PersonaDAO();

        CuentaCorrienteDAO cuentaDAO =
            new CuentaCorrienteDAO();

        TransaccionDAO transaccionDAO =
            new TransaccionDAO();

        try {

            System.out.println(
                "===================================="
            );

            System.out.println(
                "BANCO PLATINUM - PRUEBA DAO"
            );

            System.out.println(
                "===================================="
            );

            // PRUEBA DE CREDENCIALES CORRECTAS

            String password = System.getenv().getOrDefault(
                "PLATINUM_TEST_PASSWORD", "Platinum123*"
            );

            Ejecutivo ejecutivo =
                usuarioDAO.autenticar(
                    "ejecutivo", password
                );

            if (ejecutivo != null) {

                System.out.println(
                    "Login correcto: OK"
                );

                System.out.println(
                    "Ejecutivo: " + ejecutivo.getNombre()
                );

                System.out.println(
                    "Departamento: "
                    + ejecutivo.getDepartamento()
                );

            } else {

                System.out.println(
                    "Login correcto: ERROR"
                );
            }

            // PRUEBA DE CREDENCIALES INCORRECTAS

            Ejecutivo accesoIncorrecto =
                usuarioDAO.autenticar(
                    "ejecutivo", "PasswordIncorrecto"
                );

            if (accesoIncorrecto == null) {

                System.out.println(
                    "Login incorrecto: RECHAZADO"
                );

            } else {

                System.out.println(
                    "Login incorrecto: ERROR"
                );
            }

            // CONSULTAR CLIENTES

            System.out.println(
                "Clientes registrados: "
                + personaDAO.contar()
            );

            // CONSULTAR CUENTAS

            System.out.println(
                "Cuentas registradas: "
                + cuentaDAO.contar()
            );

            System.out.println(
                "Saldo total: "
                + cuentaDAO.obtenerSaldoTotal()
            );

            // CONSULTAR TRANSFERENCIAS

            System.out.println(
                "Transferencias registradas: "
                + transaccionDAO.contar()
            );

            System.out.println(
                "Total transferido: "
                + transaccionDAO.obtenerTotalTransferido()
            );

            System.out.println(
                "===================================="
            );

            System.out.println(
                "Verificacion DAO finalizada."
            );

            System.out.println(
                "===================================="
            );

        } catch (SQLException e) {

            System.out.println(
                "Error: " + e.getMessage()
            );

            e.printStackTrace();
        }
    }
}