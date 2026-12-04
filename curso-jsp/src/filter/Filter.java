package filter;

import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.annotation.WebFilter;

import connection.SingleConnection;

/** Finaliza a transação se a aplicação já abriu a conexão compartilhada. */
@WebFilter("/*")
public class Filter implements javax.servlet.Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        // Os DAOs legados compartilham a mesma conexão e as suas transações.
        synchronized (SingleConnection.class) {
            try {
                chain.doFilter(request, response);
                Connection connection = SingleConnection.getOpenConnection();
                if (connection != null) {
                    connection.commit();
                }
            } catch (IOException | ServletException | RuntimeException e) {
                rollback(e);
                throw e;
            } catch (SQLException e) {
                rollback(e);
                throw new ServletException("Erro ao confirmar a transação.", e);
            }
        }
    }

    private void rollback(Exception failure) {
        Connection connection = SingleConnection.getOpenConnection();
        if (connection != null) {
            try {
                connection.rollback();
            } catch (SQLException rollbackFailure) {
                failure.addSuppressed(rollbackFailure);
            }
        }
    }
}
