package daos;

import configs.ConexionDB;
import entities.Usuario;
import enums.Rol;
import exceptions.EntityNotFoundException;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UsuarioDAO implements BaseDAO<Usuario> {

    @Override
    public void guardar(Usuario usuario) {
        String sql = """
                INSERT INTO usuario
                (nombre, apellido, mail, celular, password,
                 rol, eliminado, created_at)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (
                Connection conn = ConexionDB.getConexion();
                PreparedStatement ps = conn.prepareStatement(
                        sql,
                        Statement.RETURN_GENERATED_KEYS)
        ) {
            ps.setString(1, usuario.getNombre());
            ps.setString(2, usuario.getApellido());
            ps.setString(3, usuario.getMail());
            ps.setString(4, usuario.getCelular());
            ps.setString(5, usuario.getPassword());
            ps.setString(6, usuario.getRol().name());
            ps.setBoolean(7, false);
            ps.setTimestamp(8, Timestamp.valueOf(usuario.getCreatedAt()));

            ps.executeUpdate();
            
            ResultSet rs = ps.getGeneratedKeys();
            if(rs.next()) {
                usuario.setId(rs.getLong(1));
            }

        } catch (SQLIntegrityConstraintViolationException e) {
            System.out.println("El mail ya existe.");

        } catch (SQLException e) {
            System.out.println("Error al guardar el usuario.");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public List<Usuario> listar() {
        List<Usuario> usuarios = new ArrayList<>();

        String sql = """
                SELECT * FROM usuario
                WHERE eliminado = false
                """;

        try (
                Connection conn = ConexionDB.getConexion();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()
        ) {
            while (rs.next()) {
                Usuario usuario = new Usuario(
                        rs.getString("nombre"),
                        rs.getString("apellido"),
                        rs.getString("mail"),
                        rs.getString("celular"),
                        rs.getString("password"),
                        Rol.valueOf(rs.getString("rol"))
                );

                usuario.setId(rs.getLong("id"));
                usuarios.add(usuario);
            }

        } catch (SQLException e) {
            System.out.println("Error al listar usuarios.");

        } catch (Exception e) {
            e.printStackTrace();
        }

        return usuarios;
    }

    @Override
    public Usuario buscarPorId(Long id) {
        String sql = """
                SELECT * FROM usuario
                WHERE id = ? AND eliminado = false
                """;

        try (
                Connection conn = ConexionDB.getConexion();
                PreparedStatement ps = conn.prepareStatement(sql)
        ) {
            ps.setLong(1, id);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                Usuario usuario = new Usuario(
                        rs.getString("nombre"),
                        rs.getString("apellido"),
                        rs.getString("mail"),
                        rs.getString("celular"),
                        rs.getString("password"),
                        Rol.valueOf(rs.getString("rol"))
                );

                usuario.setId(rs.getLong("id"));
                return usuario;
            }

        } catch (SQLException e) {
            System.out.println("Error al buscar usuario.");

        } catch (Exception e) {
            e.printStackTrace();
        }

        throw new EntityNotFoundException("Usuario no encontrado");
    }
    
    public Usuario buscarPorIdIncluyendoEliminados(Long id) {
        String sql = """
                SELECT * FROM usuario
                WHERE id = ?
                """;

        try (
                Connection conn = ConexionDB.getConexion();
                PreparedStatement ps = conn.prepareStatement(sql)
        ) {
            ps.setLong(1, id);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                Usuario usuario = new Usuario(
                        rs.getString("nombre"),
                        rs.getString("apellido"),
                        rs.getString("mail"),
                        rs.getString("celular"),
                        rs.getString("password"),
                        Rol.valueOf(rs.getString("rol"))
                );

                usuario.setId(rs.getLong("id"));
                return usuario;
            }

        } catch (SQLException e) {
            System.out.println("Error al buscar usuario.");

        } catch (Exception e) {
            e.printStackTrace();
        }

        throw new EntityNotFoundException("Usuario no encontrado");
    }

    @Override
    public void editar(Long id, Usuario usuario) {
        String sql = """
                UPDATE usuario
                SET nombre = ?, apellido = ?, mail = ?,
                    celular = ?, password = ?, rol = ?
                WHERE id = ? AND eliminado = false
                """;

        try (
                Connection conn = ConexionDB.getConexion();
                PreparedStatement ps = conn.prepareStatement(sql)
        ) {
            ps.setString(1, usuario.getNombre());
            ps.setString(2, usuario.getApellido());
            ps.setString(3, usuario.getMail());
            ps.setString(4, usuario.getCelular());
            ps.setString(5, usuario.getPassword());
            ps.setString(6, usuario.getRol().name());
            ps.setLong(7, id);

            int rows = ps.executeUpdate();

            if (rows == 0) {
                throw new EntityNotFoundException("Usuario no encontrado");
            }

        } catch (EntityNotFoundException e) {
            throw e;

        } catch (SQLIntegrityConstraintViolationException e) {
            System.out.println("El mail ya está en uso.");

        } catch (SQLException e) {
            System.out.println("Error al editar el usuario.");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void eliminar(Long id) {
        String sql = """
                UPDATE usuario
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
                throw new EntityNotFoundException("Usuario no encontrado");
            }

        } catch (EntityNotFoundException e) {
            throw e;

        } catch (SQLException e) {
            System.out.println("Error al eliminar el usuario.");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}