package com.platinum.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionBD {

    private static final String URL =
        "jdbc:mysql://localhost:3306/Cuentas_clientes"
        + "?useSSL=false"
        + "&allowPublicKeyRetrieval=true"
        + "&serverTimezone=America/Santiago"
        + "&characterEncoding=UTF-8";

    private static final String USUARIO =
        System.getenv().getOrDefault("PLATINUM_DB_USER", "root");

    private static final String PASSWORD =
        System.getenv().getOrDefault("PLATINUM_DB_PASSWORD", "");

    public static Connection conectar() throws SQLException {

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");

            return DriverManager.getConnection(
                URL, USUARIO, PASSWORD
            );

        } catch (ClassNotFoundException e) {
            throw new SQLException(
                "No se encontró el controlador MySQL.", e
            );
        }
    }
}