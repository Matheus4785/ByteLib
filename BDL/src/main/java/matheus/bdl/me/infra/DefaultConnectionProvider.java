package matheus.bdl.me.infra; // Pacote de infraestrutura JDBC

import java.sql.Connection;   // Conexão JDBC
import java.sql.SQLException; // Exceções SQL

import matheus.bdl.me.core.ConnectionProvider; // Contrato
import matheus.bdl.me.interfaces.DriverData;   // Driver de banco

public final class DefaultConnectionProvider implements ConnectionProvider {

    // Driver concreto do banco
    private final DriverData driver;

    // Construtor recebe o driver
    public DefaultConnectionProvider(DriverData driver) {
        this.driver = driver;
    }

    // Obtém conexão através do driver
    @Override
    public Connection getConnection() throws SQLException {
        return driver.connect();
    }
}
