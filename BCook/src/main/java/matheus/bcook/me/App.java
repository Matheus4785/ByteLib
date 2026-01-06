package matheus.bcook.me;

// Importa a anotação base do Spring Boot.
// Em bibliotecas, ela serve apenas como ponto de escaneamento.
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Classe principal do módulo.
 *
 * Em uma biblioteca, esta classe NÃO possui método main.
 * Ela existe apenas para:
 * - habilitar o classpath scanning
 * - manter compatibilidade com o ecossistema Spring Boot
 */
@SpringBootApplication
public class App {
    // Nenhuma implementação necessária.
}
