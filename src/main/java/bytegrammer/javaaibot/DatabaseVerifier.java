package bytegrammer.javaaibot;
import org.restlet.Request;
import org.restlet.Response;
import org.restlet.data.Status;
import org.restlet.security.Verifier;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class DatabaseVerifier implements Verifier {

    private final String dbUrl;
    private final String dbUser;   // optional, for Derby connection if needed
    private final String dbPassword;

    // Example: jdbc:derby:memory:myDB;create=true  or  jdbc:derby:/path/to/myDB
    public DatabaseVerifier(String dbUrl, String dbUser, String dbPassword) {
        this.dbUrl = dbUrl;
        this.dbUser = dbUser;
        this.dbPassword = dbPassword;

        // Load Derby embedded driver (optional in newer JDBC, but safe to keep)
//        try {
//            Class.forName("org.apache.derby.jdbc.EmbeddedDriver");
//        } catch (ClassNotFoundException e) {
//            throw new RuntimeException("Derby driver not found", e);
//        }
    }

    @Override
    public int verify(Request request, Response response) {
        if (request.getChallengeResponse() == null) {
            return RESULT_MISSING;
        }

        String identifier = request.getChallengeResponse().getIdentifier();
        char[] secret = request.getChallengeResponse().getSecret();

        if (identifier == null || secret == null) {
            return RESULT_MISSING;
        }

        // Convert char[] to String for comparison (do NOT store passwords in plain text in production!)
        String password = new String(secret);

        try (Connection conn = getConnection()) {
            // Adjust table/column names to your schema
            String sql = "SELECT password FROM users WHERE username = ?";
            
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, identifier);
                
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        String storedPassword = rs.getString("password");
                        
                        // Simple plain-text comparison (for demo only!)
                        // In real apps: use BCrypt, PBKDF2, Argon2, etc.
                        if (storedPassword != null && storedPassword.equals(password)) {
                            // Optional: you can set roles here if using Enroler later
                            return RESULT_VALID;
                        }
                    }
                }
            }
        } catch (SQLException e) {
            // Log properly in production
            e.printStackTrace();
            return RESULT_INVALID;
        }

        return RESULT_INVALID;
    }

    private Connection getConnection() throws SQLException {
        if (dbUser != null && !dbUser.isEmpty()) {
            return DriverManager.getConnection(dbUrl, dbUser, dbPassword);
        } else {
            return DriverManager.getConnection(dbUrl);
        }
    }
}