package matheus.bdl.me.infra; // Infraestrutura JDBC

import java.sql.Connection;        // Conexão
import java.sql.PreparedStatement; // Statement preparado
import java.sql.ResultSet;         // Resultado
import java.sql.SQLException;      // Exceções
import java.util.ArrayList;        // Lista concreta
import java.util.List;             // Interface List

import matheus.bdl.me.core.ConnectionProvider; // Provedor de conexão
import matheus.bdl.me.core.QueryExecutor;      // Executor de queries
import matheus.bdl.me.core.RowMapper;          // Mapper de linhas

public final class JdbcQueryExecutor implements QueryExecutor {

    // Provedor de conexões
    private final ConnectionProvider provider;

    // Construtor recebe o provider
    public JdbcQueryExecutor(ConnectionProvider provider) {
        this.provider = provider;
    }

    // Executa SELECT
    @Override
    public <T> List<T> query(String sql, RowMapper<T> mapper, Object... params)
            throws SQLException {

        // Try-with-resources garante fechamento da conexão e statement
        try (
                Connection conn = provider.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)
        ) {

            // Vincula os parâmetros
            bind(ps, params);

            // Executa a query
            try (ResultSet rs = ps.executeQuery()) {
                List<T> list = new ArrayList<>();

                // Percorre o ResultSet
                while (rs.next()) {
                    list.add(mapper.map(rs));
                }
                return list;
            }
        }
    }

    // Executa INSERT, UPDATE ou DELETE
    @Override
    public int update(String sql, Object... params) throws SQLException {
        try (
                Connection conn = provider.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)
        ) {
            bind(ps, params);
            return ps.executeUpdate();
        }
    }

    // Associa parâmetros ao PreparedStatement
    private void bind(PreparedStatement ps, Object[] params) throws SQLException {
        for (int i = 0; i < params.length; i++) {
            ps.setObject(i + 1, params[i]);
        }
    }
}
