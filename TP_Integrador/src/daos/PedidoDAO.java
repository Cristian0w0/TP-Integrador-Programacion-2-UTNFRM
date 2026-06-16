package daos;

import configs.ConexionDB;
import entities.DetallePedido;
import entities.Pedido;
import entities.Usuario;
import enums.FormaPago;
import exceptions.EntityNotFoundException;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PedidoDAO implements BaseDAO<Pedido> {

    private final UsuarioDAO usuarioDAO = new UsuarioDAO();
    private final DetallePedidoDAO detallePedidoDAO = new DetallePedidoDAO();

    @Override
    public void guardar(Pedido pedido) {
        String sqlPedido = """
                INSERT INTO pedido
                (fecha, estado, total, forma_pago,
                 usuario_id, eliminado, created_at)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """;

        Connection conn = null;

        try {
            conn = ConexionDB.getConexion();
            conn.setAutoCommit(false);

            PreparedStatement psPedido =
                    conn.prepareStatement(
                            sqlPedido,
                            Statement.RETURN_GENERATED_KEYS
                    );

            psPedido.setDate(1, Date.valueOf(pedido.getFecha()));
            psPedido.setString(2, pedido.getEstado().name());
            psPedido.setDouble(3, pedido.getTotal());
            psPedido.setString(4, pedido.getFormaPago().name());
            psPedido.setLong(5, pedido.getUsuario().getId());
            psPedido.setBoolean(6, false);
            psPedido.setTimestamp(
                    7,
                    Timestamp.valueOf(pedido.getCreatedAt())
            );

            psPedido.executeUpdate();

            ResultSet generatedKeys = psPedido.getGeneratedKeys();

            if (generatedKeys.next()) {
                Long pedidoId = generatedKeys.getLong(1);

                for (DetallePedido detalle : pedido.getDetalles()) {
                    detallePedidoDAO.guardar(detalle, pedidoId, conn);
                }
            }

            conn.commit();

        } catch (EntityNotFoundException e) {
            try {
                if (conn != null) {
                    conn.rollback();
                }
            } catch (SQLException ex) {
                System.out.println("Error al hacer rollback.");
            }

            throw e;

        } catch (SQLException e) {
            try {
                if (conn != null) {
                    conn.rollback();
                }
            } catch (SQLException ex) {
                System.out.println("Error al hacer rollback.");
            }

            System.out.println("Error al guardar el pedido.");

        } catch (Exception e) {
            try {
                if (conn != null) {
                    conn.rollback();
                }
            } catch (SQLException ex) {
                System.out.println("Error al hacer rollback.");
            }

            e.printStackTrace();

        } finally {
            try {
                if (conn != null) {
                    conn.close();
                }
            } catch (SQLException e) {
                System.out.println("Error al cerrar conexión.");
            }
        }
    }

    @Override
    public List<Pedido> listar() {
        List<Pedido> pedidos = new ArrayList<>();

        String sql = """
                SELECT * FROM pedido
                WHERE eliminado = false
                """;

        try (
                Connection conn = ConexionDB.getConexion();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()
        ) {
            while (rs.next()) {
                Usuario usuario =
                        usuarioDAO.buscarPorIdIncluyendoEliminados(
                                rs.getLong("usuario_id"));

                Pedido pedido = new Pedido(
                        usuario,
                        FormaPago.valueOf(rs.getString("forma_pago"))
                );

                pedido.setId(rs.getLong("id"));
                pedidos.add(pedido);
            }

        } catch (EntityNotFoundException e) {
            throw e;

        } catch (SQLException e) {
            System.out.println("Error al listar pedidos.");

        } catch (Exception e) {
            e.printStackTrace();
        }

        return pedidos;
    }

    @Override
    public Pedido buscarPorId(Long id) {
        String sql = """
                SELECT * FROM pedido
                WHERE id = ? AND eliminado = false
                """;

        try (
                Connection conn = ConexionDB.getConexion();
                PreparedStatement ps = conn.prepareStatement(sql)
        ) {
            ps.setLong(1, id);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                Usuario usuario =
                        usuarioDAO.buscarPorIdIncluyendoEliminados(
                                rs.getLong("usuario_id"));

                Pedido pedido = new Pedido(
                        usuario,
                        FormaPago.valueOf(rs.getString("forma_pago"))
                );

                pedido.setId(rs.getLong("id"));
                return pedido;
            }

        } catch (EntityNotFoundException e) {
            throw e;

        } catch (SQLException e) {
            System.out.println("Error al buscar pedido.");

        } catch (Exception e) {
            e.printStackTrace();
        }

        throw new EntityNotFoundException("Pedido no encontrado");
    }

    public List<Pedido> listarPorUsuario(Long usuarioId) {
        List<Pedido> pedidos = new ArrayList<>();

        String sql = """
                SELECT * FROM pedido
                WHERE usuario_id = ? AND eliminado = false
                """;

        try (
                Connection conn = ConexionDB.getConexion();
                PreparedStatement ps = conn.prepareStatement(sql)
        ) {
            ps.setLong(1, usuarioId);
            ResultSet rs = ps.executeQuery();

            while(rs.next()) {
                Usuario usuario =
                        usuarioDAO.buscarPorIdIncluyendoEliminados(
                                rs.getLong("usuario_id")
                        );

                Pedido pedido = new Pedido(
                        usuario,
                        FormaPago.valueOf(rs.getString("forma_pago"))
                );

                pedido.setId(rs.getLong("id"));
                pedidos.add(pedido);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return pedidos;
    }
    
    @Override
    public void editar(Long id, Pedido pedido) {
        String sql = """
                UPDATE pedido
                SET estado = ?, total = ?, forma_pago = ?
                WHERE id = ? AND eliminado = false
                """;

        try (
                Connection conn = ConexionDB.getConexion();
                PreparedStatement ps = conn.prepareStatement(sql)
        ) {
            ps.setString(1, pedido.getEstado().name());
            ps.setDouble(2, pedido.getTotal());
            ps.setString(3, pedido.getFormaPago().name());
            ps.setLong(4, id);

            int rows = ps.executeUpdate();

            if (rows == 0) {
                throw new EntityNotFoundException("Pedido no encontrado");
            }

        } catch (EntityNotFoundException e) {
            throw e;

        } catch (SQLException e) {
            System.out.println("Error al editar el pedido.");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void eliminar(Long id) {
        String sqlPedido = """
                UPDATE pedido
                SET eliminado = true
                WHERE id = ?
                """;

        Connection conn = null;

        try {
            conn = ConexionDB.getConexion();
            conn.setAutoCommit(false);

            detallePedidoDAO.eliminarPorPedido(id);

            try (PreparedStatement ps = conn.prepareStatement(sqlPedido)) {
                ps.setLong(1, id);

                int rows = ps.executeUpdate();

                if(rows == 0) {
                    throw new EntityNotFoundException(
                            "Pedido no encontrado"
                    );
                }
            }

            conn.commit();

        } catch (SQLException e) {
            try {
                if(conn != null) conn.rollback();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            System.out.println("Error eliminando pedido.");
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try {
                if(conn != null) conn.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
}