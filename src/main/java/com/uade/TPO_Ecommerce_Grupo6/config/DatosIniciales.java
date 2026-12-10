package com.uade.TPO_Ecommerce_Grupo6.config;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.stream.IntStream;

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
 * Datos de prueba: dos usuarios, categorias y el catalogo inicial.
 *
 * H2 se borra en cada arranque; Spring ejecuta run() apenas levanta la app.
 * Solo carga si la base esta vacia, asi con MySQL no se duplica nada.
 * Las fotos estan en front-ecommerce/public/img.
 */
@Component
public class DatosIniciales implements CommandLineRunner {

    private static final String PASSWORD_DEMO = "Demo1234";

    private final UsuarioRepository usuarioRepository;
    private final CategoriaRepository categoriaRepository;
    private final ProductoRepository productoRepository;
    private final PasswordEncoder passwordEncoder;

    private Usuario vendedor;
    private int dia = 0;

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

        vendedor = crearUsuario("vendedor", "vendedor@demo.com", "Demo", "Vendedor", RolUsuario.VENDEDOR);
        crearUsuario("cliente", "cliente@demo.com", "Demo", "Cliente", RolUsuario.CLIENTE);

        Categoria celulares = crearCategoria("Celulares", "Telefonía móvil y accesorios");
        Categoria notebooks = crearCategoria("Notebooks", "Computadoras portátiles");
        Categoria audio = crearCategoria("Audio", "Auriculares y parlantes");
        Categoria gaming = crearCategoria("Gaming", "Consolas y periféricos");
        Categoria tablets = crearCategoria("Tablets", "Tablets para trabajar, estudiar y leer");
        Categoria accesorios = crearCategoria("Accesorios", "Cargadores, fundas, baterías y relojes");

        // Celulares
        crearProducto(celulares, "Samsung Galaxy A34 128GB", "459999.00", 12,
                "Pantalla Super AMOLED de 6,6 pulgadas, 8 GB de RAM y 128 GB de almacenamiento. Cámara principal de 48 MP con estabilizador óptico.",
                "/img/celulares.svg", "/img/celulares-2.svg");
        crearProducto(celulares, "Motorola Moto G84 256GB", "389999.00", 7,
                "Pantalla pOLED de 6,5 pulgadas, 12 GB de RAM y 256 GB de almacenamiento. Batería de 5000 mAh con carga rápida.",
                "/img/celulares.svg");
        crearProducto(celulares, "iPhone 13 128GB", "1249999.00", 3,
                "Chip A15 Bionic, pantalla Super Retina XDR de 6,1 pulgadas y cámara dual de 12 MP con modo noche.",
                "/img/celulares.svg", "/img/celulares-2.svg");
        crearProducto(celulares, "iPhone 13 Pro 256GB", "1699999.00", 6,
                "Pantalla ProMotion de 120 Hz, triple cámara de 12 MP con teleobjetivo y chip A15 Bionic.",
                fotos("iphone-13-pro", 3));
        crearProducto(celulares, "iPhone X 64GB", "649999.00", 4,
                "Pantalla OLED de 5,8 pulgadas, Face ID y cámara dual de 12 MP. Equipo reacondicionado.",
                fotos("iphone-x", 3));
        crearProducto(celulares, "Samsung Galaxy S10 128GB", "599999.00", 8,
                "Pantalla Dynamic AMOLED de 6,1 pulgadas, triple cámara y lector de huellas en pantalla.",
                fotos("samsung-galaxy-s10", 3));
        crearProducto(celulares, "Samsung Galaxy S8 64GB", "349999.00", 5,
                "Pantalla curva de 5,8 pulgadas, resistente al agua (IP68) y cámara de 12 MP.",
                fotos("samsung-galaxy-s8", 3));
        crearProducto(celulares, "OPPO F19 Pro+ 5G", "429999.00", 10,
                "Pantalla AMOLED de 6,4 pulgadas, 5G, cuádruple cámara de 48 MP y carga rápida de 50 W.",
                fotos("oppo-f19-pro-plus", 3));
        crearProducto(celulares, "Realme XT 128GB", "299999.00", 9,
                "Cámara principal de 64 MP, pantalla Super AMOLED de 6,4 pulgadas y batería de 4000 mAh.",
                fotos("realme-xt", 3));
        crearProducto(celulares, "Vivo X21 128GB", "279999.00", 0,
                "Lector de huellas debajo de la pantalla, cámara dual con IA y 6 GB de RAM. Sin stock por el momento.",
                fotos("vivo-x21", 3));

        // Notebooks
        crearProducto(notebooks, "Lenovo IdeaPad Slim 3", "899999.00", 5,
                "Notebook de 15,6 pulgadas Full HD, procesador Ryzen 5, 8 GB de RAM y SSD de 512 GB.",
                "/img/notebooks.svg");
        crearProducto(notebooks, "MacBook Air M2 256GB", "2399999.00", 2,
                "Chip Apple M2, pantalla Liquid Retina de 13,6 pulgadas, 8 GB de memoria unificada y hasta 18 horas de batería.",
                "/img/notebooks.svg");
        crearProducto(notebooks, "MacBook Pro 14 M1 Pro", "3899999.00", 3,
                "Pantalla Liquid Retina XDR de 14 pulgadas, chip M1 Pro, 16 GB de memoria y SSD de 512 GB.",
                fotos("apple-macbook-pro-14-inch-space-grey", 3));
        crearProducto(notebooks, "ASUS ZenBook Pro Duo", "2899999.00", 2,
                "Dos pantallas táctiles: la principal 4K OLED de 15,6 pulgadas y la ScreenPad Plus sobre el teclado.",
                fotos("asus-zenbook-pro-dual-screen-laptop", 3));
        crearProducto(notebooks, "Huawei MateBook X Pro", "1999999.00", 4,
                "Pantalla táctil 3K de 13,9 pulgadas, cuerpo de aluminio y 16 GB de RAM.",
                fotos("huawei-matebook-x-pro", 3));
        crearProducto(notebooks, "Lenovo Yoga 920", "1399999.00", 6,
                "Convertible 2 en 1 de 13,9 pulgadas con bisagra de 360 grados y lápiz activo.",
                fotos("lenovo-yoga-920", 3));
        crearProducto(notebooks, "Dell XPS 13 9300", "2199999.00", 3,
                "Pantalla InfinityEdge de 13,4 pulgadas, Intel Core i7 y SSD de 512 GB en menos de 1,3 kg.",
                fotos("new-dell-xps-13-9300-laptop", 3));

        // Audio
        crearProducto(audio, "Sony WH-1000XM4", "529999.00", 9,
                "Auriculares inalámbricos con cancelación de ruido adaptativa, 30 horas de batería y carga rápida.",
                "/img/audio.svg");
        crearProducto(audio, "JBL Flip 6", "189999.00", 15,
                "Parlante bluetooth portátil, resistente al agua y al polvo (IP67), con 12 horas de reproducción.",
                "/img/audio.svg");
        crearProducto(audio, "Apple AirPods (2ª gen)", "189999.00", 25,
                "Auriculares inalámbricos con estuche de carga, conexión automática y hasta 24 horas de uso con el estuche.",
                fotos("apple-airpods", 3));
        crearProducto(audio, "Apple AirPods Max", "999999.00", 3,
                "Auriculares over-ear con cancelación activa de ruido, audio espacial y 20 horas de batería.",
                fotos("apple-airpods-max-silver", 1));
        crearProducto(audio, "Beats Flex", "99999.00", 20,
                "Auriculares in-ear bluetooth con imanes que los pausan al juntarlos y 12 horas de batería.",
                fotos("beats-flex-wireless-earphones", 1));
        crearProducto(audio, "Apple HomePod mini", "199999.00", 8,
                "Parlante inteligente con sonido de 360 grados y asistente de voz.",
                fotos("apple-homepod-mini-cosmic-grey", 1));
        crearProducto(audio, "Amazon Echo Plus", "149999.00", 7,
                "Parlante inteligente con Alexa y hub para controlar dispositivos del hogar.",
                fotos("amazon-echo-plus", 2));

        // Gaming
        crearProducto(gaming, "Teclado Logitech G413", "149999.00", 0,
                "Teclado mecánico retroiluminado con switches táctiles y marco de aluminio. Sin stock por el momento.");

        // Tablets
        crearProducto(tablets, "iPad mini 2021 64GB", "999999.00", 5,
                "Pantalla Liquid Retina de 8,3 pulgadas, chip A15 Bionic y compatibilidad con Apple Pencil.",
                fotos("ipad-mini-2021-starlight", 4));
        crearProducto(tablets, "Samsung Galaxy Tab S8+", "1199999.00", 4,
                "Pantalla Super AMOLED de 12,4 pulgadas y S Pen incluido.",
                fotos("samsung-galaxy-tab-s8-plus-grey", 4));
        crearProducto(tablets, "Samsung Galaxy Tab A 10.1", "349999.00", 11,
                "Tablet de 10,1 pulgadas para ver series y estudiar, con batería de larga duración.",
                fotos("samsung-galaxy-tab-white", 4));

        // Accesorios
        crearProducto(accesorios, "Batería MagSafe para iPhone", "129999.00", 14,
                "Batería que se adhiere con imanes a la parte trasera del iPhone y lo carga en cualquier lugar.",
                fotos("apple-magsafe-battery-pack", 2));
        crearProducto(accesorios, "Cargador USB-C 20 W para iPhone", "39999.00", 30,
                "Cargador de pared con carga rápida para iPhone y iPad.",
                fotos("apple-iphone-charger", 2));
        crearProducto(accesorios, "Funda de silicona con MagSafe iPhone 12", "49999.00", 18,
                "Funda de silicona suave al tacto con imanes alineados para cargadores MagSafe.",
                fotos("iphone-12-silicone-case-with-magsafe-plum", 4));
        crearProducto(accesorios, "Apple Watch Series 4", "449999.00", 5,
                "Reloj inteligente con caja de aluminio dorado, electrocardiograma y detección de caídas.",
                fotos("apple-watch-series-4-gold", 3));
    }

    private Usuario crearUsuario(String username, String email, String nombre, String apellido, RolUsuario rol) {
        Usuario usuario = Usuario.builder()
                .username(username)
                .email(email)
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

    /** Rutas de las fotos de un producto: /img/productos/{carpeta}/1.webp, 2.webp... */
    private static String[] fotos(String carpeta, int cantidad) {
        return IntStream.rangeClosed(1, cantidad)
                .mapToObj(i -> "/img/productos/" + carpeta + "/" + i + ".webp")
                .toArray(String[]::new);
    }

    private void crearProducto(Categoria categoria, String nombre, String precio, int stock,
                               String descripcion, String... urlsImagenes) {
        Producto producto = new Producto();
        producto.setNombre(nombre);
        producto.setDescripcion(descripcion);
        producto.setPrecio(new BigDecimal(precio));
        producto.setStock(stock);
        // Fechas de publicacion distintas, para que se pueda ordenar por fecha.
        producto.setFechaPublicacion(LocalDateTime.of(2026, 9, 1, 10, 0).plusDays(dia++));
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
