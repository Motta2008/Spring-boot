package com.sena.spring.business;

import com.sena.spring.data.ProductoCrudData;
import com.sena.spring.exception.ResourceNotFoundException;
import com.sena.spring.exception.ValidationException;
import com.sena.spring.model.Producto;
import java.math.BigDecimal;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class ProductoBusiness {

    private static final Logger LOGGER = LoggerFactory.getLogger(ProductoBusiness.class);

    private final ProductoCrudData productoCrudData;

    public ProductoBusiness(ProductoCrudData productoCrudData) {
        this.productoCrudData = productoCrudData;
    }

    public List<Producto> getAll() {
        LOGGER.debug("Solicitud de listado de productos");
        return productoCrudData.findAll();
    }

    public Producto getById(Long id) {
        validarId(id);
        return productoCrudData.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("No existe un producto con id " + id));
    }

    public Producto create(Producto producto) {
        validarProducto(producto);
        producto.setId(null);
        LOGGER.info("Creando producto {}", producto.getNombre());
        return productoCrudData.save(producto);
    }

    public Producto update(Long id, Producto producto) {
        validarId(id);
        validarProducto(producto);
        getById(id);
        producto.setId(id);

        if (!productoCrudData.update(id, producto)) {
            throw new ResourceNotFoundException("No existe un producto con id " + id);
        }

        LOGGER.info("Producto actualizado con id={}", id);
        return getById(id);
    }

    public void delete(Long id) {
        validarId(id);
        if (!productoCrudData.delete(id)) {
            throw new ResourceNotFoundException("No existe un producto con id " + id);
        }
        LOGGER.info("Producto eliminado con id={}", id);
    }

    private void validarId(Long id) {
        if (id == null || id <= 0) {
            throw new ValidationException("El id debe ser un numero positivo.");
        }
    }

    private void validarProducto(Producto producto) {
        if (producto == null) {
            throw new ValidationException("El cuerpo de la solicitud es obligatorio.");
        }

        if (producto.getNombre() == null || producto.getNombre().isBlank()) {
            throw new ValidationException("El nombre es obligatorio.");
        }

        if (producto.getNombre().length() > 100) {
            throw new ValidationException("El nombre no puede superar los 100 caracteres.");
        }

        if (producto.getDescripcion() == null || producto.getDescripcion().isBlank()) {
            throw new ValidationException("La descripcion es obligatoria.");
        }

        if (producto.getDescripcion().length() > 255) {
            throw new ValidationException("La descripcion no puede superar los 255 caracteres.");
        }

        if (producto.getPrecio() == null) {
            throw new ValidationException("El precio es obligatorio.");
        }

        if (producto.getPrecio().compareTo(BigDecimal.ZERO) <= 0) {
            throw new ValidationException("El precio debe ser mayor que cero.");
        }

        if (producto.getStock() == null) {
            throw new ValidationException("El stock es obligatorio.");
        }

        if (producto.getStock() < 0) {
            throw new ValidationException("El stock no puede ser negativo.");
        }

        producto.setNombre(producto.getNombre().trim());
        producto.setDescripcion(producto.getDescripcion().trim());
    }
}
