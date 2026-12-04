package servlet;

import java.io.IOException;

import javax.servlet.RequestDispatcher;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import dao.DaoCalculaDataFinal;

@WebServlet("/pages/CalcularDataFinal")
public class CalcularDataFinal extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private DaoCalculaDataFinal calculaDataFinal = new DaoCalculaDataFinal();

    public CalcularDataFinal() {
	super();

    }

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
	    throws ServletException, IOException {

    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
	    throws ServletException, IOException {
	try {
	    String data = request.getParameter("data");
	    int tempo = Integer.parseInt(request.getParameter("tempo"));
	    PlanejamentoPrazo.Resultado resultado = PlanejamentoPrazo.calcular(data, tempo);
	    calculaDataFinal.gravaDataFinal(resultado.dataFinal());
	    request.setAttribute("dataFinal", resultado.dataFinal());
	    request.setAttribute("dias", (double) resultado.dias());
	    RequestDispatcher dispatcher = request.getRequestDispatcher("/pages/Datas.jsp");
	    dispatcher.forward(request, response);
	} catch (Exception e) {
	    e.printStackTrace();
	}
    }
}
