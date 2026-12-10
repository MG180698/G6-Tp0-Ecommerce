package com.uade.TPO_Ecommerce_Grupo6.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.uade.TPO_Ecommerce_Grupo6.exception.StockInsuficienteException;
import com.uade.TPO_Ecommerce_Grupo6.exception.UsuarioNoAutenticadoException;
import com.uade.TPO_Ecommerce_Grupo6.model.dto.ItemCarrito.AgregarItemCarritoRequest;
import com.uade.TPO_Ecommerce_Grupo6.model.dto.carrito.CheckoutResponse;
import com.uade.TPO_Ecommerce_Grupo6.model.entity.Carrito;
import com.uade.TPO_Ecommerce_Grupo6.model.entity.ItemCarrito;
import com.uade.TPO_Ecommerce_Grupo6.model.entity.Producto;
import com.uade.TPO_Ecommerce_Grupo6.model.entity.RolUsuario;
import com.uade.TPO_Ecommerce_Grupo6.model.entity.Usuario;
import com.uade.TPO_Ecommerce_Grupo6.repository.CarritoRepository;
import com.uade.TPO_Ecommerce_Grupo6.repository.ItemCarritoRepository;
import com.uade.TPO_Ecommerce_Grupo6.repository.ProductoRepository;
import com.uade.TPO_Ecommerce_Grupo6.repository.UsuarioRepository;

/** Checkout: total, descuento de stock y "todo o nada". */
@ExtendWith(MockitoExtension.class)
class CarritoServiceTest {

    private static final String EMAIL = "ana@mail.com";

    @Mock private CarritoRepository carritoRepository;
    @Mock private ItemCarritoRepository itemCarritoRepository;
    @Mock private ProductoRepository productoRepository;
    @Mock private UsuarioRepository usuarioRepository;
    @Mock private ProductoService productoService;

    @InjectMocks
    private CarritoService carritoService;

    private final Usuario ana = Usuario.builder().id(1L).email(EMAIL).rol(RolUsuario.CLIENTE).build();
    private Carrito carrito;

    @BeforeEach
    void preparar() {
        carrito = new Carrito(ana);
        lenient().when(usuarioRepository.findByEmail(EMAIL)).thenReturn(Optional.of(ana));
    }

    @Test
    void elCheckoutCalculaElTotalDescuentaElStockYVaciaElCarrito() {
        carrito.agregarItem(item(producto(1L, "1500.50", 10), 2));
        carrito.agregarItem(item(producto(2L, "100", 3), 3));
        when(carritoRepository.findByUsuario_Id(1L)).thenReturn(Optional.of(carrito));

        CheckoutResponse respuesta = carritoService.checkout(EMAIL);

        assertThat(respuesta.getMontoTotal()).isEqualByComparingTo("3301.00");
        assertThat(respuesta.getCantidadItemsComprados()).isEqualTo(5);
        verify(productoService).descontarStock(1L, 2);
        verify(productoService).descontarStock(2L, 3);
        assertThat(carrito.getItems()).isEmpty();
    }

    @Test
    void siUnItemNoTieneStockNoSeDescuentaNingunoYElCarritoQuedaIgual() {
        carrito.agregarItem(item(producto(1L, "100", 10), 1));
        carrito.agregarItem(item(producto(2L, "100", 1), 2));
        when(carritoRepository.findByUsuario_Id(1L)).thenReturn(Optional.of(carrito));

        assertThatThrownBy(() -> carritoService.checkout(EMAIL))
                .isInstanceOf(StockInsuficienteException.class);
        verify(productoService, never()).descontarStock(anyLong(), anyInt());
        assertThat(carrito.getItems()).hasSize(2);
    }

    @Test
    void noSePuedeComprarConElCarritoVacio() {
        when(carritoRepository.findByUsuario_Id(1L)).thenReturn(Optional.of(carrito));

        assertThatThrownBy(() -> carritoService.checkout(EMAIL))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void agregarCreaElCarritoSiNoExiste() {
        Producto producto = producto(7L, "100", 5);
        // La primera vez no tiene carrito; despues de crearlo, ya existe.
        when(carritoRepository.findByUsuario_Id(1L)).thenReturn(Optional.empty(), Optional.of(carrito));
        when(carritoRepository.save(any(Carrito.class))).thenReturn(carrito);
        when(productoRepository.findById(7L)).thenReturn(Optional.of(producto));

        var request = new AgregarItemCarritoRequest();
        request.setProductoId(7L);
        request.setCantidad(2);
        var dto = carritoService.agregarItem(EMAIL, request);

        assertThat(dto.getCantidadProductos()).isEqualTo(2);
        assertThat(carrito.getItems()).hasSize(1);
    }

    @Test
    void unUsuarioQueNoExisteNoTieneCarrito() {
        when(usuarioRepository.findByEmail("nadie@mail.com")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> carritoService.checkout("nadie@mail.com"))
                .isInstanceOf(UsuarioNoAutenticadoException.class);
    }

    private static Producto producto(Long id, String precio, int stock) {
        Producto producto = new Producto();
        producto.setId(id);
        producto.setNombre("Producto " + id);
        producto.setPrecio(new BigDecimal(precio));
        producto.setStock(stock);
        return producto;
    }

    private static ItemCarrito item(Producto producto, int cantidad) {
        return ItemCarrito.builder().producto(producto).cantidad(cantidad).build();
    }
}
