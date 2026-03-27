package bytegrammer.javaaibot;


import org.apache.derby.tools.ij;
import java.io.InputStream; 
import java.io.FileInputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

import org.restlet.Component;
import org.restlet.data.ChallengeScheme;
import org.restlet.data.Protocol;
import org.restlet.routing.Router;
import org.restlet.security.ChallengeAuthenticator;
import org.restlet.security.MapVerifier;

import bytegrammer.javaaibot.handler.MainPageHandler;
import bytegrammer.javaaibot.handler.ChatbotHandler;

public class Application {
	private static String DERBY_URL = "jdbc:derby:memory:authDB;create=true";

	public static void main(String[] args) {
		System.out.println("Hello Restlet!");
		
		initDB();
		
		final Component component = new Component();
		component.getServers().add(Protocol.HTTP, 8081);
		
		final Router router = new Router(component.getContext().createChildContext());

		router.attach("/", new MainPageHandler());
		
		ChatbotHandler chatbotHandler = new ChatbotHandler();
		
		// Guard the restlet with BASIC authentication.
		ChallengeAuthenticator guard = new ChallengeAuthenticator(null, ChallengeScheme.HTTP_BASIC, "testRealm");
		
		
		DatabaseVerifier dbVerifier = new DatabaseVerifier(DERBY_URL, null, null);  // null user/pass if not needed for connection

		guard.setVerifier(dbVerifier);
		

		guard.setNext(chatbotHandler);
		
		
		router.attach("/chatbot", guard);
		
	
		

		component.getDefaultHost().attach(router);			


		try {
			component.start();
		} catch (Exception e) {
			e.printStackTrace();
		}
	}


	
	private static void initDB() {

		
	    String scriptPath = System.getenv("DB_INIT_SCRIPT"); // configurable!

	    if (scriptPath == null) {
	        throw new RuntimeException("DB_INIT_SCRIPT env variable not set");
	    }

	    try (Connection conn = DriverManager.getConnection(DERBY_URL);
	         InputStream scriptStream = new FileInputStream(scriptPath)) {

	        ij.runScript(
	            conn,
	            scriptStream,
	            "UTF-8",
	            System.out,
	            "UTF-8"
	        );

	    } catch (SQLException e) {
	        if (!"X0Y32".equals(e.getSQLState())) {
	            e.printStackTrace();
	        }
	    } catch (Exception e) {
	        e.printStackTrace();
	    }
	}
}
