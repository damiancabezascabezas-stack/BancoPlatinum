package com.platinum.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.platinum.config.ConexionBD;
import com.platinum.modelo.Persona;

public class PersonaDAO {

    // REGISTRAR CLIENTE

    public boolean registrar(Persona persona)
            throws SQLException {

        String sql =
            "INSERT INTO Persona "
            + "(Rut, nombre, apellido, direccion, correo, telefono) "
            + "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps =
                 con.prepareStatement(sql)) {

            ps.setString(1, persona.getRut());
            ps.setString(2, persona.getNombre());
            ps.setString(3, persona.getApellido());
            ps.setString(4, persona.getDireccion());
            ps.setString(5, persona.getCorreo());
            ps.setString(6, persona.getTelefono());

            return ps.executeUpdate() > 0;
        }
    }

    // LISTAR CLIENTES

    public List<Persona> listar()
            throws SQLException {

        List<Persona> personas = new ArrayList<>();

        String sql =
            "SELECT * FROM Persona "
            + "ORDER BY apellido, nombre";

        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps =
                 con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                personas.add(mapearPersona(rs));
            }
        }

        return personas;
    }

    // BUSCAR CLIENTE POR RUT

    public Persona buscarPorRut(String rut)
            throws SQLException {

        String sql =
            "SELECT * FROM Persona WHERE Rut = ?";

        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps =
                 con.prepareStatement(sql)) {

            ps.setString(1, rut);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    return mapearPersona(rs);
                }
            }
        }

        return null;
    }

    // BUSCAR CLIENTES POR RUT O NOMBRE

    public List<Persona> buscar(String texto)
            throws SQLException {

        List<Persona> personas = new ArrayList<>();

        String sql =
            "SELECT * FROM Persona "
            + "WHERE Rut LIKE ? "
            + "OR nombre LIKE ? "
            + "OR apellido LIKE ? "
            + "OR CONCAT(nombre, ' ', apellido) LIKE ? "
            + "ORDER BY apellido, nombre";

        String filtro = "%" + texto.trim() + "%";

        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps =
                 con.prepareStatement(sql)) {

            ps.setString(1, filtro);
            ps.setString(2, filtro);
            ps.setString(3, filtro);
            ps.setString(4, filtro);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    personas.add(mapearPersona(rs));
                }
            }
        }

        return personas;
    }

    // MODIFICAR CLIENTE

    public boolean actualizar(Persona persona)
            throws SQLException {

        String sql =
            "UPDATE Persona SET "
            + "nombre = ?, "
            + "apellido = ?, "
            + "direccion = ?, "
            + "correo = ?, "
            + "telefono = ? "
            + "WHERE Rut = ?";

        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps =
                 con.prepareStatement(sql)) {

            ps.setString(1, persona.getNombre());
            ps.setString(2, persona.getApellido());
            ps.setString(3, persona.getDireccion());
            ps.setString(4, persona.getCorreo());
            ps.setString(5, persona.getTelefono());
            ps.setString(6, persona.getRut());

            return ps.executeUpdate() > 0;
        }
    }

    // CONTAR CLIENTES

    public int contar() throws SQLException {

        String sql =
            "SELECT COUNT(*) FROM Persona";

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

    // CONVERTIR RESULTADO SQL EN OBJETO PERSONA

    private Persona mapearPersona(ResultSet rs)
            throws SQLException {

        Persona persona = new Persona();

        persona.setRut(rs.getString("Rut"));
        persona.setNombre(rs.getString("nombre"));
        persona.setApellido(rs.getString("apellido"));
        persona.setDireccion(rs.getString("direccion"));
        persona.setCorreo(rs.getString("correo"));
        persona.setTelefono(rs.getString("telefono"));

        return persona;
    }
}