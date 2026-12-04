package connection;

import java.sql.Connection;
import java.sql.DriverManager;

/**
 * responsavel por fazer a conex�o com o banco de dados
 * 
 * @author TiagoSantos
 *
 */
public class ConnectionDataBase {

	private static String banco = "jdbc:postgresql://localhost:5432/curso-jsp?autoReconnect=true";
	private static String user = "postgres";
	private static String password = "tiago";
	private static Connection connection = null;


	public ConnectionDataBase() {
		getConnection();
	}

	private static void conectar() {
		try {
			if (connection == null) {
				Class.forName("org.postgresql.Driver");
				connection = DriverManager.getConnection(banco, user, password);
				connection.setAutoCommit(false);
			}
		} catch (Exception e) {
			throw new IllegalStateException("Erro ao conectar com o banco de dados", e);
		}
	}

	/** Inicializa a conexão sob demanda. */
	public static synchronized Connection getConnection() {
		conectar();
		return connection;
	}
}
