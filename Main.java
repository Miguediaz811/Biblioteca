import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

class Libro {
    private String titulo;
    private String autor;
    private Integer codigo;
    private boolean disponible;

    public Libro(String titulo, String autor, Integer codigo) {
        this.titulo = titulo;
        this.autor = autor;
        this.codigo = codigo;
        this.disponible = true;
    }

    public void mostrarDatos() {
        System.out.println("[" + codigo + "] " + titulo + " - " + autor +
                           (disponible ? " (Disponible)" : " (Prestado)"));
    }

    public void marcarPrestado() { this.disponible = false; }
    public void marcarDisponible() { this.disponible = true; }
    public Integer getCodigo() { return codigo; }
    public boolean isDisponible() { return disponible; }
    public String getTitulo() { return titulo; }
}

class Usuario {
    private String nombre;
    private Integer idUsuario;
    private List<Libro> librosPrestados;

    public Usuario(String nombre, Integer idUsuario) {
        this.nombre = nombre;
        this.idUsuario = idUsuario;
        this.librosPrestados = new ArrayList<>();
    }

    public boolean prestarLibro(Libro libro) {
        if (librosPrestados.size() < 3) {
            librosPrestados.add(libro);
            return true;
        }
        return false;
    }

    public void devolverLibro(Libro libro) {
        librosPrestados.remove(libro);
    }

    public Integer getIdUsuario() { return idUsuario; }
    public String getNombre() { return nombre; }

    public void mostrarDatos() {
        System.out.println("Usuario: " + nombre + " | ID: " + idUsuario);
        System.out.println("Libros prestados:");
        if (librosPrestados.isEmpty()) {
            System.out.println(" - Ninguno");
        } else {
            for (Libro l : librosPrestados) {
                System.out.println(" - " + l.getTitulo());
            }
        }
    }
}

class Prestamo {
    private Libro libro;
    private Usuario usuario;
    private LocalDate fechaInicio;
    private LocalDate fechaLimite;
    private LocalDate fechaEntrega;
    private int multa;

    public Prestamo(Libro libro, Usuario usuario, int diasPrestamo) {
        this.libro = libro;
        this.usuario = usuario;
        this.fechaInicio = LocalDate.now();
        this.fechaLimite = fechaInicio.plusDays(diasPrestamo);
        this.fechaEntrega = null;
        this.multa = 0;
    }

    public void devolver() {
        this.fechaEntrega = LocalDate.now();
        if (fechaEntrega.isAfter(fechaLimite)) {
            long diasRetraso = ChronoUnit.DAYS.between(fechaLimite, fechaEntrega);
            multa = (int) diasRetraso * 500; // multa fija $500 por día
        }
        libro.marcarDisponible();
        usuario.devolverLibro(libro);
    }

    public int getMulta() { return multa; }
    public LocalDate getFechaLimite() { return fechaLimite; }
    public Libro getLibro() { return libro; }
    public Usuario getUsuario() { return usuario; }

    public void mostrarDatos() {
        System.out.println("Préstamo -> Usuario: " + usuario.getNombre() +
                           " | Libro: " + libro.getTitulo() +
                           " | Inicio: " + fechaInicio +
                           " | Límite: " + fechaLimite +
                           " | Devolución: " + (fechaEntrega == null ? "Pendiente" : fechaEntrega) +
                           (multa > 0 ? " | Multa: $" + multa : ""));
    }
}

class Biblioteca {
    private List<Libro> listaLibros;
    private List<Usuario> listaUsuarios;
    private List<Prestamo> historial;

    public Biblioteca() {
        listaLibros = new ArrayList<>();
        listaUsuarios = new ArrayList<>();
        historial = new ArrayList<>();
    }

    public void agregarLibro(Libro libro) { listaLibros.add(libro); }
    public void registrarUsuario(Usuario usuario) { listaUsuarios.add(usuario); }

    public Libro buscarLibro(Integer codigo) {
        for (Libro libro : listaLibros) {
            if (libro.getCodigo().equals(codigo)) return libro;
        }
        return null;
    }

    public Usuario buscarUsuario(Integer idUsuario) {
        for (Usuario usuario : listaUsuarios) {
            if (usuario.getIdUsuario().equals(idUsuario)) return usuario;
        }
        return null;
    }

    public void prestarLibro(Integer codigoLibro, Integer idUsuario, int diasPrestamo) {
        Libro libro = buscarLibro(codigoLibro);
        Usuario usuario = buscarUsuario(idUsuario);

        if (libro == null || usuario == null) {
            System.out.println("Libro o usuario no encontrado");
            return;
        }
        if (!libro.isDisponible()) {
            System.out.println("El libro ya está prestado");
            return;
        }
        if (usuario.prestarLibro(libro)) {
            libro.marcarPrestado();
            Prestamo prestamo = new Prestamo(libro, usuario, diasPrestamo);
            historial.add(prestamo);
            System.out.println("Préstamo realizado. Fecha límite: " + prestamo.getFechaLimite());
        } else {
            System.out.println("El usuario ya tiene 3 libros prestados");
        }
    }

    public void devolverLibro(Integer codigoLibro, Integer idUsuario) {
        Usuario usuario = buscarUsuario(idUsuario);
        if (usuario == null) {
            System.out.println("Usuario no encontrado");
            return;
        }

        for (Prestamo prestamo : historial) {
            if (prestamo.getLibro().getCodigo().equals(codigoLibro) &&
                prestamo.getUsuario().getIdUsuario().equals(idUsuario) &&
                !prestamo.getLibro().isDisponible()) {

                prestamo.devolver();
                System.out.println("Libro devuelto correctamente");
                if (prestamo.getMulta() > 0) {
                    System.out.println("Multa: $" + prestamo.getMulta());
                }
                return;
            }
        }
        System.out.println("No se encontró el préstamo");
    }

    public void mostrarLibros() {
        for (Libro libro : listaLibros) libro.mostrarDatos();
    }

    public void mostrarUsuarios() {
        for (Usuario usuario : listaUsuarios) usuario.mostrarDatos();
    }

    public void mostrarHistorialPrestamos() {
        if (historial.isEmpty()) {
            System.out.println("No hay préstamos registrados.");
        } else {
            for (Prestamo prestamo : historial) {
                prestamo.mostrarDatos();
            }
        }
    }
}

public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        Biblioteca biblioteca = new Biblioteca();

        // Ejemplos iniciales
        biblioteca.agregarLibro(new Libro("Satanas", "Mario Mendoza", 1));
        biblioteca.agregarLibro(new Libro("Cien Años de Soledad", "Gabriel García Márquez", 2));

        biblioteca.registrarUsuario(new Usuario("Andrés", 1));
        biblioteca.registrarUsuario(new Usuario("María", 2));

        int opcion;
        do {
            System.out.println("\n=== MENÚ BIBLIOTECA ===");
            System.out.println("1. Mostrar libros");
            System.out.println("2. Registrar usuario");
            System.out.println("3. Prestar libro");
            System.out.println("4. Devolver libro");
            System.out.println("5. Mostrar usuarios");
            System.out.println("6. Agregar libro");
            System.out.println("7. Mostrar historial de préstamos");
            System.out.println("0. Salir");
            System.out.print("Opción: ");
            opcion = sc.nextInt();
            sc.nextLine();

            switch (opcion) {
                case 1:
                    biblioteca.mostrarLibros();
                    break;
                case 2:
                    System.out.print("Nombre del usuario: ");
                    String nombre = sc.nextLine();
                    System.out.print("ID del usuario: ");
                    int id = sc.nextInt();
                    sc.nextLine();
                    biblioteca.registrarUsuario(new Usuario(nombre, id));
                    System.out.println("Usuario registrado");
                    break;
                case 3:
                    System.out.print("Código del libro: ");
                    int codigoLibro = sc.nextInt();
                    System.out.print("ID del usuario: ");
                    int idUser = sc.nextInt();
                    System.out.print("Días de préstamo: ");
                    int diasPrestamo = sc.nextInt();
                    sc.nextLine();
                    biblioteca.prestarLibro(codigoLibro, idUser, diasPrestamo);
                    break;
                case 4:
                    System.out.print("Código del libro: ");
                    int codigoDev = sc.nextInt();
                    System.out.print("ID del usuario: ");
                    int idDev = sc.nextInt();
                    sc.nextLine();
                    biblioteca.devolverLibro(codigoDev, idDev);
                    break;
                case 5:
                    biblioteca.mostrarUsuarios();
                    break;
                case 6:
                    System.out.print("Título del libro: ");
                    String titulo = sc.nextLine();
                    System.out.print("Autor del libro: ");
                    String autor = sc.nextLine();
                    System.out.print("Código del libro: ");
                    int codigo = sc.nextInt();
                    sc.nextLine();
                    biblioteca.agregarLibro(new Libro(titulo, autor, codigo));
                    System.out.println("Libro agregado correctamente");
                    break;
                case 7:
                    biblioteca.mostrarHistorialPrestamos();
                    break;
            }
        } while (opcion != 0);

        sc.close();
    }
}

