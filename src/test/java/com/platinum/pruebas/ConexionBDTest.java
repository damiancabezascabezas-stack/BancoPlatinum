package com.platinum.pruebas;

import com.platinum.config.ConexionBD;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class ConexionBDTest {

    @Test
    @DisplayName("Verificar conexion con MySQL")
    public void testConexionBaseDatos() throws SQLException {

        try (Connection conexion = ConexionBD.conectar()) {

            assertNotNull(
                conexion,
                "La conexion no debe ser nula"
            );

            assertFalse(
                conexion.isClosed(),
                "La conexion debe estar abierta"
            );

            assertTrue(
                conexion.isValid(5),
                "La conexion con MySQL debe ser valida"
            );

            System.out.println(
                "PRUEBA 1: Conexion con MySQL exitosa."
            );
        }
    }

    @Test
    @DisplayName("Verificar base de datos Cuentas_clientes")
    public void testNombreBaseDatos() throws SQLException {

        try (Connection conexion = ConexionBD.conectar()) {

            assertEquals(
                "Cuentas_clientes",
                conexion.getCatalog(),
                "La base de datos seleccionada no es correcta"
            );

            System.out.println(
                "PRUEBA 2: Base de datos Cuentas_clientes verificada."
            );
        }
    }

    @Test
    @DisplayName("Verificar ejecucion de consultas SQL")
    public void testConsultaSQL() throws SQLException {

        String sql = "SELECT 1 AS resultado";

        try (
            Connection conexion = ConexionBD.conectar();
            PreparedStatement sentencia =
                conexion.prepareStatement(sql);
            ResultSet resultado = sentencia.executeQuery()
        ) {

            assertTrue(
                resultado.next(),
                "La consulta debe devolver un resultado"
            );

            assertEquals(
                1,
                resultado.getInt("resultado"),
                "El resultado de la consulta debe ser 1"
            );

            System.out.println(
                "PRUEBA 3: Consulta SQL ejecutada correctamente."
            );
        }
    }

    @Test
    @DisplayName("Verificar acceso a la tabla usuario")
    public void testTablaUsuario() throws SQLException {

        String sql = "SELECT COUNT(*) AS total FROM usuario";

        try (
            Connection conexion = ConexionBD.conectar();
            PreparedStatement sentencia =
                conexion.prepareStatement(sql);
            ResultSet resultado = sentencia.executeQuery()
        ) {

            assertTrue(
                resultado.next(),
                "La consulta debe devolver un resultado"
            );

            assertTrue(
                resultado.getInt("total") > 0,
                "Debe existir al menos un usuario registrado"
            );

            System.out.println(
                "PRUEBA 4: Tabla usuario verificada correctamente."
            );
        }
    }
}