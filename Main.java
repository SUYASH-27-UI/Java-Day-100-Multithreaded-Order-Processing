
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

class Order {
    private int orderId;
    private String product;
    private int quantity;

    public Order(int orderId, String product, int quantity) {
        this.orderId = orderId;
        this.product = product;
        this.quantity = quantity;
    }

    public int getOrderId() {
        return orderId;
    }

    public String getProduct() {
        return product;
    }

    public int getQuantity() {
        return quantity;
    }
}


class Inventory {
    private Map<String, Integer> stock = new ConcurrentHashMap<>();

    public Inventory() {
        stock.put("Laptop", 10);
        stock.put("Phone", 4);
        stock.put("Mouse", 10);
    }

    public boolean reserveStock(String product, int quantity) {
        AtomicBoolean reserved = new AtomicBoolean(false);

        stock.compute(product, (key, available) -> {
            if (available == null || quantity <= 0 || available < quantity) {
                return available;
            }

            reserved.set(true);
            return available - quantity;
        });

        return reserved.get();
    }

    public void displayStock() {
        System.out.println("\n===== REMAINING INVENTORY =====");

        for (Map.Entry<String, Integer> entry : stock.entrySet()) {
            System.out.println(
                entry.getKey() + ": " + entry.getValue()
            );
        }
    }
}


class OrderProcessor implements Runnable {
    private Order order;
    private Inventory inventory;

    public OrderProcessor(Order order, Inventory inventory) {
        this.order = order;
        this.inventory = inventory;
    }

    @Override
    public void run() {
        String threadName = Thread.currentThread().getName();

        System.out.println(
            threadName + " processing Order #" + order.getOrderId()
        );

        boolean successful = inventory.reserveStock(
            order.getProduct(),
            order.getQuantity()
        );

        if (successful) {
            System.out.println(
                "Order #" + order.getOrderId() +
                " SUCCESS: " + order.getQuantity() +
                " x " + order.getProduct()
            );
        } else {
            System.out.println(
                "Order #" + order.getOrderId() +
                " FAILED: Insufficient stock or invalid product."
            );
        }
    }
}


public class Main {
    public static void main(String[] args) {
        Inventory inventory = new Inventory();

        List<Order> orders = Arrays.asList(
            new Order(101, "Laptop", 5),
            new Order(102, "Phone", 3),
            new Order(103, "Laptop", 7),
            new Order(104, "Mouse", 4),
            new Order(105, "Phone", 2)
        );

        ExecutorService executor = Executors.newFixedThreadPool(3);

        System.out.println("===== ORDER PROCESSING SYSTEM =====");
        System.out.println("Total Orders: " + orders.size());

        for (Order order : orders) {
            executor.submit(new OrderProcessor(order, inventory));
        }

        executor.shutdown();

        try {
            if (!executor.awaitTermination(30, TimeUnit.SECONDS)) {
                executor.shutdownNow();
                System.out.println("Processing timed out!");
            }
        } catch (InterruptedException e) {
            executor.shutdownNow();
            Thread.currentThread().interrupt();
            System.out.println("Processing interrupted!");
        }

        if (executor.isTerminated()) {
            System.out.println("\nAll order tasks completed.");
            inventory.displayStock();
        }
    }
}
