package com.sena.spring.data;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

@Component
public class ConexionData {

    private static final Logger LOGGER = LoggerFactory.getLogger(ConexionData.class);

    private final String url;
    private final String username;
    private final String password;

    public ConexionData(
            @Value("${app.datasource.url}") String url,
            @Value("${app.datasource.username}") String username,
            @Value("${app.datasource.password}") String password
    ) {
        if (!StringUtils.hasText(url)) {
            throw new IllegalStateException("Falta configurar APP_DATASOURCE_URL.");
        }
        if (!StringUtils.hasText(username)) {
            throw new IllegalStateException("Falta configurar APP_DATASOURCE_USERNAME.");
        }
        if (!StringUtils.hasText(password)) {
            throw new IllegalStateException("Falta configurar APP_DATASOURCE_PASSWORD.");
        }

        this.url = url;
        this.username = username;
        this.password = password;
    }

    public Connection getConnection() throws SQLException {
        LOGGER.debug("Abriendo conexion JDBC contra {}", url);
        return DriverManager.getConnection(url, username, password);
    }
}
