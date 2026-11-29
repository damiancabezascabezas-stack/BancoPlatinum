package com.platinum.config;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import org.mindrot.jbcrypt.BCrypt;

public class InicializarDatos {

    public static void main(String[] args) {

        String usuario = "ejecutivo";

        String password = System.getenv().getOrDefault(
            "PLATINUM_TEST_PASSWORD", "Platinum123*"
        );

        String rut = "11111111-1";
        String nombre = "Ejecutivo Platinum";
        String departamento = "Atención de clientes";

        String sqlBuscar =
            "SELECT id FROM usuario WHERE nombreUsuario = ?";

        String sqlUsuario =
            "INSERT INTO usuario "
            + "(nombreUsuario, password) VALUES (?, ?)";

        String sqlEjecutivo =
            "INSERT INTO ejecutivo "
            + "(rutEjecutivo, nombre, departamento, idUsuario) "
            + "VALUES (?, ?, ?, ?)";

        try (Connection con = ConexionBD.conectar()) {

            con.setAutoCommit(false);

            try {

                int idUsuario;

                try (PreparedStatement psBuscar =
                        con.prepareStatement(sqlBuscar)) {

                    psBuscar.setString(1, usuario);

                    try (ResultSet rs = psBuscar.executeQuery()) {

                        if (rs.next()) {

                            con.rollback();

                            System.out.println(
                                "El usuario ya existe."
                            );

                            return;
                        }
                    }
                }

                String hash = BCrypt.hashpw(
                    password, BCrypt.gensalt(12)
                );

                try (PreparedStatement psUsuario =
                        con.prepareStatement(
                            sqlUsuario,
                            Statement.RETURN_GENERATED_KEYS
                        )) {

                    psUsuario.setString(1, usuario);
                    psUsuario.setString(2, hash);

                    psUsuario.executeUpdate();

                    try (ResultSet rs =
                            psUsuario.getGeneratedKeys()) {

                        if (!rs.next()) {
                            throw new SQLException(
                                "No se obtuvo el ID del usuario."
                            );
                        }

                        idUsuario = rs.getInt(1);
                    }
                }

                try (PreparedStatement psEjecutivo =
                        con.prepareStatement(sqlEjecutivo)) {

                    psEjecutivo.setString(1, rut);
                    psEjecutivo.setString(2, nombre);
                    psEjecutivo.setString(3, departamento);
                    psEjecutivo.setInt(4, idUsuario);

                    psEjecutivo.executeUpdate();
                }

                con.commit();

                System.out.println(
                    "===================================="
                );

                System.out.println(
                    "Usuario creado correctamente."
                );

                System.out.println(
                    "Ejecutivo registrado correctamente."
                );

                System.out.println(
                    "Usuario de acceso: " + usuario
                );

                System.out.println(
                    "===================================="
                );

            } catch (SQLException | RuntimeException e) {

                con.rollback();

                throw e;
            }

        } catch (SQLException e) {

            System.out.println(
                "Error al inicializar los datos: "
                + e.getMessage()
            );

            e.printStackTrace();
        }
    }
}