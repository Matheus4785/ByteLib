package matheus.bdl.me.config; // Pacote de configuração PostgreSQL

import matheus.bdl.me.interfaces.Config;      // Interface de configuração
import matheus.bdl.me.interfaces.DriverData;  // Interface de driver

public final class PostgreSQLConfig implements Config {

    private final String host;      // Host do banco
    private final int port;         // Porta do banco
    private final String database;  // Nome do banco
    private final String user;      // Usuário
    private final String password;  // Senha

    // Construtor padrão
    public PostgreSQLConfig(String host, int port, String database, String user, String password) {
        this.host = host;
        this.port = port;
        this.database = database;
        this.user = user;
        this.password = password;
    }

    // Cria o driver PostgreSQL
    @Override
    public DriverData createDriver() {
        return new PostgresDriver(host, port, database, user, password);
    }
}
