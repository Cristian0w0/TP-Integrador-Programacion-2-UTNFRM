package services;

import daos.UsuarioDAO;
import entities.Usuario;
import enums.Rol;

public class UsuarioService extends GenericService<Usuario> {

    public UsuarioService() {
        super(new UsuarioDAO());
    }

    public Usuario crear(String nombre,
                         String apellido,
                         String mail,
                         String celular,
                         String password,
                         Rol rol) {

        Usuario usuario = new Usuario(
                nombre,
                apellido,
                mail,
                celular,
                password,
                rol
        );

        guardar(usuario);
        return usuario;
    }

    public void editar(Long id,
                       String nombre,
                       String apellido,
                       String mail,
                       String celular,
                       String password,
                       Rol rol) {

        Usuario usuario = new Usuario(
                nombre,
                apellido,
                mail,
                celular,
                password,
                rol
        );

        super.editar(id, usuario);
    }
}