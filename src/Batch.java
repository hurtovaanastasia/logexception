public class Batch {
    int price;
    int quantity;
    char type;

    Batch(int price, int quantity, char type) {
        this.price = price;
        this.quantity = quantity;
        this.type = type;
    }

    @Override
    public String toString() {
        return String.format("%d %d %c", price, quantity, type);
    }
}
