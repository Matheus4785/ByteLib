package matheus.bdl.me; // Define o pacote principal do gerenciador de banco

import java.sql.Connection;          // Interface JDBC que representa uma conexão com o banco
import java.sql.PreparedStatement;   // Statement preparado para execução segura de SQL
import java.sql.ResultSet;           // Resultado retornado por uma query SELECT
import java.sql.SQLException;        // Exceções relacionadas a operações SQL
import java.util.ArrayList;          // Implementação concreta de lista
import java.util.List;               // Interface de lista genérica

import matheus.bdl.me.core.RowMapper;        // Interface responsável por mapear linhas do ResultSet
import matheus.bdl.me.interfaces.Config;     // Interface de configuração do banco
import matheus.bdl.me.interfaces.DriverData; // Interface do driver concreto de banco

// Classe final para impedir herança e manter controle total do ciclo de vida
public final class BDLCon {

    // Driver responsável por criar conexões com o banco
    private final DriverData driver;

    // Conexão JDBC mantida enquanto o BQLMan estiver ativo
    private Connection connection;

    // Construtor recebe uma configuração abstrata de banco
    public BDLCon(Config config) {
        // Cria o driver concreto a partir da configuração fornecida
        this.driver = config.createDriver();
    }

    // Abre a conexão com o banco caso ainda não exista ou esteja fechada
    public void connect() throws SQLException {
        // Verifica se a conexão é nula ou foi encerrada
        if (this.connection == null || this.connection.isClosed()) {
            // Cria uma nova conexão usando o driver
            this.connection = driver.connect();
        }
    }

    // Encerra a conexão com o banco se estiver aberta
    public void disconnect() throws SQLException {
        // Verifica se a conexão existe e está aberta
        if (this.connection != null && !this.connection.isClosed()) {
            // Solicita ao driver que feche a conexão
            driver.disconnect(this.connection);
        }
    }

    // Garante que existe uma conexão válida antes de executar qualquer comando
    private Connection requireConnection() throws SQLException {
        // Se não houver conexão aberta, lança erro de uso incorreto
        if (this.connection == null || this.connection.isClosed()) {
            throw new IllegalStateException("Connection is not open.");
        }
        // Retorna a conexão válida
        return this.connection;
    }

    // Executa comandos SELECT e retorna uma lista de objetos mapeados
    public <T> List<T> query(
            String sql,               // SQL a ser executado
            RowMapper<T> mapper,      // Função que converte uma linha em objeto
            Object... params          // Parâmetros posicionais do SQL
    ) throws SQLException {

        // Cria o PreparedStatement e executa a query garantindo fechamento automático
        try (
                PreparedStatement ps = prepare(sql, params); // Prepara o SQL com parâmetros
                ResultSet rs = ps.executeQuery()              // Executa o SELECT
        ) {
            // Lista que armazenará os objetos resultantes
            List<T> result = new ArrayList<>();

            // Itera sobre todas as linhas retornadas
            while (rs.next()) {
                // Mapeia a linha atual para um objeto e adiciona à lista
                result.add(mapper.map(rs));
            }

            // Retorna a lista de resultados
            return result;
        }
    }

    // Executa comandos INSERT, UPDATE ou DELETE
    public int update(String sql, Object... params) throws SQLException {
        if (sql == null || !sql.trim().toLowerCase().startsWith("update")) {
            throw new IllegalArgumentException("A SQL informada não começa com 'update'.");
        }
        // Prepara o SQL e garante fechamento automático do statement
        try (PreparedStatement ps = prepare(sql, params)) {
            // Executa a atualização e retorna o número de linhas afetadas
            return ps.executeUpdate();
        }
    }

    // Prepara um PreparedStatement com os parâmetros informados
    private PreparedStatement prepare(String sql, Object... params)
            throws SQLException {

        // Obtém uma conexão válida e cria o PreparedStatement
        PreparedStatement ps = requireConnection().prepareStatement(sql);

        // Associa cada parâmetro à sua posição no SQL
        for (int i = 0; i < params.length; i++) {
            // JDBC usa índice iniciando em 1
            ps.setObject(i + 1, params[i]);
        }

        // Retorna o statement pronto para execução
        return ps;
    }
}
