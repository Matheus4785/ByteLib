package matheus.bdl.me.config; // Define o pacote de configuração para MySQL

import matheus.bdl.me.interfaces.Config;      // Interface de configuração genérica
import matheus.bdl.me.interfaces.DriverData;  // Interface do driver de banco

// Classe final para impedir herança indevida
public final class MySQLConfig implements Config {

    // Endereço do servidor MySQL
    private final String host;

    // Porta do servidor MySQL
    private final int port;

    // Nome do banco de dados
    private final String database;

    // Usuário do banco
    private final String user;

    // Senha do banco
    private final String password;

    // Construtor que recebe todos os dados necessários para conexão
    public MySQLConfig(String host, int port, String database, String user, String password) {
        this.host = host;           // Atribui o host
        this.port = port;           // Atribui a porta
        this.database = database;   // Atribui o banco
        this.user = user;           // Atribui o usuário
        this.password = password;   // Atribui a senha
    }

    // Cria e retorna o driver concreto de MySQL
    @Override
    public DriverData createDriver() {
        return new MySQLDriver(host, port, database, user, password);
    }
}
