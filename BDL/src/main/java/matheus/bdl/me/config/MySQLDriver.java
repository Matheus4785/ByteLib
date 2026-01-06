package matheus.bdl.me.config; // Pacote de configuração MySQL

import java.sql.Connection;     // Representa conexão JDBC
import java.sql.DriverManager;  // Gerenciador padrão de drivers JDBC
import java.sql.SQLException;   // Exceção de SQL

import matheus.bdl.me.interfaces.DriverData; // Contrato de driver

public final class MySQLDriver implements DriverData {

    // URL JDBC completa de conexão
    private final String url;

    // Usuário do banco
    private final String user;

    // Senha do banco
    private final String password;

    // Bloco estático executado uma única vez ao carregar a classe
    static {
        try {
            // Força o carregamento do driver MySQL
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            // Erro fatal se o driver não existir no classpath
            throw new IllegalStateException("MySQL Driver not found", e);
        }
    }

    // Construtor que monta a URL JDBC
    public MySQLDriver(String host, int port, String database, String user, String password) {
        this.url =
                "jdbc:mysql://" + host + ":" + port + "/" + database +
                "?useSSL=false&serverTimezone=UTC";
        this.user = user;           // Define usuário
        this.password = password;   // Define senha
    }

    // Abre e retorna uma conexão JDBC
    @Override
    public Connection connect() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }
}
