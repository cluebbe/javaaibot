package bytegrammer.javaaibot;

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
//		// Instantiates a Verifier of identifier/secret couples based on a simple Map.
//		MapVerifier mapVerifier = new MapVerifier();
//		// Load a single static login/secret pair.
//		mapVerifier.getLocalSecrets().put("carlos", "secret".toCharArray());
//		guard.setVerifier(mapVerifier);
		
		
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
		// Example initialization code (run once)
		try (Connection conn = DriverManager.getConnection(DERBY_URL);
		     Statement stmt = conn.createStatement()) {
		    
		    stmt.executeUpdate(
		        "CREATE TABLE users (" +
		        "    username VARCHAR(50) PRIMARY KEY," +
		        "    password VARCHAR(255) NOT NULL" +
		        ")"
		    );
		    
		    // Insert test user (plain text for demo!)
		    stmt.executeUpdate(
		        "INSERT INTO users (username, password) VALUES ('carlos', 'secret')"
		    );
		    
		} catch (SQLException e) {
		    // Table may already exist -> ignore or handle
		    if (!e.getSQLState().equals("X0Y32")) {  // Derby "table already exists" code
		        e.printStackTrace();
		    }
		}
		
	}
}
