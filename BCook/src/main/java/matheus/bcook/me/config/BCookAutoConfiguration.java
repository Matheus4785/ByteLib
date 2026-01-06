package matheus.bcook.me.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import matheus.bcook.me.core.BCook;

/**
 * Injeta BCook via Spring Boot usando chave externa
 */
@Configuration
public class BCookAutoConfiguration {

    @Bean
    public BCook bcook(@Value("${bcook.secret.key}") String secretKey) {
        if (secretKey == null || secretKey.isBlank()) {
            throw new IllegalStateException("Propriedade bcook.secret.key deve ser definida");
        }
        return new BCook(secretKey);
    }
}
