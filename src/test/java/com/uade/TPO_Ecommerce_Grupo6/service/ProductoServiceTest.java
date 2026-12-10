package com.uade.TPO_Ecommerce_Grupo6.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.uade.TPO_Ecommerce_Grupo6.exception.AccesoNoAutorizadoException;
import com.uade.TPO_Ecommerce_Grupo6.exception.CategoriaNoEncontradaException;
import com.uade.TPO_Ecommerce_Grupo6.exception.ProductoNoEncontradoException;
import com.uade.TPO_Ecommerce_Grupo6.exception.StockInsuficienteException;
import com.uade.TPO_Ecommerce_Grupo6.model.dto.producto.ProductoRequest;
import com.uade.TPO_Ecommerce_Grupo6.model.entity.Categoria;
import com.uade.TPO_Ecommerce_Grupo6.model.entity.Producto;
import com.uade.TPO_Ecommerce_Grupo6.model.entity.RolUsuario;
import com.uade.TPO_Ecommerce_Grupo6.model.entity.Usuario;
import com.uade.TPO_Ecommerce_Grupo6.repository.CategoriaRepository;
import com.uade.TPO_Ecommerce_Grupo6.repository.ImagenProductoRepository;
import com.uade.TPO_Ecommerce_Grupo6.repository.ItemCarritoRepository;
import com.uade.TPO_Ecommerce_Grupo6.repository.ProductoRepository;

/** Reglas de negocio de productos: rol, dueño y stock. */
@ExtendWith(MockitoExtension.class)
class ProductoServiceTest {

    @Mock private ProductoRepository productoRepository;
    @Mock private ImagenProductoRepository imagenProductoRepository;
    @Mock private CategoriaRepository categoriaRepository;
    @Mock private ItemCarritoRepository itemCarritoRepository;

    @InjectMocks
    private ProductoService productoService;

    private final Usuario vendedor = usuario(1L, RolUsuario.VENDEDOR);
    private final Usuario otroVendedor = usuario(2L, RolUsuario.VENDEDOR);
    private final Usuario cliente = usuario(3L, RolUsuario.CLIENTE);
    private final Categoria celulares = new Categoria(1L, "Celulares", "Telefonos", null);

    @Test
    void unVendedorPublicaUnProductoAsuNombre() {
        when(categoriaRepository.findById(1L)).thenReturn(Optional.of(celulares));
        when(productoRepository.save(any(Producto.class))).thenAnswer(inv -> inv.getArgument(0));

        var creado = productoService.crear(request(), vendedor);

        assertThat(creado.getNombre()).isEqualTo("Celular");
        assertThat(creado.getCategoriaNombre()).isEqualTo("Celulares");
        assertThat(creado.getFechaPublicacion()).isNotNull();
    }

    @Test
    void unClienteNoPuedePublicar() {
        when(categoriaRepository.findById(1L)).thenReturn(Optional.of(celulares));

        assertThatThrownBy(() -> productoService.crear(request(), cliente))
                .isInstanceOf(AccesoNoAutorizadoException.class);
        verify(productoRepository, never()).save(any());
    }

    @Test
    void noSePublicaEnUnaCategoriaQueNoExiste() {
        when(categoriaRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> productoService.crear(request(), vendedor))
                .isInstanceOf(CategoriaNoEncontradaException.class);
    }

    @Test
    void soloElDuenioPuedeEditarOBorrar() {
        Producto ajeno = producto(10, vendedor);
        when(productoRepository.findById(5L)).thenReturn(Optional.of(ajeno));

        assertThatThrownBy(() -> productoService.actualizar(5L, request(), otroVendedor))
                .isInstanceOf(AccesoNoAutorizadoException.class);
        assertThatThrownBy(() -> productoService.eliminar(5L, otroVendedor))
                .isInstanceOf(AccesoNoAutorizadoException.class);
        verify(productoRepository, never()).delete(any());
    }

    @Test
    void alBorrarPrimeroLoSacaDeLosCarritos() {
        Producto propio = producto(10, vendedor);
        when(productoRepository.findById(5L)).thenReturn(Optional.of(propio));

        productoService.eliminar(5L, vendedor);

        InOrder orden = inOrder(itemCarritoRepository, productoRepository);
        orden.verify(itemCarritoRepository).eliminarPorProducto(5L);
        orden.verify(productoRepository).delete(propio);
    }

    @Test
    void descontarStockRestaLaCantidad() {
        Producto producto = producto(10, vendedor);
        when(productoRepository.findById(5L)).thenReturn(Optional.of(producto));

        productoService.descontarStock(5L, 4);

        assertThat(producto.getStock()).isEqualTo(6);
    }

    @Test
    void elStockNuncaQuedaNegativo() {
        Producto producto = producto(2, vendedor);
        when(productoRepository.findById(5L)).thenReturn(Optional.of(producto));

        assertThatThrownBy(() -> productoService.descontarStock(5L, 3))
                .isInstanceOf(StockInsuficienteException.class);
        assertThat(producto.getStock()).isEqualTo(2);
    }

    @Test
    void noSeDescuentaUnaCantidadCeroONegativa() {
        assertThatThrownBy(() -> productoService.descontarStock(5L, -3))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> productoService.descontarStock(5L, 0))
                .isInstanceOf(IllegalArgumentException.class);
        verify(productoRepository, never()).findById(any());
    }

    @Test
    void unProductoInexistenteLanza404() {
        when(productoRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> productoService.buscarPorId(99L))
                .isInstanceOf(ProductoNoEncontradoException.class);
    }

    private static Usuario usuario(Long id, RolUsuario rol) {
        return Usuario.builder().id(id).username("u" + id).email("u" + id + "@mail.com").rol(rol).build();
    }

    private Producto producto(int stock, Usuario duenio) {
        Producto producto = new Producto();
        producto.setId(5L);
        producto.setNombre("Celular");
        producto.setPrecio(new BigDecimal("1000"));
        producto.setStock(stock);
        producto.setCategoria(celulares);
        producto.setUsuario(duenio);
        return producto;
    }

    private ProductoRequest request() {
        ProductoRequest request = new ProductoRequest();
        request.setNombre("Celular");
        request.setDescripcion("Un celular");
        request.setPrecio(new BigDecimal("1000"));
        request.setStock(5);
        request.setCategoriaId(1L);
        return request;
    }
}
