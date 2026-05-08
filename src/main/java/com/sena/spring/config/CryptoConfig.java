package com.sena.spring.config;

import java.util.Locale;
import java.util.regex.Pattern;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.encrypt.Encryptors;
import org.springframework.security.crypto.encrypt.TextEncryptor;
import org.springframework.util.StringUtils;

@Configuration
public class CryptoConfig {

    private static final int MIN_PASSWORD_LENGTH = 16;
    private static final int MIN_SALT_HEX_LENGTH = 16; // 8 bytes hex-encoded
    private static final Pattern HEX_PATTERN = Pattern.compile("^[0-9a-fA-F]+$");

    @Value("${app.crypto.password}")
    private String cryptoPassword;

    @Value("${app.crypto.salt}")
    private String cryptoSalt;

    @Bean
    public TextEncryptor textEncryptor() {
        validateCryptoSettings();
        return Encryptors.delux(cryptoPassword, cryptoSalt.toLowerCase(Locale.ROOT));
    }

    private void validateCryptoSettings() {
        if (!StringUtils.hasText(cryptoPassword)) {
            throw new IllegalStateException("Falta configurar APP_CRYPTO_PASSWORD.");
        }

        if (cryptoPassword.length() < MIN_PASSWORD_LENGTH) {
            throw new IllegalStateException("APP_CRYPTO_PASSWORD debe tener al menos 16 caracteres.");
        }

        if (!StringUtils.hasText(cryptoSalt)) {
            throw new IllegalStateException("Falta configurar APP_CRYPTO_SALT.");
        }

        if (cryptoSalt.length() < MIN_SALT_HEX_LENGTH || cryptoSalt.length() % 2 != 0) {
            throw new IllegalStateException("APP_CRYPTO_SALT debe ser hexadecimal y tener al menos 16 caracteres.");
        }

        if (!HEX_PATTERN.matcher(cryptoSalt).matches()) {
            throw new IllegalStateException("APP_CRYPTO_SALT debe contener solo caracteres hexadecimales.");
        }
    }
}
