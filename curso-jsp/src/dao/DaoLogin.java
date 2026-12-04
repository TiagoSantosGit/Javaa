package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import connection.SingleConnection;

public class DaoLogin {

	private Connection connection;

	public DaoLogin() {
		connection = SingleConnection.getConnection();

	}

	/** Verifica as credenciais por meio de parâmetros JDBC. */
	public boolean validarLogin(String login, String senha) throws SQLException {
		String sql = "select 1 from usuario where login = ? and senha = ?";
		try (PreparedStatement statement = connection.prepareStatement(sql)) {
			statement.setString(1, login);
			statement.setString(2, senha);
			try (ResultSet resultado = statement.executeQuery()) {
				return resultado.next();
			}
		}
	}
}
