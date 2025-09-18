package it.polimi.tiw.controller;
import javax.servlet.UnavailableException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import it.polimi.tiw.beans.User;
import it.polimi.tiw.dao.ProductDAO;
import it.polimi.tiw.utils.ConnectionInitializer;
import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;

@WebServlet("/view")
public class View extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private Connection connection;

    public void init() throws UnavailableException {
        this.connection = ConnectionInitializer.getConnection(getServletContext());
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
    	String idViewedS, queryString, path;
    	String[] opened;
    	int idViewed;
        request.setCharacterEncoding("UTF-8");
        idViewedS = request.getParameter("viewedFromUser");
        opened = request.getParameterValues("opened");
        queryString = request.getParameter("queryString");
        if( ( idViewedS == null ) || idViewedS.isEmpty() || ( queryString == null ) || queryString.isEmpty() ){
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "queryString and idViewed cannot be empty.");
            return;
        }
        try {
            idViewed = Integer.parseInt(idViewedS);
        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Parametro Id Prodotto viewedFromUser mal formato.");
            return;
        }
        if( idViewed < 0 ){
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Parametro Id Prodotto non valido.");
            return;
        }
        ProductDAO daoProdotto = new ProductDAO(connection);
    	try {
			if( !( daoProdotto.getProducts(queryString).stream().filter( x -> { return x.firstItem().getId() == idViewed; } ).count() > 0 ) ) {
				response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Prodotto viewedFromUser non tra i risultati.");
				return;
			}
		} catch (SQLException e) {
			response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Errore nel recupero dei risultati dal DB.");
            return;
		}
        try {
	        if( opened != null ){
	            for( String s : opened ){
	                Integer.parseInt(s);
	            }
	        }
        } catch(NumberFormatException e) {
        	response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Parametro Id Prodotto mal formato tra gli opened.");
        	return;
        }

        User user = (User)request.getSession(false).getAttribute("user");
        try{
            daoProdotto.setViewedProduct(user, idViewed);
        } catch(SQLException ex) {
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Errore aggiungendo la visualizzazione.");
            return;
        }
        path = getServletContext().getContextPath() + "/results" + "?queryString=" + queryString + "&viewedFromUser=" + idViewed;
        if( opened != null )
            for( String s : opened )
                path += "&viewedFromUser=" + s;
        response.sendRedirect(path);
    }

    @Override
    public void destroy() {
        try {
            if( connection != null )
                connection.close();
        } catch (SQLException e) {
        }
    }
}
