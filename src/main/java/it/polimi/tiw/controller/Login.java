package it.polimi.tiw.controller;
import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import javax.servlet.UnavailableException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.WebContext;
import org.thymeleaf.web.servlet.JavaxServletWebApplication;
import it.polimi.tiw.beans.User;
import it.polimi.tiw.dao.UserDAO;
import it.polimi.tiw.utils.*;

@WebServlet("/login")
public class Login extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private TemplateEngine templateEngine;
    private JavaxServletWebApplication application;
    private Connection connection;

    public void init() throws UnavailableException {
        this.application = JavaxServletWebApplication.buildApplication(getServletContext());
        this.templateEngine = TemplateInitializer.getTemplateEngine(this.application);
        this.connection = ConnectionInitializer.getConnection(getServletContext());
    }

    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
    	final WebContext ctx = new WebContext(this.application.buildExchange(request, response), request.getLocale());
        request.setCharacterEncoding("UTF-8");
        if( request.getParameter("error") != null ) {
            ctx.setVariable("error", true);
        }
        response.setCharacterEncoding("UTF-8");
        this.templateEngine.process("login", ctx, response.getWriter());
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
    	String path;
    	User user;
        request.setCharacterEncoding("UTF-8");
        String email = request.getParameter("email");
        String password = request.getParameter("password");
        if( ( email == null ) || email.isEmpty() || ( password == null ) || password.isEmpty() ){
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Email and password cannot be empty.");
            return;
        }
        UserDAO userDAO = new UserDAO(connection);
        user = null;
        try {
            if( UserDAO.isEmailValid(email) && userDAO.isAlreadyRegistered(email) )
            	user = userDAO.getUser(email, password);
        } catch (SQLException e) {
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Error checking credentials.");
            return;
        }
        if( user == null )
            path = getServletContext().getContextPath() + "/login?error=true";
        else {
            request.getSession().setAttribute("user", user);
            path = getServletContext().getContextPath() + "/home";
        }
        response.sendRedirect(path);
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
