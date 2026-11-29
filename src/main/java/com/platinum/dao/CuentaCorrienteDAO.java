package com.platinum.dao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.platinum.config.ConexionBD;
import com.platinum.modelo.CuentaCorriente;

public class CuentaCorrienteDAO {

    private static final String CONSULTA_BASE =
        "SELECT c.idCuenta, c.RutCliente, "
        + "c.monto, c.ejecutivo, "
        + "CONCAT(p.nombre, ' ', p.apellido) "
        + "AS nombreCliente, "
        + "e.nombre AS nombreEjecutivo "
        + "FROM CtaCorrient c "
        + "INNER JOIN Persona p "
        + "ON c.RutCliente = p.Rut "
        + "INNER JOIN ejecutivo e "
        + "ON c.ejecutivo = e.rutEjecutivo ";

    // CREAR CUENTA CORRIENTE

    public boolean registrar(CuentaCorriente cuenta)
            throws SQLException {

        if (cuenta.getMonto() == null
                || cuenta.getMonto().signum() < 0
                || cuenta.getMonto().stripTrailingZeros().scale() > 2
                || cuenta.getMonto().compareTo(
                    new BigDecimal("9999999999999.99")) > 0) {

            throw new IllegalArgumentException(
                "El monto inicial no es válido."
            );
        }

        String sql =
            "INSERT INTO CtaCorrient "
            + "(RutCliente, monto, ejecutivo) "
            + "VALUES (?, ?, ?)";

        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps =
                 con.prepareStatement(sql)) {

            ps.setString(1, cuenta.getRutCliente());
            ps.setBigDecimal(2, cuenta.getMonto());
            ps.setString(3, cuenta.getEjecutivo());

            return ps.executeUpdate() > 0;
        }
    }

    // LISTAR CUENTAS CORRIENTES

    public List<CuentaCorriente> listar()
            throws SQLException {

        List<CuentaCorriente> cuentas =
            new ArrayList<>();

        String sql =
            CONSULTA_BASE + "ORDER BY c.idCuenta DESC";

        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps =
                 con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                cuentas.add(mapearCuenta(rs));
            }
        }

        return cuentas;
    }

    // BUSCAR CUENTA POR IDENTIFICADOR

    public CuentaCorriente buscarPorId(int idCuenta)
            throws SQLException {

        String sql =
            CONSULTA_BASE + "WHERE c.idCuenta = ?";

        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps =
                 con.prepareStatement(sql)) {

            ps.setInt(1, idCuenta);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    return mapearCuenta(rs);
                }
            }
        }

        return null;
    }

    // BUSCAR CUENTAS POR RUT DEL CLIENTE

    public List<CuentaCorriente> buscarPorRut(String rut)
            throws SQLException {

        List<CuentaCorriente> cuentas =
            new ArrayList<>();

        String sql =
            CONSULTA_BASE
            + "WHERE c.RutCliente = ? "
            + "ORDER BY c.idCuenta";

        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps =
                 con.prepareStatement(sql)) {

            ps.setString(1, rut);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    cuentas.add(mapearCuenta(rs));
                }
            }
        }

        return cuentas;
    }

    // CONTAR CUENTAS CORRIENTES

    public int contar() throws SQLException {

        String sql =
            "SELECT COUNT(*) FROM CtaCorrient";

        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps =
                 con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {

                return rs.getInt(1);
            }
        }

        return 0;
    }

    // OBTENER SALDO TOTAL DE LAS CUENTAS

    public BigDecimal obtenerSaldoTotal()
            throws SQLException {

        String sql =
            "SELECT COALESCE(SUM(monto), 0) "
            + "FROM CtaCorrient";

        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps =
                 con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {

                return rs.getBigDecimal(1);
            }
        }

        return BigDecimal.ZERO;
    }

    // CONVERTIR RESULTADO SQL EN OBJETO CUENTA

    private CuentaCorriente mapearCuenta(ResultSet rs)
            throws SQLException {

        CuentaCorriente cuenta =
            new CuentaCorriente();

        cuenta.setIdCuenta(
            rs.getInt("idCuenta")
        );

        cuenta.setRutCliente(
            rs.getString("RutCliente")
        );

        cuenta.setMonto(
            rs.getBigDecimal("monto")
        );

        cuenta.setEjecutivo(
            rs.getString("ejecutivo")
        );

        cuenta.setNombreCliente(
            rs.getString("nombreCliente")
        );

        cuenta.setNombreEjecutivo(
            rs.getString("nombreEjecutivo")
        );

        return cuenta;
    }
}
