package matheus.bdl.me.core; // Pacote de abstrações centrais

import java.sql.Connection;   // Conexão JDBC
import java.sql.SQLException; // Exceções SQL

// Interface responsável por fornecer conexões
public interface ConnectionProvider {

    // Retorna uma conexão válida
    Connection getConnection() throws SQLException;
}
