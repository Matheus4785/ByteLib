package matheus.bdl.me.interfaces;

import java.sql.Connection;
import java.sql.SQLException;

public interface DriverData {

    Connection connect() throws SQLException;

    default void disconnect(Connection conn) throws SQLException {
        if (conn != null && !conn.isClosed()) {
            conn.close();
        }
    }
}
