package matheus.bdl.me.core; // Pacote de execução de queries

import java.sql.SQLException; // Exceções SQL
import java.util.List;        // Lista de resultados

// Interface que define execução de comandos SQL
public interface QueryExecutor {

    // Executa SELECT e retorna lista de objetos
    <T> List<T> query(
            String sql,              // SQL a ser executado
            RowMapper<T> mapper,     // Mapeador de linha
            Object... params         // Parâmetros SQL
    ) throws SQLException;

    // Executa INSERT, UPDATE ou DELETE
    int update(String sql, Object... params) throws SQLException;
}
