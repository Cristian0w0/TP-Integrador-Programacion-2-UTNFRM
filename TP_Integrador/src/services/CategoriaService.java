package services;

import daos.CategoriaDAO;
import daos.ProductoDAO;
import entities.Categoria;

public class CategoriaService extends GenericService<Categoria> {
    private final ProductoDAO productoDAO = new ProductoDAO();
    
    public CategoriaService() {
        super(new CategoriaDAO());
    }

    public Categoria crear(String nombre, String descripcion) {
        Categoria categoria = new Categoria(nombre, descripcion);
        guardar(categoria);
        return categoria;
    }

    public void editar(Long id, String nombre, String descripcion) {
        Categoria categoria = new Categoria(nombre, descripcion);
        super.editar(id, categoria);
    }
    
    @Override
    public void eliminar(Long id) {
        if(productoDAO.existePorCategoria(id)) {
            throw new IllegalStateException(
                    "No se puede eliminar una categoría con productos asociados"
            );
        }

        dao.eliminar(id);
    }
}