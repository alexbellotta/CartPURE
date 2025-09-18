package it.polimi.tiw.controller;
import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import javax.servlet.UnavailableException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.WebContext;
import org.thymeleaf.web.servlet.JavaxServletWebApplication;
import it.polimi.tiw.beans.Product;
import it.polimi.tiw.beans.User;
import it.polimi.tiw.dao.ProductDAO;
import it.polimi.tiw.utils.ConnectionInitializer;
import it.polimi.tiw.utils.TemplateInitializer;

@WebServlet("/home")
public class Home extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private TemplateEngine templateEngine;
    private JavaxServletWebApplication application;
    private Connection connection;
    
    @Override
    public void init() throws UnavailableException{
    	this.application = JavaxServletWebApplication.buildApplication(getServletContext());
        this.templateEngine = TemplateInitializer.getTemplateEngine(this.application);
        this.connection = ConnectionInitializer.getConnection(getServletContext());
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException{
        List<Product> toView;
        final WebContext ctx = new WebContext(this.application.buildExchange(request, response), request.getLocale());
        User user = (User)request.getSession(false).getAttribute("user");
        ProductDAO dao = new ProductDAO(connection);
        try {
            toView = dao.getFiveProducts(user.getEmail());
        } catch (SQLException e) {
        	e.printStackTrace();
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Error selecting 5 products to show.");
            return;
        }
        ctx.setVariable("products", toView);
        response.setCharacterEncoding("UTF-8");
        try {
        	this.templateEngine.process("home", ctx, response.getWriter());
        } catch (Throwable e) {
        	e.printStackTrace();
        	response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Not able to elaborate Home page thymeleaf template.");
        	return;
        }

    }
    
    @Override
    public void destroy() {
        try {
            if( connection != null )
                connection.close();
        } catch (SQLException e) {
        	e.printStackTrace();
        }
    }

}
