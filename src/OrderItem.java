public class OrderItem {
    private Product product;
    private int quantity;
    private double totalPrice;

    public OrderItem(Product product, int quantity) {
        this.product = product;
        this.quantity = quantity;
        this.totalPrice = product.getPrice() * quantity;
    }

    public void displayOrderItem() {
        System.out.printf("%-25s x%-3d $%-8.2f = $%-10.2f%n",
                product.getName(), quantity, product.getPrice(), totalPrice);
    }

    // Getters
    public Product getProduct() { return product; }
    public int getQuantity() { return quantity; }
    public double getTotalPrice() { return totalPrice; }
}

