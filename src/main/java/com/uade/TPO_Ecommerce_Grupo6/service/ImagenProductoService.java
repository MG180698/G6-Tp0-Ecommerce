package com.uade.TPO_Ecommerce_Grupo6.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.uade.TPO_Ecommerce_Grupo6.exception.ImagenNoEncontradaException;
import com.uade.TPO_Ecommerce_Grupo6.model.dto.imagen.ImagenProductoRequest;
import com.uade.TPO_Ecommerce_Grupo6.model.dto.imagen.ImagenProductoResponse;
import com.uade.TPO_Ecommerce_Grupo6.model.entity.ImagenProducto;
import com.uade.TPO_Ecommerce_Grupo6.model.entity.Producto;
import com.uade.TPO_Ecommerce_Grupo6.model.entity.Usuario;
import com.uade.TPO_Ecommerce_Grupo6.repository.ImagenProductoRepository;

@Service
public class ImagenProductoService {

    private final ImagenProductoRepository imagenProductoRepository;
    private final ProductoService productoService;

    public ImagenProductoService(
            ImagenProductoRepository imagenProductoRepository,
            ProductoService productoService) {

        this.imagenProductoRepository = imagenProductoRepository;
        this.productoService = productoService;
    }

    @Transactional
    public ImagenProductoResponse agregarImagen(
            Long productoId,
            ImagenProductoRequest request,
            Usuario usuario) {

        // 404 si el producto no existe, 403 si no es del vendedor logueado.
        Producto producto = productoService.buscarPropio(productoId, usuario);

        ImagenProducto imagen = new ImagenProducto();
        imagen.setUrl(request.getUrl());
        imagen.setOrden(request.getOrden());
        imagen.setProducto(producto);

        return convertirAResponse(imagenProductoRepository.save(imagen));
    }

    @Transactional
    public void eliminarImagen(Long productoId, Long imagenId, Usuario usuario) {
        Producto producto = productoService.buscarPropio(productoId, usuario);
        ImagenProducto imagen = imagenProductoRepository.findByIdAndProductoId(imagenId, productoId)
                .orElseThrow(() -> new ImagenNoEncontradaException(imagenId, productoId));

        // Se saca de la lista y orphanRemoval la borra. Borrarla con el repository
        // no alcanza: si sigue en la lista, el cascade la vuelve a guardar.
        producto.getImagenes().remove(imagen);
    }

    private ImagenProductoResponse convertirAResponse(ImagenProducto imagen) {
        return new ImagenProductoResponse(
                imagen.getId(),
                imagen.getUrl(),
                imagen.getOrden(),
                imagen.getProducto().getId());
    }
}
