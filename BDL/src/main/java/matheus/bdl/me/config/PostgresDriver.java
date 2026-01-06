package matheus.bdl.me.config; // Pacote de configuração PostgreSQL

import java.sql.Connection;     // Interface JDBC de conexão
import java.sql.DriverManager;  // Gerenciador JDBC
import java.sql.SQLException;   // Exceções SQL

import matheus.bdl.me.interfaces.DriverData; // Contrato de driver

public final class PostgresDriver implements DriverData {

    // URL JDBC do PostgreSQL
    private final String url;

    // Usuário do banco
    private final String user;

    // Senha do banco
    private final String password;

    // Carregamento estático do driver PostgreSQL
    static {
        try {
            Class.forName("org.postgresql.Driver");
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException("PostgreSQL Driver not found", e);
        }
    }

    // Construtor que monta a URL JDBC
    public PostgresDriver(String host, int port, String database, String user, String password) {
        this.url = "jdbc:postgresql://" + host + ":" + port + "/" + database;
        this.user = user;
        this.password = password;
    }

    // Abre conexão com o PostgreSQL
    @Override
    public Connection connect() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }
}
