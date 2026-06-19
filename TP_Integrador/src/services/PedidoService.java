package services;

import daos.PedidoDAO;
import entities.Pedido;
import entities.Producto;
import entities.Usuario;
import enums.FormaPago;
import java.util.List;

public class PedidoService extends GenericService<Pedido> {

    public PedidoService() {
        super(new PedidoDAO());
    }

    public Pedido crear(Usuario usuario, FormaPago formaPago) {
        if (usuario == null) {
            throw new IllegalArgumentException("Pedido sin usuario");
        }

        Pedido pedido = new Pedido(usuario, formaPago);
        guardar(pedido);

        return pedido;
    }

    public void agregarProducto(Pedido pedido,
                                Producto producto,
                                int cantidad) {

        if (cantidad <= 0) {
            throw new IllegalArgumentException(
                    "La cantidad debe ser mayor a 0"
            );
        }

        pedido.addDetallePedido(cantidad, producto);
    }

    public void quitarProducto(Pedido pedido,
                               Producto producto) {
        pedido.deleteDetallePedidoByProducto(producto);
    }

    @Override
    public void editar(Long id, Pedido pedido) {
        super.editar(id, pedido);
    }
    
    public List<Pedido> listarPorUsuario(Long usuarioId) {
        return ((PedidoDAO) dao).listarPorUsuario(usuarioId);
    }
    
    @Override
    public void guardar(Pedido pedido) {
        if(pedido.getDetalles().isEmpty()) {
            throw new IllegalStateException(
                    "El pedido debe tener al menos un producto"
            );
        }
        super.guardar(pedido);
    }
}