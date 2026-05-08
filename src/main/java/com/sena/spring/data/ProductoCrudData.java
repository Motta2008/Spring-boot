package com.sena.spring.data;

import com.sena.spring.exception.DatabaseException;
import com.sena.spring.model.Producto;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.encrypt.TextEncryptor;
import org.springframework.stereotype.Repository;

@Repository
public class ProductoCrudData {

    private static final Logger LOGGER = LoggerFactory.getLogger(ProductoCrudData.class);

    private final ConexionData conexionData;
    private final TextEncryptor textEncryptor;

    public ProductoCrudData(ConexionData conexionData, TextEncryptor textEncryptor) {
        this.conexionData = conexionData;
        this.textEncryptor = textEncryptor;
    }

    public List<Producto> findAll() {
        String sql = "SELECT id, nombre, descripcion, precio, stock FROM productos ORDER BY id";
        List<Producto> productos = new ArrayList<>();

        try (
                Connection connection = conexionData.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql);
                ResultSet resultSet = statement.executeQuery()
        ) {
            while (resultSet.next()) {
                productos.add(mapProducto(resultSet));
            }
            LOGGER.info("Consulta de productos completada. Total={}", productos.size());
            return productos;
        } catch (SQLException exception) {
            throw new DatabaseException("No fue posible consultar los productos.", exception);
        }
    }

    public Optional<Producto> findById(Long id) {
        String sql = "SELECT id, nombre, descripcion, precio, stock FROM productos WHERE id = ?";

        try (
                Connection connection = conexionData.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)
        ) {
            statement.setLong(1, id);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    LOGGER.info("Producto encontrado con id={}", id);
                    return Optional.of(mapProducto(resultSet));
                }
                LOGGER.info("No existe producto con id={}", id);
                return Optional.empty();
            }
        } catch (SQLException exception) {
            throw new DatabaseException("No fue posible consultar el producto.", exception);
        }
    }

    public Producto save(Producto producto) {
        String sql = "INSERT INTO productos(nombre, descripcion, precio, stock) VALUES (?, ?, ?, ?)";

        try (
                Connection connection = conexionData.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)
        ) {
            statement.setString(1, producto.getNombre());
            statement.setString(2, encryptDescripcion(producto.getDescripcion()));
            statement.setBigDecimal(3, producto.getPrecio());
            statement.setInt(4, producto.getStock());
            statement.executeUpdate();

            try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    producto.setId(generatedKeys.getLong(1));
                } else {
                    throw new DatabaseException("No fue posible recuperar el id generado del producto.");
                }
            }

            LOGGER.info("Producto creado con id={}", producto.getId());
            return producto;
        } catch (SQLException exception) {
            throw new DatabaseException("No fue posible crear el producto.", exception);
        }
    }

    public boolean update(Long id, Producto producto) {
        String sql = "UPDATE productos SET nombre = ?, descripcion = ?, precio = ?, stock = ? WHERE id = ?";

        try (
                Connection connection = conexionData.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)
        ) {
            statement.setString(1, producto.getNombre());
            statement.setString(2, encryptDescripcion(producto.getDescripcion()));
            statement.setBigDecimal(3, producto.getPrecio());
            statement.setInt(4, producto.getStock());
            statement.setLong(5, id);

            int rowsUpdated = statement.executeUpdate();
            LOGGER.info("Filas actualizadas para id={}: {}", id, rowsUpdated);
            return rowsUpdated > 0;
        } catch (SQLException exception) {
            throw new DatabaseException("No fue posible actualizar el producto.", exception);
        }
    }

    public boolean delete(Long id) {
        String sql = "DELETE FROM productos WHERE id = ?";

        try (
                Connection connection = conexionData.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)
        ) {
            statement.setLong(1, id);
            int rowsDeleted = statement.executeUpdate();
            LOGGER.info("Filas eliminadas para id={}: {}", id, rowsDeleted);
            return rowsDeleted > 0;
        } catch (SQLException exception) {
            throw new DatabaseException("No fue posible eliminar el producto.", exception);
        }
    }

    private Producto mapProducto(ResultSet resultSet) throws SQLException {
        Producto producto = new Producto();
        producto.setId(resultSet.getLong("id"));
        producto.setNombre(resultSet.getString("nombre"));
        producto.setDescripcion(decryptDescripcion(resultSet.getString("descripcion")));
        producto.setPrecio(resultSet.getBigDecimal("precio"));
        producto.setStock(resultSet.getInt("stock"));
        return producto;
    }

    private String encryptDescripcion(String descripcion) {
        return textEncryptor.encrypt(descripcion);
    }

    private String decryptDescripcion(String encryptedDescripcion) {
        if (encryptedDescripcion == null || encryptedDescripcion.isBlank()) {
            return encryptedDescripcion;
        }

        try {
            return textEncryptor.decrypt(encryptedDescripcion);
        } catch (RuntimeException exception) {
            throw new DatabaseException(
                    "No fue posible descifrar la descripcion almacenada. Verifique APP_CRYPTO_PASSWORD y APP_CRYPTO_SALT.",
                    exception
            );
        }
    }
}
