package daos;

import configs.ConexionDB;
import entities.Categoria;
import entities.Producto;
import exceptions.EntityNotFoundException;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProductoDAO implements BaseDAO<Producto> {

    private final CategoriaDAO categoriaDAO = new CategoriaDAO();

    @Override
    public void guardar(Producto producto) {
        String sql = """
                INSERT INTO producto
                (nombre, precio, descripcion, stock, imagen,
                 disponible, categoria_id, eliminado, created_at)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (
                Connection conn = ConexionDB.getConexion();
                PreparedStatement ps = conn
                        .prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)
        ) {
            ps.setString(1, producto.getNombre());
            ps.setDouble(2, producto.getPrecio());
            ps.setString(3, producto.getDescripcion());
            ps.setInt(4, producto.getStock());
            ps.setString(5, producto.getImagen());
            ps.setBoolean(6, true);
            ps.setLong(7, producto.getCategoria().getId());
            ps.setBoolean(8, false);
            ps.setTimestamp(9, Timestamp.valueOf(producto.getCreatedAt()));

            ps.executeUpdate();
            
            ResultSet rs = ps.getGeneratedKeys();

            if(rs.next()) {
                producto.setId(rs.getLong(1));
            }

        } catch (SQLException e) {
            System.out.println("Error al guardar el producto.");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public List<Producto> listar() {
        List<Producto> productos = new ArrayList<>();

        String sql = """
                SELECT * FROM producto
                WHERE eliminado = false
                """;

        try (
                Connection conn = ConexionDB.getConexion();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()
        ) {
            while (rs.next()) {
                Categoria categoria =
                        categoriaDAO.buscarPorId(rs.getLong("categoria_id"));

                Producto producto = new Producto(
                        rs.getString("nombre"),
                        rs.getDouble("precio"),
                        rs.getString("descripcion"),
                        rs.getInt("stock"),
                        rs.getString("imagen"),
                        categoria
                );

                producto.setId(rs.getLong("id"));
                productos.add(producto);
            }

        } catch (EntityNotFoundException e) {
            throw e;

        } catch (SQLException e) {
            System.out.println("Error al listar productos.");

        } catch (Exception e) {
            e.printStackTrace();
        }

        return productos;
    }

    public List<Producto> listarPorCategoria(Long categoriaId) {
        List<Producto> productos = new ArrayList<>();

        Categoria categoria = categoriaDAO.buscarPorId(categoriaId);

        String sql = """
                SELECT * FROM producto
                WHERE categoria_id = ? AND eliminado = false
                """;

        try (
                Connection conn = ConexionDB.getConexion();
                PreparedStatement ps = conn.prepareStatement(sql)
        ) {
            ps.setLong(1, categoriaId);

            ResultSet rs = ps.executeQuery();

            while(rs.next()) {
                Producto producto = new Producto(
                        rs.getString("nombre"),
                        rs.getDouble("precio"),
                        rs.getString("descripcion"),
                        rs.getInt("stock"),
                        rs.getString("imagen"),
                        categoria
                );

                producto.setId(rs.getLong("id"));
                productos.add(producto);
            }

        } catch (SQLException e) {
            System.out.println("Error al listar productos por categoría.");
        } catch (EntityNotFoundException e) {
            throw new EntityNotFoundException("No existe esa categoría.");
        } catch (Exception e) {
            e.printStackTrace();
        }

        return productos;
    }
    
    @Override
    public Producto buscarPorId(Long id) {
        String sql = """
                SELECT * FROM producto
                WHERE id = ? AND eliminado = false
                """;

        try (
                Connection conn = ConexionDB.getConexion();
                PreparedStatement ps = conn.prepareStatement(sql)
        ) {
            ps.setLong(1, id);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                Categoria categoria =
                        categoriaDAO.buscarPorId(rs.getLong("categoria_id"));

                Producto producto = new Producto(
                        rs.getString("nombre"),
                        rs.getDouble("precio"),
                        rs.getString("descripcion"),
                        rs.getInt("stock"),
                        rs.getString("imagen"),
                        categoria
                );

                producto.setId(rs.getLong("id"));
                return producto;
            }

        } catch (EntityNotFoundException e) {
            throw e;

        } catch (SQLException e) {
            System.out.println("Error al buscar producto.");

        } catch (Exception e) {
            e.printStackTrace();
        }

        throw new EntityNotFoundException("Producto no encontrado");
    }

    @Override
    public void editar(Long id, Producto producto) {
        String sql = """
                UPDATE producto
                SET nombre = ?, precio = ?, descripcion = ?,
                    stock = ?, imagen = ?, categoria_id = ?
                WHERE id = ? AND eliminado = false
                """;

        try (
                Connection conn = ConexionDB.getConexion();
                PreparedStatement ps = conn.prepareStatement(sql)
        ) {
            ps.setString(1, producto.getNombre());
            ps.setDouble(2, producto.getPrecio());
            ps.setString(3, producto.getDescripcion());
            ps.setInt(4, producto.getStock());
            ps.setString(5, producto.getImagen());
            ps.setLong(6, producto.getCategoria().getId());
            ps.setLong(7, id);

            int rows = ps.executeUpdate();

            if (rows == 0) {
                throw new EntityNotFoundException("Producto no encontrado");
            }

        } catch (EntityNotFoundException e) {
            throw e;

        } catch (SQLException e) {
            System.out.println("Error al editar el producto.");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void eliminar(Long id) {
        String sql = """
                UPDATE producto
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
                throw new EntityNotFoundException("Producto no encontrado");
            }

        } catch (EntityNotFoundException e) {
            throw e;

        } catch (SQLException e) {
            System.out.println("Error al eliminar el producto.");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    public boolean existePorCategoria(Long categoriaId) {
        String sql = """
                SELECT COUNT(*) FROM producto
                WHERE categoria_id = ? AND eliminado = false
                """;

        try (
                Connection conn = ConexionDB.getConexion();
                PreparedStatement ps = conn.prepareStatement(sql)
        ) {
            ps.setLong(1, categoriaId);
            ResultSet rs = ps.executeQuery();

            if(rs.next()) {
                return rs.getInt(1) > 0;
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }
}