package com.platinum.config;

import java.sql.Connection;
import java.sql.SQLException;

public class PruebaConexion {

    public static void main(String[] args) {

        try (Connection conexion = ConexionBD.conectar()) {

            if (conexion.isValid(5)) {

                System.out.println(
                    "===================================="
                );

                System.out.println(
                    "BANCO PLATINUM"
                );

                System.out.println(
                    "Conexión a MySQL exitosa."
                );

                System.out.println(
                    "Base de datos: Cuentas_clientes"
                );

                System.out.println(
                    "===================================="
                );
            }

        } catch (SQLException e) {

            System.out.println(
                "Error de conexión: " + e.getMessage()
            );

            e.printStackTrace();
        }
    }
}