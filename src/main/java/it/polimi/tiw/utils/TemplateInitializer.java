package it.polimi.tiw.utils;

import org.thymeleaf.TemplateEngine;
import org.thymeleaf.templatemode.TemplateMode;
import org.thymeleaf.templateresolver.WebApplicationTemplateResolver;
import org.thymeleaf.web.servlet.JavaxServletWebApplication;

/**
 * Class to handle thymeleaf template initialization.
 * 
 * @author Alessandro Bellotta
 *
 */
public abstract class TemplateInitializer {
	
	/**
	 * Getter for retrieving parameters value to initialize thymeleaf template.
	 *  
	 * @param application
	 * @return
	 */
	public static TemplateEngine getTemplateEngine(JavaxServletWebApplication application){               
        WebApplicationTemplateResolver templateResolver = new WebApplicationTemplateResolver(application);
        templateResolver.setTemplateMode(TemplateMode.HTML);                                              
        templateResolver.setPrefix("WEB-INF/");                                                           
        templateResolver.setSuffix(".html");                                                              
        templateResolver.setCharacterEncoding("UTF-8");                                                   
        TemplateEngine templateEngine = new TemplateEngine();                                             
        templateEngine.setTemplateResolver(templateResolver);                                                                                                                                                  
        return templateEngine;                                                                            
    }                                                                                                     
}     
