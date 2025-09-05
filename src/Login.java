import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class Login {
    private String username;
    private String pass;

    public Login(String username, String pass) {
        this.username = username;
        this.pass = pass;
    }

    public static boolean authenticate(String username, String pass) {
        String query = "SELECT * FROM login WHERE username = ? AND pass = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement stmt = connection.prepareStatement(query)) {

            stmt.setString(1, username);
            stmt.setString(2, pass);

            ResultSet rs = stmt.executeQuery();
            return rs.next();

        } catch (SQLException e) {
            System.err.println("Authentication error: " + e.getMessage());
            return false;
        }
    }

    public static boolean createAdmin(String username, String pass) {
        // Check if username already exists
        if (usernameExists(username)) {
            return false;
        }

        String query = "INSERT INTO login (username, pass) VALUES (?, ?)";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement stmt = connection.prepareStatement(query)) {

            stmt.setString(1, username);
            stmt.setString(2, pass);

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println("Error creating admin: " + e.getMessage());
            return false;
        }
    }

    private static boolean usernameExists(String username) {
        String query = "SELECT COUNT(*) FROM login WHERE username = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement stmt = connection.prepareStatement(query)) {

            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1) > 0;
            }

        } catch (SQLException e) {
            System.err.println("Error checking username: " + e.getMessage());
        }

        return false;
    }

    public String getUsername() {
        return username;
    }
}
