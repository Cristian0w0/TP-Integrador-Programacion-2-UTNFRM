package entities;

public class Producto extends Base {

    private String nombre;
    private Double precio;
    private String descripcion;
    private int stock;
    private String imagen;
    private boolean disponible;
    private Categoria categoria;

    public Producto(String nombre,
                    Double precio,
                    String descripcion,
                    int stock,
                    String imagen,
                    Categoria categoria) {
        super();

        if(nombre == null || nombre.isBlank())
            throw new IllegalArgumentException("Nombre obligatorio");

        if(precio < 0)
            throw new IllegalArgumentException("Precio inválido");

        if(stock < 0)
            throw new IllegalArgumentException("Stock inválido");

        this.nombre = nombre;
        this.precio = precio;
        this.descripcion = descripcion;
        this.stock = stock;
        this.imagen = imagen;
        this.disponible = stock > 0;
        this.categoria = categoria;

        categoria.addProducto(this);
    }

    public Double getPrecio() {
        return precio;
    }

    public Categoria getCategoria() {
        return categoria;
    }

    public String getNombre() {
        return nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public int getStock() {
        return stock;
    }

    public String getImagen() {
        return imagen;
    }

    public boolean isDisponible() {
        return disponible;
    }

    public void descontarStock(int cantidad) {
        if (cantidad <= 0) {
            throw new IllegalArgumentException("Cantidad inválida");
        }

        if (cantidad > stock) {
            throw new IllegalArgumentException("Stock insuficiente");
        }

        stock -= cantidad;

        if (stock == 0) {
            disponible = false;
        }
    }

    public void aumentarStock(int cantidad) {
        if (cantidad <= 0) {
            throw new IllegalArgumentException("Cantidad inválida");
        }

        stock += cantidad;
        disponible = true;
    }

    @Override
    public String toString() {
        return "Producto{" +
                "id=" + id +
                ", nombre='" + nombre + '\'' +
                ", precio=" + precio +
                ", stock=" + stock +
                ", categoría= " + categoria.getNombre() +
                ", disponible= " + disponible +
                '}';
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof Producto producto)) return false;
        if (this.id == null || producto.id == null) return false;

        return this.id.equals(producto.id);
    }
}