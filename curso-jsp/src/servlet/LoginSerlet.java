package servlet;

import java.io.IOException;
import java.sql.SQLException;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import dao.DaoLogin;

/**
 * Servlet implementation class LoginSerlet
 */
@WebServlet("/LoginSerlet")
public class LoginSerlet extends HttpServlet {
	private static final long serialVersionUID = 1L;

	private DaoLogin daoLogin = new DaoLogin();

	/**
	 * @see HttpServlet#HttpServlet()
	 */
	public LoginSerlet() {
		super();
	}
	/**
	 * @see HttpServlet#doGet(HttpServletRequest request, HttpServletResponse
	 *      response)
	 */
	protected void doGet(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		response.getWriter().append("Served at: ").append(request.getContextPath());
	}

	/**
	 * @see HttpServlet#doPost(HttpServletRequest request, HttpServletResponse
	 *      response)
	 */
	protected void doPost(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		String login = request.getParameter("login");
		String senha = request.getParameter("senha");
		try {
			boolean autorizado = login != null && !login.isEmpty() && senha != null && !senha.isEmpty()
					&& daoLogin.validarLogin(login, senha);
			String pagina = autorizado ? "acessoliberado.jsp" : "acessonegado.jsp";
			request.getRequestDispatcher(pagina).forward(request, response);
		} catch (SQLException e) {
			throw new ServletException("Não foi possível consultar as credenciais.", e);
		}
	}

}
