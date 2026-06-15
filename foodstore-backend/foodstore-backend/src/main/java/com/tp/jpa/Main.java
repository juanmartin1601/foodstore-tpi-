package com.tp.jpa;

import com.tp.jpa.model.*;
import com.tp.jpa.model.enums.*;
import com.tp.jpa.repository.*;
import com.tp.jpa.util.JPAUtil;
import jakarta.persistence.EntityManager;

import java.time.LocalDate;
import java.util.*;

public class Main {

    private static final CategoriaRepository categoriaRepo = new CategoriaRepository();
    private static final ProductoRepository productoRepo = new ProductoRepository();
    private static final UsuarioRepository usuarioRepo = new UsuarioRepository();
    private static final PedidoRepository pedidoRepo = new PedidoRepository();

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        int op;
        do {
            System.out.println("\n=============================================");
            System.out.println("     FOOD STORE - Menu Principal");
            System.out.println("=============================================");
            System.out.println("  1. Gestionar Categorias");
            System.out.println("  2. Gestionar Productos");
            System.out.println("  3. Gestionar Usuarios");
            System.out.println("  4. Gestionar Pedidos");
            System.out.println("  5. Reportes");
            System.out.println("  0. Salir");
            System.out.println("=============================================");
            System.out.print("Seleccione: ");
            op = leerInt(scanner);
            switch (op) {
                case 1 -> menuCategorias(scanner);
                case 2 -> menuProductos(scanner);
                case 3 -> menuUsuarios(scanner);
                case 4 -> menuPedidos(scanner);
                case 5 -> menuReportes(scanner);
                case 0 -> System.out.println("Cerrando aplicacion...");
                default -> System.out.println("Opcion no valida.");
            }
        } while (op != 0);
        scanner.close();
        JPAUtil.close();
    }

    // ====================================================================
    //  CATEGORIAS
    // ====================================================================
    private static void menuCategorias(Scanner sc) {
        int op;
        do {
            System.out.println("\n--- CATEGORIAS ---");
            System.out.println("  1. Alta  2. Modificar  3. Baja logica  4. Listado  0. Volver");
            System.out.print("Seleccione: ");
            op = leerInt(sc);
            switch (op) {
                case 1 -> altaCategoria(sc);
                case 2 -> modificarCategoria(sc);
                case 3 -> bajaCategoria(sc);
                case 4 -> listarCategorias();
                case 0 -> {}
                default -> System.out.println("Opcion no valida.");
            }
        } while (op != 0);
    }

    private static void altaCategoria(Scanner sc) {
        System.out.println("\n>> ALTA DE CATEGORIA");
        System.out.print("Nombre: ");
        String nombre = sc.nextLine().trim();
        if (nombre.isEmpty()) { System.out.println("Error: nombre obligatorio."); return; }
        System.out.print("Descripcion: ");
        String desc = sc.nextLine().trim();
        Categoria cat = Categoria.builder().nombre(nombre).descripcion(desc).build();
        cat = categoriaRepo.guardar(cat);
        System.out.println("Categoria creada con ID: " + cat.getId());
    }

    private static void modificarCategoria(Scanner sc) {
        System.out.println("\n>> MODIFICAR CATEGORIA");
        List<Categoria> activas = categoriaRepo.listarActivos();
        if (activas.isEmpty()) { System.out.println("No hay categorias activas."); return; }
        activas.forEach(c -> System.out.println("  ID:" + c.getId() + " | " + c.getNombre()));
        System.out.print("ID a modificar: ");
        Long id = leerLong(sc);
        if (id == null) { System.out.println("ID invalido."); return; }
        Optional<Categoria> opt = categoriaRepo.buscarPorId(id);
        if (opt.isEmpty() || opt.get().isEliminado()) { System.out.println("Error: categoria no encontrada."); return; }
        Categoria cat = opt.get();
        System.out.println("  Nombre actual: " + cat.getNombre());
        System.out.println("  Descripcion actual: " + cat.getDescripcion());
        System.out.print("Nuevo nombre (Enter=mantener): ");
        String n = sc.nextLine().trim();
        if (!n.isEmpty()) cat.setNombre(n);
        System.out.print("Nueva descripcion (Enter=mantener): ");
        String d = sc.nextLine().trim();
        if (!d.isEmpty()) cat.setDescripcion(d);
        categoriaRepo.guardar(cat);
        System.out.println("Categoria ID " + cat.getId() + " modificada.");
    }

    private static void bajaCategoria(Scanner sc) {
        System.out.println("\n>> BAJA LOGICA DE CATEGORIA");
        System.out.print("ID: ");
        Long id = leerLong(sc);
        if (id == null) { System.out.println("ID invalido."); return; }
        Optional<Categoria> opt = categoriaRepo.buscarPorId(id);
        if (opt.isEmpty()) { System.out.println("Error: no existe."); return; }
        if (opt.get().isEliminado()) { System.out.println("Error: ya esta dada de baja."); return; }
        String nombre = opt.get().getNombre();
        if (categoriaRepo.eliminarLogico(id))
            System.out.println("Categoria '" + nombre + "' dada de baja.");
    }

    private static void listarCategorias() {
        System.out.println("\n>> CATEGORIAS ACTIVAS");
        List<Categoria> lista = categoriaRepo.listarActivos();
        if (lista.isEmpty()) { System.out.println("No hay categorias activas."); return; }
        System.out.printf("%-5s %-20s %-30s%n", "ID", "Nombre", "Descripcion");
        System.out.println("-".repeat(58));
        lista.forEach(c -> System.out.printf("%-5d %-20s %-30s%n",
                c.getId(), c.getNombre(), c.getDescripcion() != null ? c.getDescripcion() : ""));
    }

    // ====================================================================
    //  PRODUCTOS
    // ====================================================================
    private static void menuProductos(Scanner sc) {
        int op;
        do {
            System.out.println("\n--- PRODUCTOS ---");
            System.out.println("  1. Alta  2. Modificar  3. Baja logica  4. Listado  0. Volver");
            System.out.print("Seleccione: ");
            op = leerInt(sc);
            switch (op) {
                case 1 -> altaProducto(sc);
                case 2 -> modificarProducto(sc);
                case 3 -> bajaProducto(sc);
                case 4 -> listarProductos();
                case 0 -> {}
                default -> System.out.println("Opcion no valida.");
            }
        } while (op != 0);
    }

    private static void altaProducto(Scanner sc) {
        System.out.println("\n>> ALTA DE PRODUCTO");
        List<Categoria> cats = categoriaRepo.listarActivos();
        if (cats.isEmpty()) { System.out.println("No hay categorias activas. Cree una primero."); return; }
        System.out.println("Categorias:");
        cats.forEach(c -> System.out.println("  " + c.getId() + " - " + c.getNombre()));
        System.out.print("ID de categoria: ");
        Long catId = leerLong(sc);
        if (catId == null) { System.out.println("ID invalido."); return; }
        Optional<Categoria> catOpt = categoriaRepo.buscarPorId(catId);
        if (catOpt.isEmpty() || catOpt.get().isEliminado()) { System.out.println("Categoria invalida."); return; }

        System.out.print("Nombre: ");
        String nombre = sc.nextLine().trim();
        if (nombre.isEmpty()) { System.out.println("Error: nombre obligatorio."); return; }
        System.out.print("Descripcion: ");
        String desc = sc.nextLine().trim();
        System.out.print("Precio: ");
        Double precio = leerDouble(sc);
        if (precio == null || precio <= 0) { System.out.println("Error: precio debe ser mayor a 0."); return; }
        System.out.print("Stock: ");
        Integer stock = leerIntObj(sc);
        if (stock == null || stock < 0) { System.out.println("Error: stock debe ser >= 0."); return; }
        System.out.print("Imagen (URL o nombre, Enter=omitir): ");
        String imagen = sc.nextLine().trim();
        System.out.print("Disponible (S/N, default S): ");
        String dispStr = sc.nextLine().trim().toUpperCase();
        boolean disponible = !dispStr.equals("N");

        EntityManager em = JPAUtil.getEntityManagerFactory().createEntityManager();
        try {
            em.getTransaction().begin();
            Producto prod = Producto.builder().nombre(nombre).precio(precio).descripcion(desc)
                    .stock(stock).imagen(imagen.isEmpty() ? null : imagen).disponible(disponible).build();
            em.persist(prod);
            Categoria cat = em.find(Categoria.class, catId);
            cat.getProductos().add(prod);
            em.getTransaction().commit();
            System.out.println("Producto creado con ID: " + prod.getId() + " - Categoria: " + cat.getNombre());
        } catch (Exception e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            System.out.println("Error: " + e.getMessage());
        } finally { em.close(); }
    }

    private static void modificarProducto(Scanner sc) {
        System.out.println("\n>> MODIFICAR PRODUCTO");
        List<Producto> lista = productoRepo.listarActivos();
        if (lista.isEmpty()) { System.out.println("No hay productos activos."); return; }
        lista.forEach(p -> System.out.printf("  ID:%d | %s | $%.2f | Stock:%d%n",
                p.getId(), p.getNombre(), p.getPrecio(), p.getStock()));
        System.out.print("ID a modificar: ");
        Long id = leerLong(sc);
        if (id == null) { System.out.println("ID invalido."); return; }
        Optional<Producto> opt = productoRepo.buscarPorId(id);
        if (opt.isEmpty() || opt.get().isEliminado()) { System.out.println("Error: no encontrado."); return; }
        Producto p = opt.get();
        System.out.println("  Nombre: " + p.getNombre() + " | Precio: $" + p.getPrecio() + " | Stock: " + p.getStock());
        System.out.print("Nuevo nombre (Enter=mantener): ");
        String n = sc.nextLine().trim();
        if (!n.isEmpty()) p.setNombre(n);
        System.out.print("Nuevo precio (Enter=mantener): ");
        String ps = sc.nextLine().trim();
        if (!ps.isEmpty()) { try { double np = Double.parseDouble(ps); if (np <= 0) System.out.println("Precio invalido, se mantiene."); else p.setPrecio(np); } catch (NumberFormatException e) { System.out.println("Formato invalido, se mantiene."); } }
        System.out.print("Nuevo stock (Enter=mantener): ");
        String ss = sc.nextLine().trim();
        if (!ss.isEmpty()) { try { int ns = Integer.parseInt(ss); if (ns < 0) System.out.println("Stock invalido, se mantiene."); else p.setStock(ns); } catch (NumberFormatException e) { System.out.println("Formato invalido, se mantiene."); } }
        productoRepo.guardar(p);
        System.out.println("Producto ID " + p.getId() + " modificado.");
    }

    private static void bajaProducto(Scanner sc) {
        System.out.println("\n>> BAJA LOGICA DE PRODUCTO");
        System.out.print("ID: ");
        Long id = leerLong(sc);
        if (id == null) { System.out.println("ID invalido."); return; }
        Optional<Producto> opt = productoRepo.buscarPorId(id);
        if (opt.isEmpty()) { System.out.println("Error: no existe."); return; }
        if (opt.get().isEliminado()) { System.out.println("Error: ya dado de baja."); return; }
        String nombre = opt.get().getNombre();
        if (productoRepo.eliminarLogico(id))
            System.out.println("Producto '" + nombre + "' dado de baja.");
    }

    private static void listarProductos() {
        System.out.println("\n>> PRODUCTOS ACTIVOS");
        List<Producto> lista = productoRepo.listarActivos();
        if (lista.isEmpty()) { System.out.println("No hay productos activos."); return; }
        Map<Long, String> catMap = obtenerMapaProductoCategoria();
        System.out.printf("%-5s %-22s %-10s %-7s %-12s %-15s%n", "ID", "Nombre", "Precio", "Stock", "Disponible", "Categoria");
        System.out.println("-".repeat(75));
        lista.forEach(p -> System.out.printf("%-5d %-22s $%-9.2f %-7d %-12s %-15s%n",
                p.getId(), p.getNombre(), p.getPrecio(), p.getStock(),
                Boolean.TRUE.equals(p.getDisponible()) ? "Si" : "No",
                catMap.getOrDefault(p.getId(), "Sin cat.")));
    }

    // ====================================================================
    //  USUARIOS
    // ====================================================================
    private static void menuUsuarios(Scanner sc) {
        int op;
        do {
            System.out.println("\n--- USUARIOS ---");
            System.out.println("  1. Alta  2. Modificar  3. Baja logica  4. Listado  5. Buscar por mail  0. Volver");
            System.out.print("Seleccione: ");
            op = leerInt(sc);
            switch (op) {
                case 1 -> altaUsuario(sc);
                case 2 -> modificarUsuario(sc);
                case 3 -> bajaUsuario(sc);
                case 4 -> listarUsuarios();
                case 5 -> buscarUsuarioPorMail(sc);
                case 0 -> {}
                default -> System.out.println("Opcion no valida.");
            }
        } while (op != 0);
    }

    private static void altaUsuario(Scanner sc) {
        System.out.println("\n>> ALTA DE USUARIO");
        System.out.print("Nombre: ");
        String nombre = sc.nextLine().trim();
        if (nombre.isEmpty()) { System.out.println("Error: nombre obligatorio."); return; }
        System.out.print("Apellido: ");
        String apellido = sc.nextLine().trim();
        if (apellido.isEmpty()) { System.out.println("Error: apellido obligatorio."); return; }
        System.out.print("Mail: ");
        String mail = sc.nextLine().trim();
        if (mail.isEmpty()) { System.out.println("Error: mail obligatorio."); return; }
        if (usuarioRepo.buscarPorMail(mail).isPresent()) {
            System.out.println("Error: ya existe un usuario con ese mail."); return;
        }
        System.out.print("Celular (Enter=omitir): ");
        String celular = sc.nextLine().trim();
        System.out.print("Contrasena: ");
        String pass = sc.nextLine().trim();
        if (pass.isEmpty()) { System.out.println("Error: contrasena obligatoria."); return; }
        System.out.print("Rol (1=ADMIN, 2=USUARIO): ");
        int rolOp = leerInt(sc);
        Rol rol = (rolOp == 1) ? Rol.ADMIN : Rol.USUARIO;

        Usuario u = Usuario.builder().nombre(nombre).apellido(apellido).mail(mail)
                .celular(celular.isEmpty() ? null : celular).contrasena(pass).rol(rol).build();
        u = usuarioRepo.guardar(u);
        System.out.println("Usuario creado con ID: " + u.getId());
    }

    private static void modificarUsuario(Scanner sc) {
        System.out.println("\n>> MODIFICAR USUARIO");
        List<Usuario> lista = usuarioRepo.listarActivos();
        if (lista.isEmpty()) { System.out.println("No hay usuarios activos."); return; }
        lista.forEach(u -> System.out.printf("  ID:%d | %s %s | %s | %s%n",
                u.getId(), u.getNombre(), u.getApellido(), u.getMail(), u.getRol()));
        System.out.print("ID a modificar: ");
        Long id = leerLong(sc);
        if (id == null) { System.out.println("ID invalido."); return; }
        Optional<Usuario> opt = usuarioRepo.buscarPorId(id);
        if (opt.isEmpty() || opt.get().isEliminado()) { System.out.println("Error: no encontrado."); return; }
        Usuario u = opt.get();
        System.out.println("  Nombre: " + u.getNombre() + " | Apellido: " + u.getApellido());
        System.out.println("  Mail: " + u.getMail() + " | Celular: " + u.getCelular());

        System.out.print("Nuevo nombre (Enter=mantener): ");
        String s = sc.nextLine().trim(); if (!s.isEmpty()) u.setNombre(s);
        System.out.print("Nuevo apellido (Enter=mantener): ");
        s = sc.nextLine().trim(); if (!s.isEmpty()) u.setApellido(s);
        System.out.print("Nuevo mail (Enter=mantener): ");
        s = sc.nextLine().trim();
        if (!s.isEmpty()) {
            Optional<Usuario> existente = usuarioRepo.buscarPorMail(s);
            if (existente.isPresent() && !existente.get().getId().equals(u.getId())) {
                System.out.println("Error: mail en uso por otro usuario.");
            } else { u.setMail(s); }
        }
        System.out.print("Nuevo celular (Enter=mantener): ");
        s = sc.nextLine().trim(); if (!s.isEmpty()) u.setCelular(s);
        System.out.print("Nueva contrasena (Enter=mantener): ");
        s = sc.nextLine().trim(); if (!s.isEmpty()) u.setContrasena(s);
        usuarioRepo.guardar(u);
        System.out.println("Usuario ID " + u.getId() + " modificado.");
    }

    private static void bajaUsuario(Scanner sc) {
        System.out.println("\n>> BAJA LOGICA DE USUARIO");
        System.out.print("ID: ");
        Long id = leerLong(sc);
        if (id == null) { System.out.println("ID invalido."); return; }
        Optional<Usuario> opt = usuarioRepo.buscarPorId(id);
        if (opt.isEmpty()) { System.out.println("Error: no existe."); return; }
        if (opt.get().isEliminado()) { System.out.println("Error: ya dado de baja."); return; }
        String nombre = opt.get().getNombre() + " " + opt.get().getApellido();
        if (usuarioRepo.eliminarLogico(id))
            System.out.println("Usuario '" + nombre + "' dado de baja.");
    }

    private static void listarUsuarios() {
        System.out.println("\n>> USUARIOS ACTIVOS");
        List<Usuario> lista = usuarioRepo.listarActivos();
        if (lista.isEmpty()) { System.out.println("No hay usuarios activos."); return; }
        System.out.printf("%-5s %-25s %-25s %-10s%n", "ID", "Nombre completo", "Mail", "Rol");
        System.out.println("-".repeat(68));
        lista.forEach(u -> System.out.printf("%-5d %-25s %-25s %-10s%n",
                u.getId(), u.getNombre() + " " + u.getApellido(), u.getMail(), u.getRol()));
    }

    private static void buscarUsuarioPorMail(Scanner sc) {
        System.out.println("\n>> BUSCAR USUARIO POR MAIL");
        System.out.print("Mail: ");
        String mail = sc.nextLine().trim();
        Optional<Usuario> opt = usuarioRepo.buscarPorMail(mail);
        if (opt.isEmpty()) { System.out.println("No existe usuario activo con ese mail."); return; }
        Usuario u = opt.get();
        System.out.println("  ID: " + u.getId());
        System.out.println("  Nombre: " + u.getNombre() + " " + u.getApellido());
        System.out.println("  Mail: " + u.getMail());
        System.out.println("  Celular: " + (u.getCelular() != null ? u.getCelular() : "-"));
        System.out.println("  Rol: " + u.getRol());
    }

    // ====================================================================
    //  PEDIDOS
    // ====================================================================
    private static void menuPedidos(Scanner sc) {
        int op;
        do {
            System.out.println("\n--- PEDIDOS ---");
            System.out.println("  1. Alta de pedido");
            System.out.println("  2. Cambiar estado");
            System.out.println("  3. Baja logica");
            System.out.println("  4. Listado");
            System.out.println("  5. Pedidos por usuario");
            System.out.println("  6. Pedidos por estado");
            System.out.println("  0. Volver");
            System.out.print("Seleccione: ");
            op = leerInt(sc);
            switch (op) {
                case 1 -> altaPedido(sc);
                case 2 -> cambiarEstadoPedido(sc);
                case 3 -> bajaPedido(sc);
                case 4 -> listarPedidos();
                case 5 -> pedidosPorUsuario(sc);
                case 6 -> pedidosPorEstado(sc);
                case 0 -> {}
                default -> System.out.println("Opcion no valida.");
            }
        } while (op != 0);
    }

    /**
     * HU-16: Alta de pedido completa con transaccion atomica.
     * Selecciona usuario, forma de pago, agrega productos en ciclo,
     * valida stock/disponibilidad, reduce inventario y persiste todo en una sola transaccion.
     */
    private static void altaPedido(Scanner sc) {
        System.out.println("\n>> ALTA DE PEDIDO");

        // 1. Seleccionar usuario
        List<Usuario> usuarios = usuarioRepo.listarActivos();
        if (usuarios.isEmpty()) { System.out.println("No hay usuarios activos. Cree uno primero."); return; }
        System.out.println("Usuarios:");
        usuarios.forEach(u -> System.out.printf("  %d - %s %s (%s)%n",
                u.getId(), u.getNombre(), u.getApellido(), u.getMail()));
        System.out.print("ID de usuario: ");
        Long userId = leerLong(sc);
        if (userId == null) { System.out.println("ID invalido."); return; }
        boolean userValido = usuarios.stream().anyMatch(u -> u.getId().equals(userId));
        if (!userValido) { System.out.println("Usuario no encontrado entre los activos."); return; }

        // 2. Forma de pago
        System.out.println("Forma de pago: 1=TARJETA, 2=TRANSFERENCIA, 3=EFECTIVO");
        System.out.print("Seleccione: ");
        int fpOp = leerInt(sc);
        FormaPago formaPago = switch (fpOp) {
            case 1 -> FormaPago.TARJETA;
            case 2 -> FormaPago.TRANSFERENCIA;
            case 3 -> FormaPago.EFECTIVO;
            default -> null;
        };
        if (formaPago == null) { System.out.println("Forma de pago invalida."); return; }

        // 3. Agregar productos (lista temporal: pares de productoId + cantidad)
        List<long[]> itemsTemp = new ArrayList<>(); // {productoId, cantidad}
        boolean agregar = true;
        while (agregar) {
            List<Producto> prods = productoRepo.listarActivos();
            if (prods.isEmpty()) { System.out.println("No hay productos activos."); break; }
            System.out.println("\nProductos disponibles:");
            System.out.printf("  %-5s %-22s %-10s %-7s%n", "ID", "Nombre", "Precio", "Stock");
            prods.stream()
                    .filter(p -> Boolean.TRUE.equals(p.getDisponible()) && p.getStock() > 0)
                    .forEach(p -> System.out.printf("  %-5d %-22s $%-9.2f %-7d%n",
                            p.getId(), p.getNombre(), p.getPrecio(), p.getStock()));

            System.out.print("ID del producto: ");
            Long prodId = leerLong(sc);
            if (prodId == null) { System.out.println("ID invalido."); continue; }
            Optional<Producto> prodOpt = productoRepo.buscarPorId(prodId);
            if (prodOpt.isEmpty() || prodOpt.get().isEliminado()) {
                System.out.println("Producto no encontrado."); continue;
            }
            Producto prod = prodOpt.get();
            if (!Boolean.TRUE.equals(prod.getDisponible())) {
                System.out.println("Producto no disponible."); continue;
            }
            System.out.print("Cantidad: ");
            Integer cant = leerIntObj(sc);
            if (cant == null || cant <= 0) { System.out.println("Cantidad invalida."); continue; }
            if (cant > prod.getStock()) {
                System.out.println("Stock insuficiente. Disponible: " + prod.getStock()); continue;
            }
            itemsTemp.add(new long[]{prodId, cant});
            System.out.println("Producto agregado.");
            System.out.print("Agregar otro producto? (S/N): ");
            String resp = sc.nextLine().trim().toUpperCase();
            agregar = resp.equals("S");
        }

        if (itemsTemp.isEmpty()) { System.out.println("Pedido cancelado: sin productos."); return; }

        // 4. Transaccion atomica
        EntityManager em = JPAUtil.getEntityManagerFactory().createEntityManager();
        try {
            em.getTransaction().begin();
            Usuario usuario = em.find(Usuario.class, userId);

            Pedido pedido = Pedido.builder()
                    .fecha(LocalDate.now())
                    .estado(Estado.PENDIENTE)
                    .formaPago(formaPago)
                    .total(0.0)
                    .build();

            for (long[] item : itemsTemp) {
                Producto prod = em.find(Producto.class, item[0]);
                int cantidad = (int) item[1];
                if (prod.getStock() < cantidad) {
                    throw new RuntimeException("Stock insuficiente para " + prod.getNombre());
                }
                pedido.addDetallePedido(cantidad, prod);
                prod.setStock(prod.getStock() - cantidad);
            }

            pedido.calcularTotal();
            em.persist(pedido);
            usuario.getPedidos().add(pedido);
            em.getTransaction().commit();

            // Mostrar resumen
            System.out.println("\n>> Pedido creado exitosamente!");
            System.out.println("  ID: " + pedido.getId());
            System.out.println("  Fecha: " + pedido.getFecha());
            System.out.println("  Usuario: " + usuario.getNombre() + " " + usuario.getApellido());
            System.out.println("  Forma de pago: " + pedido.getFormaPago());
            System.out.println("  Productos:");
            pedido.getDetalles().forEach(d ->
                    System.out.printf("    - %s x%d = $%.2f%n",
                            d.getProducto().getNombre(), d.getCantidad(), d.getSubtotal()));
            System.out.printf("  TOTAL: $%.2f%n", pedido.getTotal());

        } catch (Exception e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            System.out.println("Error en alta de pedido: " + e.getMessage());
        } finally { em.close(); }
    }

    private static void cambiarEstadoPedido(Scanner sc) {
        System.out.println("\n>> CAMBIAR ESTADO DE PEDIDO");
        System.out.print("ID del pedido: ");
        Long id = leerLong(sc);
        if (id == null) { System.out.println("ID invalido."); return; }
        Optional<Pedido> opt = pedidoRepo.buscarPorId(id);
        if (opt.isEmpty() || opt.get().isEliminado()) { System.out.println("Pedido no encontrado."); return; }
        Pedido pedido = opt.get();
        System.out.println("  Estado actual: " + pedido.getEstado());
        System.out.println("  1=PENDIENTE  2=CONFIRMADO  3=TERMINADO  4=CANCELADO");
        System.out.print("Nuevo estado: ");
        int estOp = leerInt(sc);
        Estado nuevoEstado = switch (estOp) {
            case 1 -> Estado.PENDIENTE;
            case 2 -> Estado.CONFIRMADO;
            case 3 -> Estado.TERMINADO;
            case 4 -> Estado.CANCELADO;
            default -> null;
        };
        if (nuevoEstado == null) { System.out.println("Estado invalido."); return; }
        pedido.setEstado(nuevoEstado);
        pedidoRepo.guardar(pedido);
        System.out.println("Pedido ID " + id + " actualizado a " + nuevoEstado);
    }

    private static void bajaPedido(Scanner sc) {
        System.out.println("\n>> BAJA LOGICA DE PEDIDO");
        System.out.print("ID: ");
        Long id = leerLong(sc);
        if (id == null) { System.out.println("ID invalido."); return; }
        Optional<Pedido> opt = pedidoRepo.buscarPorId(id);
        if (opt.isEmpty()) { System.out.println("Error: no existe."); return; }
        if (opt.get().isEliminado()) { System.out.println("Error: ya dado de baja."); return; }
        Double total = opt.get().getTotal();
        if (pedidoRepo.eliminarLogico(id))
            System.out.printf("Pedido ID %d (total $%.2f) dado de baja.%n", id, total != null ? total : 0.0);
    }

    private static void listarPedidos() {
        System.out.println("\n>> PEDIDOS ACTIVOS");
        List<Pedido> lista = pedidoRepo.listarActivos();
        if (lista.isEmpty()) { System.out.println("No hay pedidos activos."); return; }
        Map<Long, String> userMap = obtenerMapaPedidoUsuario();
        System.out.printf("%-5s %-12s %-14s %-16s %-20s %-12s%n",
                "ID", "Fecha", "Estado", "Forma Pago", "Usuario", "Total");
        System.out.println("-".repeat(82));
        lista.forEach(p -> System.out.printf("%-5d %-12s %-14s %-16s %-20s $%-11.2f%n",
                p.getId(), p.getFecha(), p.getEstado(), p.getFormaPago(),
                userMap.getOrDefault(p.getId(), "?"), p.getTotal() != null ? p.getTotal() : 0.0));
    }

    private static void pedidosPorUsuario(Scanner sc) {
        System.out.println("\n>> PEDIDOS POR USUARIO");
        List<Usuario> usuarios = usuarioRepo.listarActivos();
        if (usuarios.isEmpty()) { System.out.println("No hay usuarios activos."); return; }
        usuarios.forEach(u -> System.out.printf("  %d - %s %s%n", u.getId(), u.getNombre(), u.getApellido()));
        System.out.print("ID de usuario: ");
        Long uid = leerLong(sc);
        if (uid == null) { System.out.println("ID invalido."); return; }
        List<Pedido> pedidos = pedidoRepo.buscarPorUsuario(uid);
        if (pedidos.isEmpty()) { System.out.println("No hay pedidos para este usuario."); return; }
        System.out.printf("%-5s %-12s %-14s %-16s %-12s%n", "ID", "Fecha", "Estado", "Forma Pago", "Total");
        System.out.println("-".repeat(62));
        pedidos.forEach(p -> System.out.printf("%-5d %-12s %-14s %-16s $%-11.2f%n",
                p.getId(), p.getFecha(), p.getEstado(), p.getFormaPago(),
                p.getTotal() != null ? p.getTotal() : 0.0));
    }

    private static void pedidosPorEstado(Scanner sc) {
        System.out.println("\n>> PEDIDOS POR ESTADO");
        System.out.println("  1=PENDIENTE  2=CONFIRMADO  3=TERMINADO  4=CANCELADO");
        System.out.print("Seleccione: ");
        int op = leerInt(sc);
        Estado estado = switch (op) {
            case 1 -> Estado.PENDIENTE;
            case 2 -> Estado.CONFIRMADO;
            case 3 -> Estado.TERMINADO;
            case 4 -> Estado.CANCELADO;
            default -> null;
        };
        if (estado == null) { System.out.println("Estado invalido."); return; }
        List<Pedido> pedidos = pedidoRepo.buscarPorEstado(estado);
        if (pedidos.isEmpty()) { System.out.println("No hay pedidos con estado " + estado); return; }
        Map<Long, String> userMap = obtenerMapaPedidoUsuario();
        System.out.printf("%-5s %-12s %-20s %-12s%n", "ID", "Fecha", "Usuario", "Total");
        System.out.println("-".repeat(52));
        pedidos.forEach(p -> System.out.printf("%-5d %-12s %-20s $%-11.2f%n",
                p.getId(), p.getFecha(), userMap.getOrDefault(p.getId(), "?"),
                p.getTotal() != null ? p.getTotal() : 0.0));
    }

    // ====================================================================
    //  REPORTES
    // ====================================================================
    private static void menuReportes(Scanner sc) {
        int op;
        do {
            System.out.println("\n--- REPORTES ---");
            System.out.println("  1. Productos por categoria");
            System.out.println("  2. Pedidos por usuario");
            System.out.println("  3. Pedidos por estado");
            System.out.println("  4. Total facturado");
            System.out.println("  0. Volver");
            System.out.print("Seleccione: ");
            op = leerInt(sc);
            switch (op) {
                case 1 -> reporteProductosPorCategoria(sc);
                case 2 -> pedidosPorUsuario(sc);
                case 3 -> pedidosPorEstado(sc);
                case 4 -> totalFacturado();
                case 0 -> {}
                default -> System.out.println("Opcion no valida.");
            }
        } while (op != 0);
    }

    private static void reporteProductosPorCategoria(Scanner sc) {
        System.out.println("\n>> PRODUCTOS POR CATEGORIA");
        List<Categoria> cats = categoriaRepo.listarActivos();
        if (cats.isEmpty()) { System.out.println("No hay categorias activas."); return; }
        cats.forEach(c -> System.out.println("  " + c.getId() + " - " + c.getNombre()));
        System.out.print("ID de categoria: ");
        Long catId = leerLong(sc);
        if (catId == null) { System.out.println("ID invalido."); return; }
        Optional<Categoria> catOpt = categoriaRepo.buscarPorId(catId);
        if (catOpt.isEmpty() || catOpt.get().isEliminado()) { System.out.println("Categoria invalida."); return; }
        List<Producto> productos = productoRepo.buscarPorCategoria(catId);
        if (productos.isEmpty()) {
            System.out.println("No hay productos activos en '" + catOpt.get().getNombre() + "'.");
            return;
        }
        System.out.println("Productos en '" + catOpt.get().getNombre() + "':");
        System.out.printf("  %-5s %-22s %-10s %-7s%n", "ID", "Nombre", "Precio", "Stock");
        System.out.println("  " + "-".repeat(48));
        productos.forEach(p -> System.out.printf("  %-5d %-22s $%-9.2f %-7d%n",
                p.getId(), p.getNombre(), p.getPrecio(), p.getStock()));
    }

    private static void totalFacturado() {
        System.out.println("\n>> TOTAL FACTURADO");
        List<Pedido> terminados = pedidoRepo.buscarPorEstado(Estado.TERMINADO);
        double total = terminados.stream()
                .mapToDouble(p -> p.getTotal() != null ? p.getTotal() : 0.0)
                .sum();
        System.out.println("Total facturado: " + String.format(Locale.US, "$%.2f", total));
    }

    // ====================================================================
    //  HELPERS
    // ====================================================================

    /** Mapa productoId -> nombre de su categoria */
    private static Map<Long, String> obtenerMapaProductoCategoria() {
        EntityManager em = JPAUtil.getEntityManagerFactory().createEntityManager();
        try {
            @SuppressWarnings("unchecked")
            List<Object[]> rows = em.createQuery(
                    "SELECT p.id, c.nombre FROM Categoria c JOIN c.productos p").getResultList();
            Map<Long, String> map = new HashMap<>();
            rows.forEach(r -> map.put((Long) r[0], (String) r[1]));
            return map;
        } finally { em.close(); }
    }

    /** Mapa pedidoId -> nombre completo del usuario */
    private static Map<Long, String> obtenerMapaPedidoUsuario() {
        EntityManager em = JPAUtil.getEntityManagerFactory().createEntityManager();
        try {
            @SuppressWarnings("unchecked")
            List<Object[]> rows = em.createQuery(
                    "SELECT p.id, u.nombre, u.apellido FROM Usuario u JOIN u.pedidos p").getResultList();
            Map<Long, String> map = new HashMap<>();
            rows.forEach(r -> map.put((Long) r[0], r[1] + " " + r[2]));
            return map;
        } finally { em.close(); }
    }

    private static int leerInt(Scanner sc) {
        try { return Integer.parseInt(sc.nextLine().trim()); }
        catch (NumberFormatException e) { return -1; }
    }

    private static Integer leerIntObj(Scanner sc) {
        try { return Integer.parseInt(sc.nextLine().trim()); }
        catch (NumberFormatException e) { return null; }
    }

    private static Long leerLong(Scanner sc) {
        try { return Long.parseLong(sc.nextLine().trim()); }
        catch (NumberFormatException e) { return null; }
    }

    private static Double leerDouble(Scanner sc) {
        try { return Double.parseDouble(sc.nextLine().trim()); }
        catch (NumberFormatException e) { return null; }
    }
}
