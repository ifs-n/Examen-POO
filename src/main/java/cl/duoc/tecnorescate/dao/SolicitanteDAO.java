package cl.duoc.tecnorescate.dao;

import cl.duoc.tecnorescate.connection.ConexionBD;
import cl.duoc.tecnorescate.model.Solicitante;

import java.util.ArrayList;
import java.util.List;
import java.sql.*;

public class SolicitanteDAO {
    public List<Solicitante> listarTodos() {
        List<Solicitante> lista = new ArrayList<>();
        String sql = """
                SELECT codigo, nombre, correo
                FROM Solicitante
                ORDER BY codigo
                """;

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Solicitante solicitante = new Solicitante(
                        rs.getString("codigo"),
                        rs.getString("nombre"),
                        rs.getString("correo")
                );
                lista.add(solicitante);
            }

        } catch (SQLException e) {
            System.err.println("Error al listar solicitantes: " + e.getMessage());
        }

        return lista;
    }


    public void guardar(Solicitante solicitante) {
        String sql = """
                INSERT INTO Solicitante (codigo, nombre, correo)
                VALUES (?, ?, ?)
                """;

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, solicitante.getCodigo());
            ps.setString(2, solicitante.getNombre());
            ps.setString(3, solicitante.getCorreo());
            ps.executeUpdate();

        } catch (SQLException e) {
            System.err.println("Error al guardar solicitante: " + e.getMessage());
        }
    }

    public List<Solicitante> buscarPorNombre(String nombre) {
        List<Solicitante> resultados = new ArrayList<>();

        if (nombre == null || nombre.isBlank()) {
            return resultados;
        }

        String sql = """
                SELECT codigo, nombre, correo
                FROM Solicitante
                WHERE nombre LIKE ?
                ORDER BY nombre
                """;

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, "%" + nombre.trim() + "%");

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Solicitante solicitante = new Solicitante(
                            rs.getString("codigo"),
                            rs.getString("nombre"),
                            rs.getString("correo")
                    );
                    resultados.add(solicitante);
                }
            }

        } catch (SQLException e) {
            System.err.println("Error al buscar solicitante por nombre: " + e.getMessage());
        }

        return resultados;
    }
}
