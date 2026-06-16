package daos;

import configs.ConexionDB;
import entities.Categoria;
import exceptions.EntityNotFoundException;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CategoriaDAO implements BaseDAO<Categoria> {

    @Override
public void guardar(Categoria categoria) {
    String sql = """
            INSERT INTO categoria
            (nombre, descripcion, eliminado, created_at)
            VALUES (?, ?, ?, ?)
            """;

    try (
            Connection conn = ConexionDB.getConexion();
            PreparedStatement ps = conn.prepareStatement(sql,
                    Statement.RETURN_GENERATED_KEYS
            )
    ) {
        ps.setString(1, categoria.getNombre());
        ps.setString(2, categoria.getDescripcion());
        ps.setBoolean(3, false);
        ps.setTimestamp(4, Timestamp.valueOf(categoria.getCreatedAt()));

        ps.executeUpdate();

        ResultSet rs = ps.getGeneratedKeys();

        if (rs.next()) {
            categoria.setId(rs.getLong(1));
        }

    } catch (SQLIntegrityConstraintViolationException e) {
        System.out.println("Ya existe una categoría con ese nombre.");
    } catch (SQLException e) {
        System.out.println("Error al guardar categoría.");
        e.printStackTrace();
    } catch (Exception e) {
        e.printStackTrace();
    }
}

    @Override
    public List<Categoria> listar() {
        List<Categoria> categorias = new ArrayList<>();

        String sql = """
                SELECT * FROM categoria
                WHERE eliminado = false
                """;

        try (
                Connection conn = ConexionDB.getConexion();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()
        ) {
            while (rs.next()) {
                Categoria categoria = new Categoria(
                        rs.getString("nombre"),
                        rs.getString("descripcion")
                );

                categoria.setId(rs.getLong("id"));
                categorias.add(categoria);
            }

        } catch (SQLException e) {
            System.out.println("Error al listar categorías.");

        } catch (Exception e) {
            e.printStackTrace();
        }
        return categorias;
    }

    @Override
    public Categoria buscarPorId(Long id) {
        String sql = """
                SELECT * FROM categoria
                WHERE id = ? AND eliminado = false
                """;

        try (
                Connection conn = ConexionDB.getConexion();
                PreparedStatement ps = conn.prepareStatement(sql)
        ) {
            ps.setLong(1, id);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                Categoria categoria = new Categoria(
                        rs.getString("nombre"),
                        rs.getString("descripcion")
                );

                categoria.setId(rs.getLong("id"));
                return categoria;
            }

        } catch (SQLException e) {
            System.out.println("Error al buscar categoría.");

        } catch (Exception e) {
            e.printStackTrace();
        }

        throw new EntityNotFoundException("Categoría no encontrada");
    }

    @Override
    public void editar(Long id, Categoria categoria) {
        String sql = """
                UPDATE categoria
                SET nombre = ?, descripcion = ?
                WHERE id = ? AND eliminado = false
                """;

        try (
                Connection conn = ConexionDB.getConexion();
                PreparedStatement ps = conn.prepareStatement(sql)
        ) {
            ps.setString(1, categoria.getNombre());
            ps.setString(2, categoria.getDescripcion());
            ps.setLong(3, id);

            int rows = ps.executeUpdate();

            if (rows == 0) {
                throw new EntityNotFoundException("Categoría no encontrada");
            }

        } catch (EntityNotFoundException e) {
            throw e;

        } catch (SQLException e) {
            System.out.println("Error al editar la categoría.");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void eliminar(Long id) {
        String sql = """
                UPDATE categoria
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
                throw new EntityNotFoundException("Categoría no encontrada");
            }

        } catch (EntityNotFoundException e) {
            throw e;

        } catch (SQLException e) {
            System.out.println("Error al eliminar la categoría.");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}