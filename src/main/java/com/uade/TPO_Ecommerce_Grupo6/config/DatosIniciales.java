package com.uade.TPO_Ecommerce_Grupo6.config;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.uade.TPO_Ecommerce_Grupo6.model.entity.Categoria;
import com.uade.TPO_Ecommerce_Grupo6.model.entity.ImagenProducto;
import com.uade.TPO_Ecommerce_Grupo6.model.entity.Producto;
import com.uade.TPO_Ecommerce_Grupo6.model.entity.RolUsuario;
import com.uade.TPO_Ecommerce_Grupo6.model.entity.Usuario;
import com.uade.TPO_Ecommerce_Grupo6.repository.CategoriaRepository;
import com.uade.TPO_Ecommerce_Grupo6.repository.ProductoRepository;
import com.uade.TPO_Ecommerce_Grupo6.repository.UsuarioRepository;

/**
 * Carga datos de prueba al arrancar la aplicacion.
 *
 * H2 vive en memoria y se borra en cada arranque, asi que sin esto habria que
 * registrar usuarios y publicar productos a mano cada vez. Spring ejecuta el
 * metodo run() de todo CommandLineRunner apenas termina de levantar el contexto.
 *
 * Solo carga si la base esta vacia: si ya hay usuarios (por ejemplo, con MySQL
 * que no se borra), no duplica nada.
 *
 * Las categorias y productos son los de front-ecommerce/public/data, y se
 * insertan en orden de id para que los ids generados coincidan con los del front.
 */
@Component
public class DatosIniciales implements CommandLineRunner {

    private static final String PASSWORD_DEMO = "Demo1234";

    private final UsuarioRepository usuarioRepository;
    private final CategoriaRepository categoriaRepository;
    private final ProductoRepository productoRepository;
    private final PasswordEncoder passwordEncoder;

    public DatosIniciales(UsuarioRepository usuarioRepository,
                          CategoriaRepository categoriaRepository,
                          ProductoRepository productoRepository,
                          PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.categoriaRepository = categoriaRepository;
        this.productoRepository = productoRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (usuarioRepository.count() > 0
                || categoriaRepository.count() > 0
                || productoRepository.count() > 0) {
            return;
        }

        Usuario vendedor = crearUsuario("vendedor", "vendedor@demo.com", "Demo", "Vendedor", RolUsuario.VENDEDOR);
        crearUsuario("cliente", "cliente@demo.com", "Demo", "Cliente", RolUsuario.CLIENTE);

        // Ids 1 a 4, igual que categorias.json
        Map<String, Categoria> categorias = new HashMap<>();
        categorias.put("Celulares", crearCategoria("Celulares", "Telefonia movil y accesorios"));
        categorias.put("Notebooks", crearCategoria("Notebooks", "Computadoras portatiles"));
        categorias.put("Audio", crearCategoria("Audio", "Auriculares y parlantes"));
        categorias.put("Gaming", crearCategoria("Gaming", "Consolas y perifericos"));

        // Ids 1 a 8, igual que productos.json (ese archivo viene ordenado por
        // nombre, asi que aca se insertan ordenados por id).
        crearProducto("Samsung Galaxy A34 128GB",
                "Pantalla Super AMOLED de 6.6 pulgadas, 8GB de RAM y 128GB de almacenamiento. Camara principal de 48MP con estabilizador optico.",
                "459999.00", 12, LocalDateTime.of(2026, 9, 14, 10, 30), categorias.get("Celulares"), vendedor,
                "/img/celulares.svg", "/img/celulares-2.svg");
        crearProducto("Motorola Moto G84 256GB",
                "Pantalla pOLED de 6.5 pulgadas, 12GB de RAM y 256GB de almacenamiento. Bateria de 5000mAh con carga rapida.",
                "389999.00", 7, LocalDateTime.of(2026, 9, 12, 15, 0), categorias.get("Celulares"), vendedor,
                "/img/celulares.svg");
        crearProducto("iPhone 13 128GB",
                "Chip A15 Bionic, pantalla Super Retina XDR de 6.1 pulgadas y sistema de camara dual de 12MP con modo noche.",
                "1249999.00", 3, LocalDateTime.of(2026, 9, 3, 16, 45), categorias.get("Celulares"), vendedor,
                "/img/celulares.svg", "/img/celulares-2.svg");
        crearProducto("Lenovo IdeaPad Slim 3",
                "Notebook de 15.6 pulgadas Full HD, procesador Ryzen 5, 8GB de RAM y SSD de 512GB.",
                "899999.00", 5, LocalDateTime.of(2026, 9, 10, 12, 0), categorias.get("Notebooks"), vendedor,
                "/img/notebooks.svg");
        crearProducto("MacBook Air M2 256GB",
                "Chip Apple M2, pantalla Liquid Retina de 13.6 pulgadas, 8GB de memoria unificada y hasta 18 horas de bateria.",
                "2399999.00", 2, LocalDateTime.of(2026, 9, 5, 9, 30), categorias.get("Notebooks"), vendedor,
                "/img/notebooks.svg");
        crearProducto("Sony WH-1000XM4",
                "Auriculares inalambricos con cancelacion de ruido adaptativa, 30 horas de bateria y carga rapida.",
                "529999.00", 9, LocalDateTime.of(2026, 9, 20, 9, 15), categorias.get("Audio"), vendedor,
                "/img/audio.svg");
        crearProducto("JBL Flip 6",
                "Parlante bluetooth portatil, resistente al agua y al polvo (IP67), con 12 horas de reproduccion.",
                "189999.00", 15, LocalDateTime.of(2026, 9, 18, 18, 0), categorias.get("Audio"), vendedor,
                "/img/audio.svg");
        crearProducto("Teclado Logitech G413",
                "Teclado mecanico retroiluminado con switches tactiles y marco de aluminio. Sin stock por el momento.",
                "149999.00", 0, LocalDateTime.of(2026, 9, 8, 11, 0), categorias.get("Gaming"), vendedor);
    }

    private Usuario crearUsuario(String username, String email, String nombre, String apellido, RolUsuario rol) {
        Usuario usuario = Usuario.builder()
                .username(username)
                .email(email)
                // Igual que en el registro: nunca se guarda en texto plano.
                .password(passwordEncoder.encode(PASSWORD_DEMO))
                .nombre(nombre)
                .apellido(apellido)
                .fechaRegistro(LocalDateTime.now())
                .rol(rol)
                .build();
        return usuarioRepository.save(usuario);
    }

    private Categoria crearCategoria(String nombre, String descripcion) {
        Categoria categoria = new Categoria();
        categoria.setNombre(nombre);
        categoria.setDescripcion(descripcion);
        return categoriaRepository.save(categoria);
    }

    private void crearProducto(String nombre, String descripcion, String precio, int stock,
                               LocalDateTime fechaPublicacion, Categoria categoria, Usuario vendedor,
                               String... urlsImagenes) {
        Producto producto = new Producto();
        producto.setNombre(nombre);
        producto.setDescripcion(descripcion);
        producto.setPrecio(new BigDecimal(precio));
        producto.setStock(stock);
        producto.setFechaPublicacion(fechaPublicacion);
        producto.setCategoria(categoria);
        producto.setUsuario(vendedor);

        // Las imagenes se guardan solas por el cascade = ALL de Producto.imagenes.
        for (int i = 0; i < urlsImagenes.length; i++) {
            ImagenProducto imagen = new ImagenProducto();
            imagen.setUrl(urlsImagenes[i]);
            imagen.setOrden(i + 1);
            imagen.setProducto(producto);
            producto.getImagenes().add(imagen);
        }

        productoRepository.save(producto);
    }
}
