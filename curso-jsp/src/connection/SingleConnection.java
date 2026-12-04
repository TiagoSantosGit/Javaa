package connection;

import java.sql.Connection;
import java.sql.DriverManager;

/**
 * responsavel por fazer a conex�o com o banco de dados
 * 
 * @author TiagoSantos
 *
 */
public class SingleConnection {

	private static String banco = "jdbc:postgresql://localhost:5432/curso-jsp?autoReconnect=true";
	private static String user = "postgres";
	private static String password = "tiago";
	private static Connection connection = null;


	public SingleConnection() {
		getConnection();
	}

	private static void conectar() {
		try {
			if (connection == null) {
				Class.forName(System.getProperty("cursojsp.jdbc.driver", "org.postgresql.Driver"));
				connection = DriverManager.getConnection(
						System.getProperty("cursojsp.jdbc.url", banco),
						System.getProperty("cursojsp.jdbc.user", user),
						System.getProperty("cursojsp.jdbc.password", password));
				connection.setAutoCommit(false);
			}
		} catch (Exception e) {
			throw new IllegalStateException("Erro ao conectar com o banco de dados", e);
		}
	}

	/** Abre a conexão somente quando uma operação a solicita. */
	public static synchronized Connection getConnection() {
		conectar();
		return connection;
	}

	/** Retorna a conexão existente sem iniciar uma conexão. */
	public static synchronized Connection getOpenConnection() {
		return connection;
	}
}
