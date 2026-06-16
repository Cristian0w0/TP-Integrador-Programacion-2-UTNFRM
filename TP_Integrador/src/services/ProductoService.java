package services;

import daos.ProductoDAO;
import entities.Categoria;
import entities.Producto;
import java.util.List;

public class ProductoService extends GenericService<Producto> {

    public ProductoService() {
        super(new ProductoDAO());
    }

    public Producto crear(String nombre,
                        Double precio,
                        String descripcion,
                        int stock,
                        String imagen,
                        Categoria categoria) {

      if(nombre == null || nombre.isBlank())
          throw new IllegalArgumentException("Nombre obligatorio");

      Producto producto = new Producto(
              nombre,
              precio,
              descripcion,
              stock,
              imagen,
              categoria
      );

      guardar(producto);
      return producto;
  }

    public void editar(Long id,
                       String nombre,
                       Double precio,
                       String descripcion,
                       int stock,
                       String imagen,
                       Categoria categoria) {

        validarProducto(precio, stock);

        Producto producto = new Producto(
                nombre,
                precio,
                descripcion,
                stock,
                imagen,
                categoria
        );

        super.editar(id, producto);
    }

    public List<Producto> listarPorCategoria(Long categoriaId) {
        return ((ProductoDAO) dao).listarPorCategoria(categoriaId);
    }
    
    private void validarProducto(Double precio, int stock) {
        if (precio < 0) {
            throw new IllegalArgumentException("Precio inválido");
        }

        if (stock < 0) {
            throw new IllegalArgumentException("Stock inválido");
        }
    }
}