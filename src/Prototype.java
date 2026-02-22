import java.util.*;

interface Prototype<T> {
    T deepClone();
}

class Product implements Prototype<Product> {
    private String id;
    private String name;
    private double price;
    private int quantity;

    public Product(String id, String name, double price, int quantity) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.quantity = quantity;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public double getTotalPrice() {
        return price * quantity;
    }

    public Product deepClone() {
        return new Product(id, name, price, quantity);
    }

    public String toString() {
        return String.format("%s x%d - %.0f,00 тг", name, quantity, getTotalPrice());
    }
}

class Discount implements Prototype<Discount> {
    private String code;
    private double percentage;
    private String description;

    public Discount(String code, double percentage, String description) {
        this.code = code;
        this.percentage = percentage;
        this.description = description;
    }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public double getPercentage() { return percentage; }
    public void setPercentage(double percentage) { this.percentage = percentage; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Discount deepClone() {
        return new Discount(code, percentage, description);
    }

    public String toString() {
        return String.format("%s (скидка %.0f%%)", description, percentage);
    }
}

class Order implements Prototype<Order> {
    private String orderId;
    private String customerName;
    private String customerEmail;
    private String deliveryAddress;
    private double deliveryCost;
    private String paymentMethod;
    private List<Product> products;
    private List<Discount> discounts;
    private Date orderDate;
    private String status;

    public Order() {
        this.products = new ArrayList<>();
        this.discounts = new ArrayList<>();
        this.orderDate = new Date();
        this.status = "Новый";
    }

    public String getOrderId() { return orderId; }
    public void setOrderId(String orderId) { this.orderId = orderId; }
    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }
    public String getCustomerEmail() { return customerEmail; }
    public void setCustomerEmail(String customerEmail) { this.customerEmail = customerEmail; }
    public String getDeliveryAddress() { return deliveryAddress; }
    public void setDeliveryAddress(String deliveryAddress) { this.deliveryAddress = deliveryAddress; }
    public double getDeliveryCost() { return deliveryCost; }
    public void setDeliveryCost(double deliveryCost) { this.deliveryCost = deliveryCost; }
    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }
    public List<Product> getProducts() { return products; }
    public List<Discount> getDiscounts() { return discounts; }
    public Date getOrderDate() { return orderDate; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public void addProduct(Product product) {
        products.add(product);
    }

    public void addDiscount(Discount discount) {
        discounts.add(discount);
    }

    public double calculateSubtotal() {
        double subtotal = 0;
        for (Product product : products) {
            subtotal += product.getTotalPrice();
        }
        return subtotal;
    }

    public double calculateTotal() {
        double total = calculateSubtotal() + deliveryCost;
        for (Discount discount : discounts) {
            total -= total * discount.getPercentage() / 100;
        }
        return total;
    }

    public Order deepClone() {
        Order clone = new Order();
        clone.orderId = this.orderId;
        clone.customerName = this.customerName;
        clone.customerEmail = this.customerEmail;
        clone.deliveryAddress = this.deliveryAddress;
        clone.deliveryCost = this.deliveryCost;
        clone.paymentMethod = this.paymentMethod;
        clone.orderDate = new Date(this.orderDate.getTime());
        clone.status = this.status;

        for (Product product : this.products) {
            clone.products.add(product.deepClone());
        }

        for (Discount discount : this.discounts) {
            clone.discounts.add(discount.deepClone());
        }

        return clone;
    }

    public void displayOrder() {
        System.out.println("\n=== ЗАКАЗ №" + orderId + " ===");
        System.out.println("Клиент: " + customerName + " (" + customerEmail + ")");
        System.out.println("Дата: " + orderDate);
        System.out.println("Статус: " + status);
        System.out.println("\nТовары:");
        for (Product product : products) {
            System.out.println("  " + product);
        }
        System.out.println("\nСумма: " + calculateSubtotal() + ".0 тг");
        System.out.println("Доставка: " + deliveryCost + ".0 тг");
        if (!discounts.isEmpty()) {
            System.out.println("Скидки:");
            for (Discount discount : discounts) {
                System.out.println("  " + discount);
            }
        }
        System.out.println("ИТОГО: " + calculateTotal() + " тг");
        System.out.println("Способ оплаты: " + paymentMethod);
        System.out.println("Адрес доставки: " + deliveryAddress);
        System.out.println("========================");
    }
}