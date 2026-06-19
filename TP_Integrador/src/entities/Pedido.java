package entities;

import enums.Estado;
import enums.FormaPago;
import interfaces.Calculable;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Pedido extends Base implements Calculable {

    private LocalDate fecha;
    private Estado estado;
    private Double total;
    private FormaPago formaPago;
    private Usuario usuario;
    private List<DetallePedido> detalles;

    public Pedido(Usuario usuario, FormaPago formaPago) {
        super();

        if (usuario == null) {
            throw new IllegalArgumentException(
                    "El pedido debe tener un usuario"
            );
        }

        this.fecha = LocalDate.now();
        this.estado = Estado.PENDIENTE;
        this.total = 0.0;
        this.formaPago = formaPago;
        this.usuario = usuario;
        this.detalles = new ArrayList<>();

        usuario.addPedido(this);
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public FormaPago getFormaPago() {
        return formaPago;
    }

    public Double getTotal() {
        return total;
    }

    public Estado getEstado() {
        return estado;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public List<DetallePedido> getDetalles() {
        return detalles;
    }

    public void setFormaPago(FormaPago formaPago) {
        this.formaPago = formaPago;
    }

    public void confirmar() {
        if(estado != Estado.PENDIENTE)
            throw new IllegalStateException("Transición inválida");
        this.estado = Estado.CONFIRMADO;
    }

    public void terminar() {
        if(estado != Estado.CONFIRMADO)
            throw new IllegalStateException("Solo pedidos confirmados pueden terminarse");
        this.estado = Estado.TERMINADO;
    }

    public void cancelar() {
        if (estado == Estado.TERMINADO) {
            throw new IllegalStateException("No se puede cancelar un pedido terminado");
        }
        for (DetallePedido detalle : detalles) {
            detalle.getProducto().aumentarStock(
                    detalle.getCantidad()
            );
        }

        this.estado = Estado.CANCELADO;
    }

    public void addDetallePedido(int cantidad, Producto producto) {
        if (producto == null) {
            throw new IllegalArgumentException(
                    "Producto inválido"
            );
        }

        DetallePedido detalle =
                new DetallePedido(cantidad, producto);

        detalles.add(detalle);

        producto.descontarStock(cantidad);

        calcularTotal();
    }

    public DetallePedido findDetallePedidoByProducto(Producto producto) {
        for (DetallePedido detalle : detalles) {
            if (detalle.getProducto().equals(producto)) {
                return detalle;
            }
        }
        return null;
    }

    public void deleteDetallePedidoByProducto(Producto producto) {
        DetallePedido detalle =
                findDetallePedidoByProducto(producto);

        if (detalle != null) {
            producto.aumentarStock(detalle.getCantidad());
            detalles.remove(detalle);
            calcularTotal();
        }
    }

    @Override
    public void calcularTotal() {
        total = 0.0;

        for (DetallePedido detalle : detalles) {
            total += detalle.getSubtotal();
        }
    }

    @Override
    public String toString() {
        return "Pedido{" +
                "id=" + id +
                ", usuario=" + usuario.getNombre() + " " + usuario.getApellido() +
                ", estado=" + estado +
                ", formaPago=" + formaPago +
                ", total=" + total +
                ", fecha=" + fecha +
                '}';
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof Pedido pedido)) return false;
        if (this.id == null || pedido.id == null) return false;

        return this.id.equals(pedido.id);
    }
}