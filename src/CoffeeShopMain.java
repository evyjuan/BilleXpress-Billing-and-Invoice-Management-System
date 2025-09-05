import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class CoffeeShopMain {
    private static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        System.out.println("☕ Welcome to Coffee Shop Ordering System ☕");

        // Login/Signup Menu
        if (!loginOrSignup()) {
            System.out.println("Access denied. Goodbye!");
            return;
        }

        // Main Menu Loop
        mainMenu();

        // Close resources
        DatabaseConnection.closeConnection();
        scanner.close();
        System.out.println("Thank you for using Coffee Shop System!");
    }

    private static boolean loginOrSignup() {
        while (true) {
            System.out.println("\n" + "=".repeat(40));
            System.out.println("     COFFEE SHOP ACCESS PORTAL");
            System.out.println("=".repeat(40));
            System.out.println("1. Admin Login");
            System.out.println("2. Admin Signup");
            System.out.println("3. Exit");
            System.out.println("=".repeat(40));
            System.out.print("Choose an option (1-3): ");

            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    if (adminLogin()) {
                        return true;
                    }
                    break;
                case "2":
                    adminSignup();
                    break;
                case "3":
                    return false;
                default:
                    System.out.println("Invalid option. Please choose 1-3.");
            }
        }
    }

    private static boolean adminLogin() {
        System.out.println("\n" + "=".repeat(40));
        System.out.println("           ADMIN LOGIN");
        System.out.println("=".repeat(40));

        for (int attempts = 0; attempts < 3; attempts++) {
            System.out.print("Enter admin username: ");
            String username = scanner.nextLine().trim();

            System.out.print("Enter admin password: ");
            String pass = scanner.nextLine().trim();

            if (Login.authenticate(username, pass)) {
                System.out.println("✓ Login successful! Welcome, " + username + "!");
                return true;
            } else {
                System.out.println("✗ Invalid credentials. " + (2 - attempts) + " attempts remaining.");
            }
        }

        return false;
    }

    private static void adminSignup() {
        System.out.println("\n" + "=".repeat(40));
        System.out.println("           ADMIN SIGNUP");
        System.out.println("=".repeat(40));

        try {
            System.out.print("Enter new admin username: ");
            String username = scanner.nextLine().trim();

            if (username.isEmpty()) {
                System.out.println("Username cannot be empty!");
                return;
            }

            if (username.length() < 3) {
                System.out.println("Username must be at least 3 characters long!");
                return;
            }

            System.out.print("Enter new admin password: ");
            String pass = scanner.nextLine().trim();

            if (pass.isEmpty()) {
                System.out.println("Password cannot be empty!");
                return;
            }

            if (pass.length() < 6) {
                System.out.println("Password must be at least 6 characters long!");
                return;
            }

            System.out.print("Confirm password: ");
            String confirmPass = scanner.nextLine().trim();

            if (!pass.equals(confirmPass)) {
                System.out.println("Passwords do not match!");
                return;
            }

            if (Login.createAdmin(username, pass)) {
                System.out.println("✓ Admin account created successfully!");
                System.out.println("You can now login with your new credentials.");
            } else {
                System.out.println("✗ Failed to create admin account!");
                System.out.println("Username may already exist. Please try a different username.");
            }

        } catch (Exception e) {
            System.out.println("An error occurred during signup: " + e.getMessage());
        }
    }

    private static void mainMenu() {
        while (true) {
            System.out.println("\n" + "=".repeat(50));
            System.out.println("         COFFEE SHOP MAIN MENU");
            System.out.println("=".repeat(50));
            System.out.println("1. View Product Menu");
            System.out.println("2. Process Customer Order");
            System.out.println("3. Menu Management (CRUD)");
            System.out.println("4. Exit");
            System.out.println("=".repeat(50));
            System.out.print("Choose an option (1-4): ");

            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    displayProductMenu();
                    break;
                case "2":
                    processCustomerOrder();
                    break;
                case "3":
                    menuManagement();
                    break;
                case "4":
                    return;
                default:
                    System.out.println("Invalid option. Please choose 1-4.");
            }
        }
    }

    private static void displayProductMenu() {
        System.out.println("\n" + "=".repeat(60));
        System.out.println("                 COFFEE MENU");
        System.out.println("=".repeat(60));
        System.out.printf("%-4s %-25s %-10s %s%n", "ID", "Product Name", "Price", "Stock");
        System.out.println("-".repeat(60));

        List<Product> products = Product.getAllProducts();
        if (products.isEmpty()) {
            System.out.println("No products available.");
        } else {
            for (Product product : products) {
                product.displayProduct();
            }
        }
        System.out.println("=".repeat(60));
    }

    private static void processCustomerOrder() {
        List<OrderItem> orderItems = new ArrayList<>();
        double subtotal = 0.0;

        System.out.println("\n" + "=".repeat(50));
        System.out.println("         PROCESS CUSTOMER ORDER");
        System.out.println("=".repeat(50));

        while (true) {
            displayProductMenu();

            System.out.print("\nEnter product ID (0 to finish ordering): ");
            String input = scanner.nextLine().trim();

            if (input.equals("0")) {
                break;
            }

            try {
                int productId = Integer.parseInt(input);
                Product product = Product.getProductById(productId);

                if (product == null) {
                    System.out.println("Product not found!");
                    continue;
                }

                System.out.print("Enter quantity: ");
                int quantity = Integer.parseInt(scanner.nextLine().trim());

                if (quantity <= 0) {
                    System.out.println("Invalid quantity!");
                    continue;
                }

                if (quantity > product.getStock()) {
                    System.out.println("Insufficient stock! Available: " + product.getStock());
                    continue;
                }

                // Add to order
                OrderItem orderItem = new OrderItem(product, quantity);
                orderItems.add(orderItem);
                subtotal += orderItem.getTotalPrice();

                // Update stock
                Product.updateStock(productId, product.getStock() - quantity);

                System.out.println("✓ Added to order: " + product.getName() + " x" + quantity);

            } catch (NumberFormatException e) {
                System.out.println("Invalid input! Please enter a valid number.");
            }
        }

        if (orderItems.isEmpty()) {
            System.out.println("No items ordered.");
            return;
        }

        // Process discount
        System.out.print("\nDoes customer have a discount? (y/n): ");
        String hasDiscount = scanner.nextLine().trim().toLowerCase();

        double discountPercent = 0.0;
        if (hasDiscount.equals("y") || hasDiscount.equals("yes")) {
            System.out.print("Enter discount percentage (0-100): ");
            try {
                discountPercent = Double.parseDouble(scanner.nextLine().trim());
                if (discountPercent < 0 || discountPercent > 100) {
                    System.out.println("Invalid discount! Setting to 0%");
                    discountPercent = 0.0;
                }
            } catch (NumberFormatException e) {
                System.out.println("Invalid discount! Setting to 0%");
                discountPercent = 0.0;
            }
        }

        // Display invoice
        displayInvoice(orderItems, subtotal, discountPercent);

        // Record sale
        double finalTotal = subtotal * (1 - discountPercent / 100);
        if (Sales.recordSale(orderItems, discountPercent, finalTotal)) {
            System.out.println("✓ Sale recorded successfully!");
        } else {
            System.out.println("✗ Error recording sale!");
        }
    }

    private static void displayInvoice(List<OrderItem> orderItems, double subtotal, double discountPercent) {
        System.out.println("\n" + "=".repeat(60));
        System.out.println("                    INVOICE");
        System.out.println("=".repeat(60));
        System.out.printf("%-25s %-8s %-10s %s%n", "Item", "Qty", "Unit Price", "Total");
        System.out.println("-".repeat(60));

        for (OrderItem item : orderItems) {
            item.displayOrderItem();
        }

        System.out.println("-".repeat(60));
        System.out.printf("%-44s $%.2f%n", "Subtotal:", subtotal);

        if (discountPercent > 0) {
            double discountAmount = subtotal * (discountPercent / 100);
            System.out.printf("%-44s %.1f%% (-$%.2f)%n", "Discount:", discountPercent, discountAmount);
        }

        double finalTotal = subtotal * (1 - discountPercent / 100);
        System.out.printf("%-44s $%.2f%n", "FINAL TOTAL:", finalTotal);
        System.out.println("=".repeat(60));
    }

    private static void menuManagement() {
        while (true) {
            System.out.println("\n" + "=".repeat(50));
            System.out.println("           MENU MANAGEMENT (CRUD)");
            System.out.println("=".repeat(50));
            System.out.println("1. Create New Menu Item");
            System.out.println("2. Read/View All Menu Items");
            System.out.println("3. Update Menu Item");
            System.out.println("4. Delete Menu Item");
            System.out.println("5. Back to Main Menu");
            System.out.println("=".repeat(50));
            System.out.print("Choose an option (1-5): ");

            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    createMenuItem();
                    break;
                case "2":
                    displayProductMenu();
                    break;
                case "3":
                    updateMenuItem();
                    break;
                case "4":
                    deleteMenuItem();
                    break;
                case "5":
                    return;
                default:
                    System.out.println("Invalid option. Please choose 1-5.");
            }
        }
    }

    private static void createMenuItem() {
        System.out.println("\n" + "=".repeat(50));
        System.out.println("           CREATE NEW MENU ITEM");
        System.out.println("=".repeat(50));

        try {
            System.out.print("Enter product name: ");
            String name = scanner.nextLine().trim();

            if (name.isEmpty()) {
                System.out.println("Product name cannot be empty!");
                return;
            }

            System.out.print("Enter price: $");
            double price = Double.parseDouble(scanner.nextLine().trim());

            if (price <= 0) {
                System.out.println("Price must be greater than 0!");
                return;
            }

            System.out.print("Enter initial stock quantity: ");
            int stock = Integer.parseInt(scanner.nextLine().trim());

            if (stock < 0) {
                System.out.println("Stock cannot be negative!");
                return;
            }

            if (Product.createProduct(name, price, stock)) {
                System.out.println("✓ Menu item created successfully!");
                System.out.printf("Added: %s - $%.2f (Stock: %d)%n", name, price, stock);
            } else {
                System.out.println("✗ Failed to create menu item!");
            }

        } catch (NumberFormatException e) {
            System.out.println("Invalid input! Please enter valid numbers for price and stock.");
        }
    }

    private static void updateMenuItem() {
        System.out.println("\n" + "=".repeat(50));
        System.out.println("           UPDATE MENU ITEM");
        System.out.println("=".repeat(50));

        displayProductMenu();

        try {
            System.out.print("Enter product ID to update: ");
            int id = Integer.parseInt(scanner.nextLine().trim());

            Product existingProduct = Product.getProductById(id);
            if (existingProduct == null) {
                System.out.println("Product not found!");
                return;
            }

            System.out.println("Current details:");
            existingProduct.displayProduct();
            System.out.println();

            System.out.print("Enter new product name (current: " + existingProduct.getName() + "): ");
            String name = scanner.nextLine().trim();
            if (name.isEmpty()) {
                name = existingProduct.getName();
            }

            System.out.print("Enter new price (current: $" + existingProduct.getPrice() + "): $");
            String priceInput = scanner.nextLine().trim();
            double price = priceInput.isEmpty() ? existingProduct.getPrice() : Double.parseDouble(priceInput);

            if (price <= 0) {
                System.out.println("Price must be greater than 0!");
                return;
            }

            System.out.print("Enter new stock quantity (current: " + existingProduct.getStock() + "): ");
            String stockInput = scanner.nextLine().trim();
            int stock = stockInput.isEmpty() ? existingProduct.getStock() : Integer.parseInt(stockInput);

            if (stock < 0) {
                System.out.println("Stock cannot be negative!");
                return;
            }

            if (Product.updateProduct(id, name, price, stock)) {
                System.out.println("✓ Menu item updated successfully!");
                System.out.printf("Updated: %s - $%.2f (Stock: %d)%n", name, price, stock);
            } else {
                System.out.println("✗ Failed to update menu item!");
            }

        } catch (NumberFormatException e) {
            System.out.println("Invalid input! Please enter valid numbers.");
        }
    }

    private static void deleteMenuItem() {
        System.out.println("\n" + "=".repeat(50));
        System.out.println("           DELETE MENU ITEM");
        System.out.println("=".repeat(50));

        displayProductMenu();

        try {
            System.out.print("Enter product ID to delete: ");
            int id = Integer.parseInt(scanner.nextLine().trim());

            Product product = Product.getProductById(id);
            if (product == null) {
                System.out.println("Product not found!");
                return;
            }

            System.out.println("Product to delete:");
            product.displayProduct();

            System.out.print("Are you sure you want to delete this item? (y/n): ");
            String confirm = scanner.nextLine().trim().toLowerCase();

            if (confirm.equals("y") || confirm.equals("yes")) {
                if (Product.deleteProduct(id)) {
                    System.out.println("✓ Menu item deleted successfully!");
                } else {
                    System.out.println("✗ Failed to delete menu item!");
                }
            } else {
                System.out.println("Delete operation cancelled.");
            }

        } catch (NumberFormatException e) {
            System.out.println("Invalid input! Please enter a valid product ID.");
        }
    }
}

