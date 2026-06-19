import entities.Categoria;
import entities.Producto;
import entities.Usuario;
import entities.Pedido;
import enums.FormaPago;
import enums.Rol;
import exceptions.EntityNotFoundException;
import services.CategoriaService;
import services.ProductoService;
import services.UsuarioService;
import services.PedidoService;
import java.util.Scanner;

public class Main {
    private static final Scanner sc = new Scanner(System.in);

    private static final CategoriaService categoriaService =
            new CategoriaService();
    private static final ProductoService productoService =
            new ProductoService();
    private static final UsuarioService usuarioService =
            new UsuarioService();
    private static final PedidoService pedidoService =
            new PedidoService();

    public static void main(String[] args) {
        int opcion;

        do {
            System.out.println("\n=== SISTEMA DE PEDIDOS (FOOD STORE) ===");
            System.out.println("1. Categorías");
            System.out.println("2. Productos");
            System.out.println("3. Usuarios");
            System.out.println("4. Pedidos");
            System.out.println("0. Salir");

            opcion = leerEntero("Seleccione: ");

            switch (opcion) {
                case 1 -> menuCategorias();
                case 2 -> menuProductos();
                case 3 -> menuUsuarios();
                case 4 -> menuPedidos();
                case 0 -> System.out.println("Saliendo...");
                default -> System.out.println("Opción inválida");
            }

        } while (opcion != 0);
    }

    private static void menuCategorias() {
        int opcion;

        do {
            System.out.println("\n=== CATEGORIAS ===");
            System.out.println("1. Listar");
            System.out.println("2. Crear");
            System.out.println("3. Editar");
            System.out.println("4. Eliminar");
            System.out.println("0. Volver");

            opcion = leerEntero("Seleccione: ");

            switch (opcion) {
                case 1 -> {
                    try {
                        var categorias = categoriaService.listar();
                        if (categorias.isEmpty()) {
                            System.out.println("No hay categorías cargadas.");
                        } else {
                            categorias.forEach(System.out::println);
                        }
                    } catch (Exception e) {
                        System.out.println("Error al listar categorías.");
                    }
                }

                case 2 -> {
                    try {
                        System.out.print("Nombre: ");
                        String nombre = sc.nextLine();
                        System.out.print("Descripción: ");
                        String descripcion = sc.nextLine();
                        Long categoria_id = categoriaService
                                .crear(nombre, descripcion).getId();
                        System.out.println("Categoría creada. ID generado: " + 
                                categoria_id);
                    } catch (IllegalArgumentException e) {
                        System.out.println(e.getMessage());
                    } catch (Exception e) {
                        System.out.println("Error al crear categoría.");
                    }
                }

                case 3 -> {
                    try {
                        categoriaService.listar().forEach(System.out::println);

                        Long id = leerLong("ID a editar: ");
                        Categoria categoria_actual = categoriaService.buscarPorId(id);

                        System.out.print("Nuevo nombre (Enter para mantener): ");
                        String nombre = sc.nextLine();
                        if(nombre.isBlank()) nombre = categoria_actual.getNombre();

                        System.out.print("Nueva descripción (Enter para mantener): ");
                        String descripcion = sc.nextLine();
                        if(descripcion.isBlank()) descripcion = categoria_actual.getDescripcion();
                        
                        categoriaService.editar(id, nombre, descripcion);
                        System.out.println("Categoría editada.");
                    } catch (EntityNotFoundException | 
                            IllegalArgumentException e) {
                        System.out.println(e.getMessage());
                    } catch (Exception e) {
                        System.out.println("Error al editar categoría.");
                    }
                }

                case 4 -> {
                    try {
                        categoriaService.listar().forEach(System.out::println);
                        Long id = leerLong("ID a eliminar: ");

                        System.out.print("¿Confirmar eliminación? ('S' para "
                                + "confirmar): ");
                        String confirmacion = sc.nextLine();

                        if(confirmacion.equalsIgnoreCase("S")) {
                            categoriaService.eliminar(id);
                            System.out.println("Categoría eliminada.");
                        } else {
                            System.out.println("Operación cancelada.");
                        }
                    } catch (IllegalStateException | EntityNotFoundException e) {
                        System.out.println(e.getMessage());
                    } catch (Exception e) {
                        System.out.println("Error al eliminar categoría.");
                    }
                }
            }

        } while (opcion != 0);
    }

    private static void menuProductos() {
        int opcion;

        do {
            System.out.println("\n=== PRODUCTOS ===");
            System.out.println("1. Listar");
            System.out.println("2. Listar por categoría");
            System.out.println("3. Crear");
            System.out.println("4. Editar");
            System.out.println("5. Eliminar");
            System.out.println("0. Volver");

            opcion = leerEntero("Seleccione: ");

            switch (opcion) {
                case 1 -> {
                    try {
                        productoService.listar().forEach(System.out::println);
                    } catch (Exception e) {
                        System.out.println("Error al listar productos.");
                    }
                }
                
                case 2 -> {
                    try {
                        categoriaService.listar().forEach(System.out::println);
                        Long categoriaId = leerLong("Seleccione ID a listar: ");
                        try {
                            var productos = productoService.listarPorCategoria(categoriaId);

                            if(productos.isEmpty()) {
                                System.out.println("No hay productos en esa categoría.");
                            } else {
                                productos.forEach(System.out::println);
                            }

                        } catch (EntityNotFoundException e) {
                            System.out.println(e.getMessage());
                        }
                    } catch (Exception e) {
                        System.out.println("Error al listar productos.");
                    }
                }
                
                case 3 -> {
                    try {
                        System.out.print("Nombre: ");
                        String nombre = sc.nextLine();

                        System.out.print("Descripción: ");
                        String descripcion = sc.nextLine();

                        Double precio = leerDouble("Precio: ");
                        int stock = leerEntero("Stock: ");

                        System.out.print("Imagen: ");
                        String imagen = sc.nextLine();

                        categoriaService.listar().forEach(System.out::println);

                        Long categoriaId = leerLong("ID categoría: ");

                        Categoria categoria =
                                categoriaService.buscarPorId(categoriaId);

                        Producto producto = productoService.crear(
                                nombre,
                                precio,
                                descripcion,
                                stock,
                                imagen,
                                categoria
                        );

                        System.out.println(
                                "Producto creado con ID: " + producto.getId()
                        );

                    } catch (IllegalArgumentException e) {
                        System.out.println(e.getMessage());

                    } catch (EntityNotFoundException e) {
                        System.out.println("La categoría no existe.");

                    } catch (Exception e) {
                        System.out.println("Error al crear producto.");
                    }
                }

                case 4 -> {
                    try {
                        productoService.listar().forEach(System.out::println);

                        Long id = leerLong("ID a editar: ");
                        Producto producto = productoService.buscarPorId(id);

                        System.out.print("Nombre (" + producto.getNombre() + "): ");
                        String nombre = sc.nextLine();
                        if(nombre.isBlank()) {
                            nombre = producto.getNombre();
                        }

                        System.out.print("Precio (" + producto.getPrecio() + "): ");
                        String precioInput = sc.nextLine();
                        Double precio = precioInput.isBlank()
                                ? producto.getPrecio()
                                : Double.parseDouble(precioInput);

                        System.out.print("Descripción (" + producto.getDescripcion() + "): ");
                        String descripcion = sc.nextLine();
                        if(descripcion.isBlank()) {
                            descripcion = producto.getDescripcion();
                        }

                        System.out.print("Stock (" + producto.getStock() + "): ");
                        String stockInput = sc.nextLine();
                        int stock = stockInput.isBlank()
                                ? producto.getStock()
                                : Integer.parseInt(stockInput);

                        System.out.print("Imagen (" + producto.getImagen() + "): ");
                        String imagen = sc.nextLine();
                        if(imagen.isBlank()) {
                            imagen = producto.getImagen();
                        }

                        categoriaService.listar().forEach(System.out::println);
                        System.out.print(
                                "ID categoría (" +
                                producto.getCategoria().getId() +
                                "): "
                        );

                        String categoriaInput = sc.nextLine();

                        Categoria categoria = categoriaInput.isBlank()
                                ? producto.getCategoria()
                                : categoriaService.buscarPorId(
                                        Long.parseLong(categoriaInput)
                                );

                        productoService.editar(
                                id,
                                nombre,
                                precio,
                                descripcion,
                                stock,
                                imagen,
                                categoria
                        );

                        System.out.println("Producto editado.");

                    } catch (EntityNotFoundException | 
                            IllegalArgumentException e) {
                        System.out.println(e.getMessage());
                    } catch (Exception e) {
                        System.out.println("Error al editar producto.");
                    }
                }

                case 5 -> {
                    try {
                        productoService.listar().forEach(System.out::println);

                        Long id = leerLong("ID a eliminar: ");

                        System.out.print("¿Confirmar eliminación? "
                                + "('S' para confirmar): ");
                        String confirmacion = sc.nextLine();

                        if(confirmacion.equalsIgnoreCase("s")) {
                            productoService.eliminar(id);
                            System.out.println("Producto eliminado.");
                        } else {
                            System.out.println("Operación cancelada.");
                        }
                    } catch (EntityNotFoundException e) {
                        System.out.println(e.getMessage());
                    } catch (Exception e) {
                        System.out.println("Error al eliminar producto.");
                    }
                }
            }

        } while (opcion != 0);
    }

    private static void menuUsuarios() {
        int opcion;

        do {
            System.out.println("\n=== USUARIOS ===");
            System.out.println("1. Listar");
            System.out.println("2. Crear");
            System.out.println("3. Editar");
            System.out.println("4. Eliminar");
            System.out.println("0. Volver");

            opcion = leerEntero("Seleccione: ");

            switch (opcion) {
                case 1 -> {
                    try {
                        var usuarios = usuarioService.listar();

                        if(usuarios.isEmpty()) {
                            System.out.println("No hay usuarios cargados.");
                        } else {
                            usuarios.forEach(System.out::println);
                        }
                    } catch (Exception e) {
                        System.out.println("Error al listar usuarios.");
                    }
                }

                case 2 -> {
                    try {
                        System.out.print("Nombre: ");
                        String nombre = sc.nextLine();

                        System.out.print("Apellido: ");
                        String apellido = sc.nextLine();

                        String mail;
                        while(true) {
                            System.out.print("Mail: ");
                            mail = sc.nextLine();

                            if(mail.isBlank()) {
                                System.out.println("El mail no puede estar "
                                        + "vacío.");
                                continue;
                            }
                            
                            if(!mail.contains("@") || !mail.contains(".")) {
                                System.out.println("Formato de mail inválido");
                                continue;
                            }

                            break;
                        }

                        System.out.print("Celular: ");
                        String celular = sc.nextLine();

                        System.out.print("Password: ");
                        String password = sc.nextLine();

                        System.out.println("Rol: 1.ADMIN 2.USUARIO");
                        int rolInput = leerEntero("Seleccione: ");

                        Rol rol = (rolInput == 1)
                                ? Rol.ADMIN
                                : Rol.USUARIO;

                        var usuario = usuarioService.crear(
                                nombre,
                                apellido,
                                mail,
                                celular,
                                password,
                                rol
                        );

                        System.out.println("Usuario creado con ID: " 
                                + usuario.getId());

                    } catch (IllegalArgumentException e) {
                        System.out.println(e.getMessage());
                    } catch (Exception e) {
                        System.out.println("Error al crear usuario.");
                    }
                }

                case 3 -> {
                    try {
                        usuarioService.listar().forEach(System.out::println);

                        Long id = leerLong("ID a editar: ");
                        Usuario usuario = usuarioService.buscarPorId(id);

                        System.out.print("Nombre (" + usuario.getNombre() + "): ");
                        String nombre = sc.nextLine();
                        if(nombre.isBlank()) nombre = usuario.getNombre();

                        System.out.print("Apellido (" + usuario.getApellido() + "): ");
                        String apellido = sc.nextLine();
                        if(apellido.isBlank()) apellido = usuario.getApellido();

                        System.out.print("Mail (" + usuario.getMail() + "): ");
                        String mail = sc.nextLine();
                        if(mail.isBlank()) mail = usuario.getMail();

                        System.out.print("Celular (" + usuario.getCelular() + "): ");
                        String celular = sc.nextLine();
                        if(celular.isBlank()) celular = usuario.getCelular();

                        System.out.print("Password (" + usuario.getPassword() + "): ");
                        String password = sc.nextLine();
                        if(password.isBlank()) password = usuario.getPassword();

                        System.out.println("Rol actual: " + usuario.getRol());
                        System.out.println("1.ADMIN 2.USUARIO");
                        String rolInput = sc.nextLine();

                        Rol rol = rolInput.isBlank()
                                ? usuario.getRol()
                                : (Integer.parseInt(rolInput) == 1
                                    ? Rol.ADMIN
                                    : Rol.USUARIO);

                        usuarioService.editar(
                                id,
                                nombre,
                                apellido,
                                mail,
                                celular,
                                password,
                                rol
                        );

                        System.out.println("Usuario actualizado.");

                    } catch (EntityNotFoundException e) {
                        System.out.println(e.getMessage());
                    } catch (Exception e) {
                        System.out.println("Error al editar usuario.");
                    }
                }

                case 4 -> {
                    try {
                        usuarioService.listar().forEach(System.out::println);

                        Long id = leerLong("ID a eliminar: ");

                        System.out.print("¿Confirmar eliminación? (s/n): ");
                        String confirmacion = sc.nextLine();

                        if(confirmacion.equalsIgnoreCase("s")) {
                            usuarioService.eliminar(id);
                            System.out.println("Usuario eliminado.");
                        } else {
                            System.out.println("Operación cancelada.");
                        }

                    } catch (EntityNotFoundException e) {
                        System.out.println(e.getMessage());
                    } catch (Exception e) {
                        System.out.println("Error al eliminar usuario.");
                    }
                }
            }

        } while (opcion != 0);
    }

    private static void menuPedidos() {
        int opcion;

        do {
            System.out.println("\n=== PEDIDOS ===");
            System.out.println("1. Listar");
            System.out.println("2. Listar por usuario");
            System.out.println("3. Crear");
            System.out.println("4. Editar");
            System.out.println("5. Eliminar");
            System.out.println("0. Volver");

            opcion = leerEntero("Seleccione: ");

            switch (opcion) {
                case 1 -> {
                    try {
                        var pedidos = pedidoService.listar();

                        if(pedidos.isEmpty()) {
                            System.out.println("No hay pedidos cargados.");
                        } else {
                            pedidos.forEach(System.out::println);
                        }
                    } catch (Exception e) {
                        System.out.println("Error al listar pedidos.");
                    }
                }
                
                case 2 -> {
                    try {
                        usuarioService.listar().forEach(System.out::println);

                        Long usuarioId = leerLong("ID usuario: ");

                        var pedidos = pedidoService.listarPorUsuario(usuarioId);

                        if(pedidos.isEmpty()) {
                            System.out.println("Ese usuario no tiene pedidos.");
                        } else {
                            pedidos.forEach(System.out::println);
                        }
                    } catch (Exception e) {
                        System.out.println("Error al listar pedidos");
                    }
                }
                
                case 3 -> {
                    try {
                        usuarioService.listar().forEach(System.out::println);

                        Long usuarioId = leerLong("ID usuario: ");
                        Usuario usuario =
                                usuarioService.buscarPorId(usuarioId);

                        System.out.println("Forma de pago:");
                        System.out.println("1. TARJETA");
                        System.out.println("2. TRANSFERENCIA");
                        System.out.println("3. EFECTIVO");

                        int forma = leerEntero("Seleccione: ");

                        FormaPago formaPago = switch (forma) {
                            case 1 -> FormaPago.TARJETA;
                            case 2 -> FormaPago.TRANSFERENCIA;
                            default -> FormaPago.EFECTIVO;
                        };

                        Pedido pedido = new Pedido(usuario, formaPago);

                        String seguir;

                        do {
                            productoService.listar()
                                    .forEach(System.out::println);

                            Long productoId = leerLong("ID producto: ");

                            Producto producto =
                                    productoService.buscarPorId(productoId);

                            int cantidad = leerEntero("Cantidad: ");

                            pedido.addDetallePedido(cantidad, producto);

                            System.out.print("¿Agregar otro producto? (s/n): ");
                            seguir = sc.nextLine();

                        } while (seguir.equalsIgnoreCase("s"));

                        pedidoService.guardar(pedido);
                        System.out.println("Pedido creado.");

                    } catch (EntityNotFoundException | 
                            IllegalArgumentException e) {
                        System.out.println(e.getMessage());
                    } catch (Exception e) {
                        System.out.println("Error al crear pedido.");
                    }
                }

                case 4 -> {
                    try {
                        pedidoService.listar().forEach(System.out::println);

                        Long id = leerLong("ID pedido: ");

                        Pedido pedido = pedidoService.buscarPorId(id);

                        System.out.println("1. CONFIRMADO");
                        System.out.println("2. TERMINADO");
                        System.out.println("3. CANCELADO");

                        int estadoInput = leerEntero("Seleccione: ");

                        boolean estadoValido = true;

                        switch (estadoInput) {
                            case 1 -> pedido.confirmar();
                            case 2 -> pedido.terminar();
                            case 3 -> pedido.cancelar();
                            default -> {
                                System.out.println("Estado inválido.");
                                estadoValido = false;
                            }
                        }

                        if(!estadoValido) return;

                        System.out.println("Forma de pago:");
                        System.out.println("1. TARJETA");
                        System.out.println("2. TRANSFERENCIA");
                        System.out.println("3. EFECTIVO");

                        int formaInput = leerEntero("Seleccione: ");

                        switch (formaInput) {
                            case 1 -> pedido.setFormaPago(FormaPago.TARJETA);
                            case 2 -> pedido.setFormaPago(FormaPago.TRANSFERENCIA);
                            case 3 -> pedido.setFormaPago(FormaPago.EFECTIVO);
                            default -> {
                                System.out.println("Forma de pago inválida.");
                                return;
                            }
                        }
                        
                        pedidoService.editar(id, pedido);

                        System.out.println("Pedido actualizado.");

                    } catch (EntityNotFoundException e) {
                        System.out.println(e.getMessage());
                    } catch (Exception e) {
                        System.out.println("Error al editar pedido.");
                    }
                }

                case 5 -> {
                    try {
                        pedidoService.listar().forEach(System.out::println);
                        Long id = leerLong("ID a eliminar: ");

                        System.out.print("¿Confirmar eliminación? (s/n): ");
                        String confirmacion = sc.nextLine();

                        if(confirmacion.equalsIgnoreCase("s")) {
                            pedidoService.eliminar(id);
                            System.out.println("Pedido eliminado.");
                        } else {
                            System.out.println("Operación cancelada.");
                        }

                    } catch (EntityNotFoundException e) {
                        System.out.println(e.getMessage());
                    } catch (Exception e) {
                        System.out.println("Error al eliminar pedido.");
                    }
                }
            }

        } while (opcion != 0);
    }

    private static int leerEntero(String mensaje) {
        while (true) {
            try {
                System.out.print(mensaje);
                return Integer.parseInt(sc.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Ingrese un número válido.");
            } catch (Exception e) {
                System.out.println("Error inesperado.");
            }
        }
    }

    private static Long leerLong(String mensaje) {
        while (true) {
            try {
                System.out.print(mensaje);
                return Long.parseLong(sc.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Ingrese un ID válido.");
            } catch (Exception e) {
                System.out.println("Error inesperado.");
            }
        }
    }

    private static Double leerDouble(String mensaje) {
        while (true) {
            try {
                System.out.print(mensaje);
                return Double.parseDouble(sc.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Ingrese un número válido.");
            } catch (Exception e) {
                System.out.println("Error inesperado.");
            }
        }
    }
}