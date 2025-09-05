
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.List;

public class Sales {

    public static boolean recordSale(List<OrderItem> orderItems, double discountPercent, double totalAmount) {
        String query = "INSERT INTO sales (item_name, quantity, price_per_unit, discount_percent, total_price, sale_timestamp) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement stmt = connection.prepareStatement(query)) {

            connection.setAutoCommit(false); // Start transaction

            for (OrderItem item : orderItems) {
                stmt.setString(1, item.getProduct().getName());
                stmt.setInt(2, item.getQuantity());
                stmt.setDouble(3, item.getProduct().getPrice());
                stmt.setDouble(4, discountPercent);
                stmt.setDouble(5, item.getTotalPrice() * (1 - discountPercent / 100));
                stmt.setTimestamp(6, new Timestamp(System.currentTimeMillis()));

                stmt.addBatch();
            }

            stmt.executeBatch();
            connection.commit();
            connection.setAutoCommit(true);

            return true;

        } catch (SQLException e) {
            System.err.println("Error recording sale: " + e.getMessage());
            return false;
        }
    }

    public static void displayDailySummary() {
        String countQuery = "SELECT COUNT(*) as total_sales FROM sales WHERE DATE(sale_timestamp) = CURDATE()";
        String sumQuery = "SELECT SUM(total_price) as total_amount FROM sales WHERE DATE(sale_timestamp) = CURDATE()";

        try (Connection connection = DatabaseConnection.getConnection()) {

            // Get total number of sales
            PreparedStatement countStmt = connection.prepareStatement(countQuery);
            ResultSet countRs = countStmt.executeQuery();
            int totalSales = 0;
            if (countRs.next()) {
                totalSales = countRs.getInt("total_sales");
            }

            // Get total amount
            PreparedStatement sumStmt = connection.prepareStatement(sumQuery);
            ResultSet sumRs = sumStmt.executeQuery();
            double totalAmount = 0.0;
            if (sumRs.next()) {
                totalAmount = sumRs.getDouble("total_amount");
            }

            System.out.println("\n" + "=".repeat(50));
            System.out.println("           DAILY SALES SUMMARY");
            System.out.println("=".repeat(50));
            System.out.printf("Total Number of Sales Today: %d%n", totalSales);
            System.out.printf("Total Amount Earned Today: $%.2f%n", totalAmount);
            System.out.println("=".repeat(50));

        } catch (SQLException e) {
            System.err.println("Error fetching daily summary: " + e.getMessage());
        }
    }
}
