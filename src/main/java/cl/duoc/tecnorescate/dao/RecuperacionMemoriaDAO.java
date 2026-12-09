package cl.duoc.tecnorescate.dao;

import cl.duoc.tecnorescate.connection.ConexionBD;
import cl.duoc.tecnorescate.model.RecuperacionMemoria;

import java.sql.*;
import java.util.List;
import java.util.ArrayList;

public class RecuperacionMemoriaDAO implements OrdenDAO<RecuperacionMemoria>{
    @Override
    public List<RecuperacionMemoria> listar() {
        List<RecuperacionMemoria> lista = new ArrayList<>();
        String sql = """
                SELECT 
                    o.codigo AS codigo,
                    o.descripcion AS descripcion,
                    o.cantidad_de_equipos AS cantidad_equipos,
                    o.estado AS estado,
                    o.Solicitante_codigo AS solicitante,
                    rm.medio AS medio,
                    rm.entrega AS entrega,
                    s.nombre AS nombre_solicitante
                FROM OrdenRecuperacion o
                INNER JOIN RecuperacionMemoria rm 
                    ON o.codigo = rm.OrdenRecuperacion_codigo
                INNER JOIN Solicitante s 
                    ON o.Solicitante_codigo = s.codigo
                ORDER BY o.codigo
                """;

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                String codigo = rs.getString("codigo");
                String descripcion = rs.getString("descripcion");
                int cantidadEquipos = rs.getInt("cantidad_equipos");
                String estado = rs.getString("estado");
                String solicitante = rs.getString("solicitante");
                String medio = rs.getString("medio");

                // En la BD los valores de entrega son 'digital' o 'copia física'
                boolean entrega = "copia física".equalsIgnoreCase(rs.getString("entrega"));

                String nombreSolicitante = rs.getString("nombre_solicitante");

                RecuperacionMemoria orden = new RecuperacionMemoria(
                        codigo,
                        descripcion,
                        cantidadEquipos,
                        estado,
                        solicitante,
                        medio,
                        entrega
                );


                lista.add(orden);
            }

        } catch (SQLException e) {
            throw new AccesoDatosException("Error al listar recuperacion memoria: " + e.getMessage());
        }

        return lista;
    }

    @Override
    public void guardar(RecuperacionMemoria orden) {
        String sqlOrden = """
            INSERT INTO OrdenRecuperacion (
                codigo,
                descripcion,
                cantidad_de_equipos,
                estado,
                Solicitante_codigo
            ) VALUES (?, ?, ?, ?, ?)
            """;

        String sqlMemoria = """
            INSERT INTO RecuperacionMemoria (
                OrdenRecuperacion_codigo,
                medio,
                entrega
            ) VALUES (?, ?, ?)
            """;

        String entregaTexto = orden.isEntrega() ? "copia física" : "digital";

        try (Connection conn = ConexionBD.getConnection()) {
            conn.setAutoCommit(false);

            try (PreparedStatement psOrden = conn.prepareStatement(sqlOrden);
                 PreparedStatement psMemoria = conn.prepareStatement(sqlMemoria)) {

                String codigoOrden = orden.getCodigo();
                if (codigoOrden == null || codigoOrden.isBlank()) {
                    codigoOrden = generarSiguienteCodigoOrden(conn);
                    orden.setCodigo(codigoOrden);
                }
                psOrden.setString(1, orden.getCodigo());
                psOrden.setString(2, orden.getDescripcion());
                psOrden.setInt(3, orden.getCantidadEquipos());
                psOrden.setString(4, orden.getEstado());
                psOrden.setString(5, orden.getSolicitante());
                psOrden.executeUpdate();

                psMemoria.setString(1, orden.getCodigo());
                psMemoria.setString(2, orden.getMedio());
                psMemoria.setString(3, entregaTexto);
                psMemoria.executeUpdate();

                conn.commit();

            } catch (SQLException e) {
                try {
                    conn.rollback();
                } catch (SQLException rollbackEx) {
                    System.err.println("Error al hacer rollback: " + rollbackEx.getMessage());
                }
                System.err.println("Error al guardar recuperación de memoria: " + e.getMessage());
            } finally {
                try {
                    conn.setAutoCommit(true);
                } catch (SQLException autoCommitEx) {
                    System.err.println("Error al restaurar autoCommit: " + autoCommitEx.getMessage());
                }
            }

        } catch (SQLException e) {
            throw new AccesoDatosException("Error al guardar orden de recuperacion memoria: " + e.getMessage());
        }
    }

    @Override
    public void actualizar(RecuperacionMemoria orden) {
        String sqlOrden = """
            UPDATE OrdenRecuperacion
            SET descripcion = ?,
                cantidad_de_equipos = ?,
                estado = ?,
                Solicitante_codigo = ?
            WHERE codigo = ?
            """;

        String sqlMemoria = """
            UPDATE RecuperacionMemoria
            SET medio = ?,
                entrega = ?
            WHERE OrdenRecuperacion_codigo = ?
            """;

        String entregaTexto = orden.isEntrega() ? "copia física" : "digital";

        try (Connection conn = ConexionBD.getConnection()) {
            conn.setAutoCommit(false);

            try (PreparedStatement psOrden = conn.prepareStatement(sqlOrden);
                 PreparedStatement psMemoria = conn.prepareStatement(sqlMemoria)) {

                psOrden.setString(1, orden.getDescripcion());
                psOrden.setInt(2, orden.getCantidadEquipos());
                psOrden.setString(3, orden.getEstado());
                psOrden.setString(4, orden.getSolicitante());
                psOrden.setString(5, orden.getCodigo());
                psOrden.executeUpdate();

                psMemoria.setString(1, orden.getMedio());
                psMemoria.setString(2, entregaTexto);
                psMemoria.setString(3, orden.getCodigo());
                psMemoria.executeUpdate();

                conn.commit();

            } catch (SQLException e) {
                try {
                    conn.rollback();
                } catch (SQLException rollbackEx) {
                    System.err.println("Error al hacer rollback: " + rollbackEx.getMessage());
                }
                System.err.println("Error al actualizar recuperación de memoria: " + e.getMessage());
            } finally {
                try {
                    conn.setAutoCommit(true);
                } catch (SQLException autoCommitEx) {
                    System.err.println("Error al restaurar autoCommit: " + autoCommitEx.getMessage());
                }
            }

        } catch (SQLException e) {
            throw new AccesoDatosException("Error al actualizar orden de recuperacion memoria: " + e.getMessage());
        }
    }

    @Override
    public void eliminar(RecuperacionMemoria orden) {
        String sqlMemoria = """
            DELETE FROM RecuperacionMemoria
            WHERE OrdenRecuperacion_codigo = ?
            """;

        String sqlOrden = """
            DELETE FROM OrdenRecuperacion
            WHERE codigo = ?
            """;

        try (Connection conn = ConexionBD.getConnection()) {
            conn.setAutoCommit(false);

            try (PreparedStatement psMemoria = conn.prepareStatement(sqlMemoria);
                 PreparedStatement psOrden = conn.prepareStatement(sqlOrden)) {

                // 1. Eliminar primero de la tabla hija (RecuperacionMemoria)
                psMemoria.setString(1, orden.getCodigo());
                psMemoria.executeUpdate();

                // 2. Eliminar luego de la tabla padre (OrdenRecuperacion)
                psOrden.setString(1, orden.getCodigo());
                psOrden.executeUpdate();

                conn.commit();

            } catch (SQLException e) {
                try {
                    conn.rollback();
                } catch (SQLException rollbackEx) {
                    System.err.println("Error al hacer rollback: " + rollbackEx.getMessage());
                }
                System.err.println("Error al eliminar recuperación de memoria: " + e.getMessage());
            } finally {
                try {
                    conn.setAutoCommit(true);
                } catch (SQLException autoCommitEx) {
                    System.err.println("Error al restaurar autoCommit: " + autoCommitEx.getMessage());
                }
            }

        } catch (SQLException e) {
            throw new AccesoDatosException("Error al eliminar orden de recuperacion memoria: " + e.getMessage());
        }
    }

    @Override
    public List<RecuperacionMemoria> buscar(String criterio) {
        List<RecuperacionMemoria> resultados = new ArrayList<>();

        if (criterio == null || criterio.isBlank()) {
            return resultados;
        }

        String sql = """
            SELECT 
                o.codigo AS codigo,
                o.descripcion AS descripcion,
                o.cantidad_de_equipos AS cantidad_equipos,
                o.estado AS estado,
                o.Solicitante_codigo AS solicitante,
                rm.medio AS medio,
                rm.entrega AS entrega,
                s.nombre AS nombre_solicitante
            FROM OrdenRecuperacion o
            INNER JOIN RecuperacionMemoria rm 
                ON o.codigo = rm.OrdenRecuperacion_codigo
            INNER JOIN Solicitante s 
                ON o.Solicitante_codigo = s.codigo
            WHERE o.codigo LIKE ?
               OR s.nombre LIKE ?
            ORDER BY o.codigo
            """;

        String patron = "%" + criterio.trim() + "%";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, patron);
            ps.setString(2, patron);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String codigo = rs.getString("codigo");
                    String descripcion = rs.getString("descripcion");
                    int cantidadEquipos = rs.getInt("cantidad_equipos");
                    String estado = rs.getString("estado");
                    String solicitante = rs.getString("solicitante");
                    String medio = rs.getString("medio");
                    boolean entrega = "copia física".equalsIgnoreCase(rs.getString("entrega"));
                    String nombreSolicitante = rs.getString("nombre_solicitante");

                    RecuperacionMemoria orden = new RecuperacionMemoria(
                            codigo,
                            descripcion,
                            cantidadEquipos,
                            estado,
                            solicitante,
                            medio,
                            entrega
                    );

                    resultados.add(orden);
                }
            }

        } catch (SQLException e) {
            throw new AccesoDatosException("Error al buscar orden de recuperacion memoria: " + e.getMessage());
        }

        return resultados;
    }

    private String generarSiguienteCodigoOrden(Connection conn) throws SQLException {
        String sqlMax = """
            SELECT COALESCE(MAX(CAST(SUBSTRING(codigo, 5) AS UNSIGNED)), 0) AS max_num
            FROM OrdenRecuperacion
            WHERE codigo REGEXP '^REC-[0-9]{4}$'
            """;

        try (PreparedStatement psMax = conn.prepareStatement(sqlMax);
             ResultSet rs = psMax.executeQuery()) {

            int siguienteNumero = 1;
            if (rs.next()) {
                siguienteNumero = rs.getInt("max_num") + 1;
            }

            if (siguienteNumero > 9999) {
                throw new IllegalStateException("Se alcanzó el límite máximo de códigos REC-9999.");
            }

            return String.format("REC-%04d", siguienteNumero);
        }
    }
}
