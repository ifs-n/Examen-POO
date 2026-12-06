package cl.duoc.tecnorescate.dao;

import cl.duoc.tecnorescate.connection.ConexionBD;
import cl.duoc.tecnorescate.model.RecuperacionDisco;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class RecuperacionDiscoDAO implements OrdenDAO<RecuperacionDisco>{
    @Override
    public List<RecuperacionDisco> listar() {
        List<RecuperacionDisco> lista = new ArrayList<>();
        try {
            Connection conexion = ConexionBD.getConnection();
            String query = "SELECT \n" +
                    "    o.codigo AS codigo,\n" +
                    "    o.descripcion AS descripcion,\n" +
                    "    o.cantidad_de_equipos AS cantidad_equipos,\n" +
                    "    o.estado AS estado,\n" +
                    "    o.Solicitante_codigo AS solicitante,\n" +
                    "    rd.gigabytes AS gigabyte,\n" +
                    "    rd.prioridad AS prioridad,\n" +
                    "    s.nombre AS nombre_solicitante\n" +
                    "FROM OrdenRecuperacion o\n" +
                    "INNER JOIN RecuperacionDisco rd \n" +
                    "    ON o.codigo = rd.OrdenRecuperacion_codigo\n" +
                    "INNER JOIN Solicitante s \n" +
                    "    ON o.Solicitante_codigo = s.codigo\n" +
                    "ORDER BY o.codigo;";
            PreparedStatement ls = conexion.prepareStatement(query);
            ResultSet rs = ls.executeQuery();

            while (rs.next()) {
                String codigo = rs.getString("codigo");
                String descripcion = rs.getString("descripcion");
                int cantidadEquipos = rs.getInt("cantidad_equipos");
                String estado = rs.getString("estado");
                String solicitante = rs.getString("solicitante");
                int gigabyte = rs.getInt("gigabyte");
                // eso cambia retorna true o false dependiendo de la prioridad i guess
                boolean prioridad = "urgente".equalsIgnoreCase(rs.getString("prioridad"));

                String nombreSolicitante = rs.getString("nombre_solicitante");

                RecuperacionDisco orden = new RecuperacionDisco(
                        codigo,
                        descripcion,
                        cantidadEquipos,
                        estado,
                        solicitante,
                        gigabyte,
                        prioridad
                );

                // creo que esto no hará nada por ahora pero lo dejo por si acaso orden.setNombreSolicitante(nombreSolicitante);
                lista.add(orden);
            }
        }catch (SQLException e){
            System.out.println("Error de conexion al listar: " +e.getMessage());
        }
        return lista;
    }

    @Override
    public void guardar(RecuperacionDisco orden) {
        String sqlOrden = """
            INSERT INTO OrdenRecuperacion (
                codigo,
                descripcion,
                cantidad_de_equipos,
                estado,
                Solicitante_codigo
            ) VALUES (?, ?, ?, ?, ?)
            """;

        String sqlDisco = """
            INSERT INTO RecuperacionDisco (
                OrdenRecuperacion_codigo,
                gigabytes,
                prioridad
            ) VALUES (?, ?, ?)
            """;
        // vamos a tener que insertar los datos en solicitante tambien 😩😩😩😩😩😩
        String prioridadTexto = orden.isPrioridad() ? "urgente" : "normal";

        try (Connection conn = ConexionBD.getConnection()) {
            conn.setAutoCommit(false);

            try (PreparedStatement psOrden = conn.prepareStatement(sqlOrden);
                 PreparedStatement psDisco = conn.prepareStatement(sqlDisco)) {

                psOrden.setString(1, orden.getCodigo());
                psOrden.setString(2, orden.getDescripcion());
                psOrden.setInt(3, orden.getCantidadEquipos());
                psOrden.setString(4, orden.getEstado());
                psOrden.setString(5, orden.getSolicitante());
                psOrden.executeUpdate();

                psDisco.setString(1, orden.getCodigo());
                psDisco.setInt(2, orden.getGigabyte());
                psDisco.setString(3, prioridadTexto);
                psDisco.executeUpdate();
                // por aca igual, meter los datos a la tabla solicitante 😩😩😩😩😩
                conn.commit();

            } catch (SQLException e) {
                try {
                    conn.rollback();
                } catch (SQLException rollbackEx) {
                    System.err.println("Error al hacer rollback: " + rollbackEx.getMessage());
                }
                System.err.println("Error al guardar recuperación de disco: " + e.getMessage());
            } finally {
                try {
                    conn.setAutoCommit(true);
                } catch (SQLException autoCommitEx) {
                    System.err.println("Error al restaurar autoCommit: " + autoCommitEx.getMessage());
                }
            }

        } catch (SQLException e) {
            System.err.println("Error de conexión al guardar recuperación de disco: " + e.getMessage());
        }
    }

    @Override
    public void actualizar(RecuperacionDisco orden) {
        String sqlOrden = """
            UPDATE OrdenRecuperacion
            SET descripcion = ?,
                cantidad_de_equipos = ?,
                estado = ?,
                Solicitante_codigo = ?
            WHERE codigo = ?
            """;

        String sqlDisco = """
            UPDATE RecuperacionDisco
            SET gigabytes = ?,
                prioridad = ?
            WHERE OrdenRecuperacion_codigo = ?
            """;

        String prioridadTexto = orden.isPrioridad() ? "urgente" : "normal";

        try (Connection conn = ConexionBD.getConnection()) {
            conn.setAutoCommit(false);

            try (PreparedStatement psOrden = conn.prepareStatement(sqlOrden);
                 PreparedStatement psDisco = conn.prepareStatement(sqlDisco)) {

                psOrden.setString(1, orden.getDescripcion());
                psOrden.setInt(2, orden.getCantidadEquipos());
                psOrden.setString(3, orden.getEstado());
                psOrden.setString(4, orden.getSolicitante());
                psOrden.setString(5, orden.getCodigo());
                psOrden.executeUpdate();

                psDisco.setInt(1, orden.getGigabyte());
                psDisco.setString(2, prioridadTexto);
                psDisco.setString(3, orden.getCodigo());
                psDisco.executeUpdate();

                conn.commit();

            } catch (SQLException e) {
                try {
                    conn.rollback();
                } catch (SQLException rollbackEx) {
                    System.err.println("Error al hacer rollback: " + rollbackEx.getMessage());
                }
                System.err.println("Error al actualizar recuperación de disco: " + e.getMessage());
            } finally {
                try {
                    conn.setAutoCommit(true);
                } catch (SQLException autoCommitEx) {
                    System.err.println("Error al restaurar autoCommit: " + autoCommitEx.getMessage());
                }
            }

        } catch (SQLException e) {
            System.err.println("Error de conexión al actualizar recuperación de disco: " + e.getMessage());
        }
    }

    @Override
    public void eliminar(RecuperacionDisco orden) {
        String sqlDisco = """
            DELETE FROM RecuperacionDisco
            WHERE OrdenRecuperacion_codigo = ?
            """;

        String sqlOrden = """
            DELETE FROM OrdenRecuperacion
            WHERE codigo = ?
            """;

        try (Connection conn = ConexionBD.getConnection()) {
            conn.setAutoCommit(false);

            try (PreparedStatement psDisco = conn.prepareStatement(sqlDisco);
                 PreparedStatement psOrden = conn.prepareStatement(sqlOrden)) {

                // 1. Eliminar primero de la tabla hija (RecuperacionDisco)
                psDisco.setString(1, orden.getCodigo());
                psDisco.executeUpdate();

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
                System.err.println("Error al eliminar recuperación de disco: " + e.getMessage());
            } finally {
                try {
                    conn.setAutoCommit(true);
                } catch (SQLException autoCommitEx) {
                    System.err.println("Error al restaurar autoCommit: " + autoCommitEx.getMessage());
                }
            }

        } catch (SQLException e) {
            System.err.println("Error de conexión al eliminar recuperación de disco: " + e.getMessage());
        }
    }

    @Override
    public List<RecuperacionDisco> buscar(String criterio) {
        List<RecuperacionDisco> resultados = new ArrayList<>();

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
                rd.gigabytes AS gigabyte,
                rd.prioridad AS prioridad,
                s.nombre AS nombre_solicitante
            FROM OrdenRecuperacion o
            INNER JOIN RecuperacionDisco rd 
                ON o.codigo = rd.OrdenRecuperacion_codigo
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
                    int gigabyte = rs.getInt("gigabyte");
                    boolean prioridad = "urgente".equalsIgnoreCase(rs.getString("prioridad"));
                    String nombreSolicitante = rs.getString("nombre_solicitante");

                    RecuperacionDisco orden = new RecuperacionDisco(
                            codigo,
                            descripcion,
                            cantidadEquipos,
                            estado,
                            solicitante,
                            gigabyte,
                            prioridad
                    );

                    // orden.setNombreSolicitante(nombreSolicitante);

                    resultados.add(orden);
                }
            }

        } catch (SQLException e) {
            System.err.println("Error al buscar órdenes de recuperación de disco: " + e.getMessage());
        }

        return resultados;
    }
}
