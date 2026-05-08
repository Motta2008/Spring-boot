package com.sena.spring.controller;

import com.sena.spring.business.ProductoBusiness;
import com.sena.spring.model.Producto;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/productos")
public class ProductoController {

    private static final Logger LOGGER = LoggerFactory.getLogger(ProductoController.class);

    private final ProductoBusiness productoBusiness;

    public ProductoController(ProductoBusiness productoBusiness) {
        this.productoBusiness = productoBusiness;
    }

    @GetMapping
    public ResponseEntity<List<Producto>> getProductos() {
        LOGGER.debug("GET /api/productos");
        return ResponseEntity.ok(productoBusiness.getAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Producto> getProducto(@PathVariable Long id) {
        LOGGER.debug("GET /api/productos/{}", id);
        return ResponseEntity.ok(productoBusiness.getById(id));
    }

    @PostMapping
    public ResponseEntity<Producto> postProducto(@RequestBody(required = false) Producto producto) {
        LOGGER.debug("POST /api/productos");
        return ResponseEntity.status(HttpStatus.CREATED).body(productoBusiness.create(producto));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Producto> putProducto(@PathVariable Long id, @RequestBody(required = false) Producto producto) {
        LOGGER.debug("PUT /api/productos/{}", id);
        return ResponseEntity.ok(productoBusiness.update(id, producto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProducto(@PathVariable Long id) {
        LOGGER.debug("DELETE /api/productos/{}", id);
        productoBusiness.delete(id);
        return ResponseEntity.noContent().build();
    }
}
