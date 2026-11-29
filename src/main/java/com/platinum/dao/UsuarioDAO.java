package com.platinum.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import org.mindrot.jbcrypt.BCrypt;

import com.platinum.config.ConexionBD;
import com.platinum.modelo.Ejecutivo;

public class UsuarioDAO {

    public Ejecutivo autenticar(String usuario,
                               String password)
            throws SQLException {

        if (usuario == null || password == null
                || usuario.isBlank()
                || password.isBlank()) {

            return null;
        }

        String sql =
            "SELECT u.id, u.password, "
            + "e.rutEjecutivo, e.nombre, e.departamento "
            + "FROM usuario u "
            + "INNER JOIN ejecutivo e "
            + "ON u.id = e.idUsuario "
            + "WHERE u.nombreUsuario = ?";

        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps =
                 con.prepareStatement(sql)) {

            ps.setString(1, usuario.trim());

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    String hash = rs.getString("password");

                    if (BCrypt.checkpw(password, hash)) {

                        Ejecutivo ejecutivo = new Ejecutivo();

                        ejecutivo.setRutEjecutivo(
                            rs.getString("rutEjecutivo")
                        );

                        ejecutivo.setNombre(
                            rs.getString("nombre")
                        );

                        ejecutivo.setDepartamento(
                            rs.getString("departamento")
                        );

                        ejecutivo.setIdUsuario(
                            rs.getInt("id")
                        );

                        return ejecutivo;
                    }
                }
            }
        }

        return null;
    }
}