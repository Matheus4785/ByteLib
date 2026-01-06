package matheus.bdl.me.core; // Pacote de mapeamento

import java.sql.ResultSet;    // Resultado JDBC
import java.sql.SQLException; // Exceções SQL

// Interface funcional para mapear uma linha do ResultSet
@FunctionalInterface
public interface RowMapper<T> {

    // Converte a linha atual do ResultSet em um objeto
    T map(ResultSet rs) throws SQLException;
}
