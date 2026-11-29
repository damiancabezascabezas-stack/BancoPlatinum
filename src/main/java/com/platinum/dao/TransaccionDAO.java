package com.platinum.dao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.platinum.config.ConexionBD;
import com.platinum.modelo.Transaccion;

public class TransaccionDAO {

    // REALIZAR TRANSFERENCIA BANCARIA

    public boolean transferir(Transaccion transaccion)
            throws SQLException {

        BigDecimal monto =
            transaccion.getMontoTransferencia();

        if (monto == null
                || monto.signum() <= 0
                || monto.stripTrailingZeros().scale() > 2
                || monto.compareTo(
                    new BigDecimal("9999999999999.99")) > 0) {

            throw new IllegalArgumentException(
                "El monto de transferencia no es válido."
            );
        }

        if (transaccion.getRutDueno() == null
                || transaccion.getRutDueno().isBlank()
                || transaccion.getCuentaTransferencia() == null
                || transaccion.getCuentaTransferencia().isBlank()
                || transaccion.getBancoDestino() == null
                || transaccion.getBancoDestino().isBlank()
                || transaccion.getTipoCuenta() == null
                || transaccion.getTipoCuenta().isBlank()) {

            throw new IllegalArgumentException(
                "Debe completar los datos del destinatario."
            );
        }

        String sqlCuenta =
            "SELECT RutCliente, monto "
            + "FROM CtaCorrient "
            + "WHERE idCuenta = ? FOR UPDATE";

        String sqlDestinatario =
            "SELECT Rut FROM Persona WHERE Rut = ?";

        String sqlActualizar =
            "UPDATE CtaCorrient "
            + "SET monto = monto - ? "
            + "WHERE idCuenta = ? AND monto >= ?";

        String sqlTransferencia =
            "INSERT INTO Transaccion "
            + "(rutCliente, `rutDueño`, idCuenta, "
            + "montoTranferecia, cuentaTranferecia, "
            + "TipoCuenta, bancoDestino) "
            + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = ConexionBD.conectar()) {

            con.setAutoCommit(false);

            try {

                String rutCliente;
                BigDecimal saldoActual;

                // 1. CONSULTAR Y BLOQUEAR CUENTA DE ORIGEN

                try (PreparedStatement ps =
                        con.prepareStatement(sqlCuenta)) {

                    ps.setInt(
                        1, transaccion.getIdCuenta()
                    );

                    try (ResultSet rs = ps.executeQuery()) {

                        if (!rs.next()) {

                            throw new IllegalArgumentException(
                                "La cuenta de origen no existe."
                            );
                        }

                        rutCliente =
                            rs.getString("RutCliente");

                        saldoActual =
                            rs.getBigDecimal("monto");
                    }
                }

                // 2. VALIDAR SALDO DISPONIBLE

                if (saldoActual.compareTo(monto) < 0) {

                    throw new IllegalArgumentException(
                        "Saldo insuficiente para transferir."
                    );
                }

                // 3. VALIDAR DESTINATARIO

                try (PreparedStatement ps =
                        con.prepareStatement(
                            sqlDestinatario)) {

                    ps.setString(
                        1, transaccion.getRutDueno()
                    );

                    try (ResultSet rs = ps.executeQuery()) {

                        if (!rs.next()) {

                            throw new IllegalArgumentException(
                                "El destinatario no está registrado."
                            );
                        }
                    }
                }

                // 4. DESCONTAR MONTO DE LA CUENTA

                try (PreparedStatement ps =
                        con.prepareStatement(
                            sqlActualizar)) {

                    ps.setBigDecimal(1, monto);

                    ps.setInt(
                        2, transaccion.getIdCuenta()
                    );

                    ps.setBigDecimal(3, monto);

                    if (ps.executeUpdate() != 1) {

                        throw new SQLException(
                            "No se pudo actualizar el saldo."
                        );
                    }
                }

                // 5. REGISTRAR TRANSFERENCIA

                try (PreparedStatement ps =
                        con.prepareStatement(
                            sqlTransferencia)) {

                    ps.setString(1, rutCliente);

                    ps.setString(
                        2, transaccion.getRutDueno()
                    );

                    ps.setInt(
                        3, transaccion.getIdCuenta()
                    );

                    ps.setBigDecimal(4, monto);

                    ps.setString(
                        5,
                        transaccion.getCuentaTransferencia()
                    );

                    ps.setString(
                        6, transaccion.getTipoCuenta()
                    );

                    ps.setString(
                        7, transaccion.getBancoDestino()
                    );

                    if (ps.executeUpdate() != 1) {

                        throw new SQLException(
                            "No se pudo registrar la transferencia."
                        );
                    }
                }

                // 6. CONFIRMAR OPERACION

                con.commit();

                return true;

            } catch (SQLException | RuntimeException e) {

                // REVERTIR OPERACIONES ANTE UN ERROR

                con.rollback();

                throw e;
            }
        }
    }

    // LISTAR TRANSFERENCIAS

    public List<Transaccion> listar()
            throws SQLException {

        List<Transaccion> transacciones =
            new ArrayList<>();

        String sql =
            "SELECT * FROM Transaccion "
            + "ORDER BY fecha DESC, id DESC";

        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps =
                 con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                transacciones.add(mapearTransaccion(rs));
            }
        }

        return transacciones;
    }

    // BUSCAR TRANSFERENCIAS POR CUENTA

    public List<Transaccion> buscarPorCuenta(int idCuenta)
            throws SQLException {

        List<Transaccion> transacciones =
            new ArrayList<>();

        String sql =
            "SELECT * FROM Transaccion "
            + "WHERE idCuenta = ? "
            + "ORDER BY fecha DESC, id DESC";

        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps =
                 con.prepareStatement(sql)) {

            ps.setInt(1, idCuenta);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    transacciones.add(
                        mapearTransaccion(rs)
                    );
                }
            }
        }

        return transacciones;
    }

    // CONTAR TRANSFERENCIAS

    public int contar() throws SQLException {

        String sql =
            "SELECT COUNT(*) FROM Transaccion";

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

    // OBTENER MONTO TOTAL TRANSFERIDO

    public BigDecimal obtenerTotalTransferido()
            throws SQLException {

        String sql =
            "SELECT COALESCE(SUM(montoTranferecia), 0) "
            + "FROM Transaccion";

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

    // CONVERTIR RESULTADO SQL EN OBJETO TRANSACCION

    private Transaccion mapearTransaccion(ResultSet rs)
            throws SQLException {

        Transaccion transaccion =
            new Transaccion();

        transaccion.setId(
            rs.getInt("id")
        );

        transaccion.setRutCliente(
            rs.getString("rutCliente")
        );

        transaccion.setRutDueno(
            rs.getString("rutDueño")
        );

        transaccion.setIdCuenta(
            rs.getInt("idCuenta")
        );

        transaccion.setMontoTransferencia(
            rs.getBigDecimal("montoTranferecia")
        );

        transaccion.setCuentaTransferencia(
            rs.getString("cuentaTranferecia")
        );

        transaccion.setTipoCuenta(
            rs.getString("TipoCuenta")
        );

        transaccion.setBancoDestino(
            rs.getString("bancoDestino")
        );

        transaccion.setFecha(
            rs.getTimestamp("fecha").toLocalDateTime()
        );

        return transaccion;
    }
}