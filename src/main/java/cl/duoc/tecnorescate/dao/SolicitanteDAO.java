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
            throw new AccesoDatosException("Error al listar solicitantes: " + e.getMessage());
        }

        return lista;
    }


    public void guardar(Solicitante solicitante) {
        if (solicitante == null) {
            throw new IllegalArgumentException("El solicitante no puede ser nulo.");
        }

        String sqlInsert = """
                INSERT INTO Solicitante (codigo, nombre, correo)
                VALUES (?, ?, ?)
                """;

        try (Connection conn = ConexionBD.getConnection()) {
            conn.setAutoCommit(false);

            try {
                String codigo = solicitante.getCodigo();
                if (codigo == null || codigo.isBlank()) {
                    codigo = generarSiguienteCodigo(conn);
                    solicitante.setCodigo(codigo);
                }

                try (PreparedStatement ps = conn.prepareStatement(sqlInsert)) {
                    ps.setString(1, codigo);
                    ps.setString(2, solicitante.getNombre());
                    ps.setString(3, solicitante.getCorreo());
                    ps.executeUpdate();
                }

                conn.commit();
            } catch (SQLException e) {
                try {
                    conn.rollback();
                } catch (SQLException rollbackEx) {
                    throw new AccesoDatosException("Error al guardar solicitante y falló el rollback: " + e.getMessage(), e);
                }
                throw new AccesoDatosException("Error al guardar solicitante: " + e.getMessage(), e);
            } finally {
                try {
                    conn.setAutoCommit(true);
                } catch (SQLException autoCommitEx) {
                    System.err.println("Error al restaurar autoCommit: " + autoCommitEx.getMessage());
                }
            }

        } catch (SQLException e) {
            throw new AccesoDatosException("Error de conexión al guardar solicitante: " + e.getMessage(), e);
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
            throw new AccesoDatosException("Error al buscar solicitante: " + e.getMessage());
        }

        return resultados;
    }

    private String generarSiguienteCodigo(Connection conn) throws SQLException {
        String sqlMax = """
                SELECT COALESCE(MAX(CAST(SUBSTRING(codigo, 5) AS UNSIGNED)), 0) AS max_num
                FROM Solicitante
                WHERE codigo REGEXP '^ENT-[0-9]{4}$'
                """;

        try (PreparedStatement psMax = conn.prepareStatement(sqlMax);
             ResultSet rs = psMax.executeQuery()) {

            int siguienteNumero = 1;
            if (rs.next()) {
                siguienteNumero = rs.getInt("max_num") + 1;
            }

            if (siguienteNumero > 9999) {
                throw new IllegalStateException("Se alcanzó el límite máximo de códigos ENT-9999.");
            }

            return String.format("ENT-%04d", siguienteNumero);
        }
    }
}
