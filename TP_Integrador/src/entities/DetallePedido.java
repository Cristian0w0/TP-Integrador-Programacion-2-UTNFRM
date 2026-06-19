package entities;

public class DetallePedido extends Base {

    private int cantidad;
    private Double subtotal;
    private Producto producto;

    public DetallePedido(int cantidad, Producto producto) {
        super();

        if (cantidad <= 0) {
            throw new IllegalArgumentException(
                    "La cantidad debe ser mayor a 0"
            );
        }

        if (producto == null) {
            throw new IllegalArgumentException(
                    "El producto no puede ser null"
            );
        }

        this.cantidad = cantidad;
        this.producto = producto;
        this.subtotal = cantidad * producto.getPrecio();
    }

    public Producto getProducto() {
        return producto;
    }

    public Double getSubtotal() {
        return subtotal;
    }

    public int getCantidad() {
        return cantidad;
    }

    @Override
    public String toString() {
        return "DetallePedido{" +
                "producto=" + producto +
                ", cantidad=" + cantidad +
                ", subtotal=" + subtotal +
                '}';
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof DetallePedido detalle)) return false;
        if (this.id == null || detalle.id == null) return false;

        return this.id.equals(detalle.id);
    }
}