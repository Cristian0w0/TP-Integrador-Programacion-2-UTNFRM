package daos;

import configs.ConexionDB;
import entities.DetallePedido;
import entities.Producto;
import exceptions.EntityNotFoundException;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DetallePedidoDAO {

    private final ProductoDAO productoDAO = new ProductoDAO();

    public void guardar(DetallePedido detalle, Long pedidoId, Connection conn) {
        String sql = """
                INSERT INTO detalle_pedido
                (cantidad, subtotal, producto_id,
                 pedido_id, eliminado, created_at)
                VALUES (?, ?, ?, ?, ?, ?)
                """;

        try (
                PreparedStatement ps = conn.prepareStatement(sql)
        ) {
            ps.setInt(1, detalle.getCantidad());
            ps.setDouble(2, detalle.getSubtotal());
            ps.setLong(3, detalle.getProducto().getId());
            ps.setLong(4, pedidoId);
            ps.setBoolean(5, false);
            ps.setTimestamp(6, Timestamp.valueOf(detalle.getCreatedAt()));

            ps.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Error al guardar detalle del pedido.",
                    e
            );

        } catch (Exception e) {
            throw new RuntimeException(
                    "Error inesperado al guardar detalle.",
                    e
            );
        }
    }

    public List<DetallePedido> listarPorPedido(Long pedidoId) {
        List<DetallePedido> detalles = new ArrayList<>();

        String sql = """
                SELECT * FROM detalle_pedido
                WHERE pedido_id = ? AND eliminado = false
                """;

        try (
                Connection conn = ConexionDB.getConexion();
                PreparedStatement ps = conn.prepareStatement(sql)
        ) {
            ps.setLong(1, pedidoId);

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Producto producto =
                        productoDAO.buscarPorId(rs.getLong("producto_id"));

                DetallePedido detalle = new DetallePedido(
                        rs.getInt("cantidad"),
                        producto
                );

                detalle.setId(rs.getLong("id"));
                detalles.add(detalle);
            }

        } catch (EntityNotFoundException e) {
            throw e;

        } catch (SQLException e) {
            System.out.println("Error al listar detalles del pedido.");

        } catch (Exception e) {
            e.printStackTrace();
        }

        return detalles;
    }

    public void eliminar(Long id) {
        String sql = """
                UPDATE detalle_pedido
                SET eliminado = true
                WHERE id = ?
                """;

        try (
                Connection conn = ConexionDB.getConexion();
                PreparedStatement ps = conn.prepareStatement(sql)
        ) {
            ps.setLong(1, id);

            int rows = ps.executeUpdate();

            if (rows == 0) {
                throw new EntityNotFoundException(
                        "Detalle de pedido no encontrado"
                );
            }

        } catch (EntityNotFoundException e) {
            throw e;

        } catch (SQLException e) {
            System.out.println("Error al eliminar detalle del pedido.");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void eliminarPorPedido(Long pedidoId) {
        String sql = """
                UPDATE detalle_pedido
                SET eliminado = true
                WHERE pedido_id = ?
                """;

        try (
                Connection conn = ConexionDB.getConexion();
                PreparedStatement ps = conn.prepareStatement(sql)
        ) {
            ps.setLong(1, pedidoId);

            ps.executeUpdate();

        } catch (SQLException e) {
            System.out.println("Error al eliminar detalles del pedido.");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}