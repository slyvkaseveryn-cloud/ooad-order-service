package ua.edu.ucu.apps.orders.order;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;
import ua.edu.ucu.apps.orders.delivery.Delivery;
import ua.edu.ucu.apps.orders.payment.Payment;

/**
 * Context for two strategies (payment, delivery) and the subject for observers.
 * The order does not know which payment or delivery it uses, nor who listens to it.
 */
public class Order {
    private static final AtomicLong NEXT_ID = new AtomicLong(1);

    private final long id = NEXT_ID.getAndIncrement();
    private final List<Item> items = new ArrayList<>();
    private final List<OrderObserver> observers = new ArrayList<>();
    private Payment payment;
    private Delivery delivery;
    private OrderStatus status = OrderStatus.NEW;
    private String trackingNote;

    public long getId() {
        return id;
    }

    public void addItem(Item item) {
        if (item == null) {
            throw new IllegalArgumentException("item must not be null");
        }
        items.add(item);
    }

    public void removeItem(Item item) {
        items.remove(item);
    }

    public List<Item> getItems() {
        return List.copyOf(items);
    }

    public void setPaymentStrategy(Payment payment) {
        if (payment == null) {
            throw new IllegalArgumentException("payment must not be null");
        }
        this.payment = payment;
    }

    public void setDeliveryStrategy(Delivery delivery) {
        if (delivery == null) {
            throw new IllegalArgumentException("delivery must not be null");
        }
        this.delivery = delivery;
    }

    public double calculateTotalPrice() {
        double total = 0;
        for (Item item : items) {
            total += item.price();
        }
        return total;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public String getTrackingNote() {
        return trackingNote;
    }

    public void subscribe(OrderObserver observer) {
        if (observer == null) {
            throw new IllegalArgumentException("observer must not be null");
        }
        if (!observers.contains(observer)) {
            observers.add(observer);
        }
    }

    public void unsubscribe(OrderObserver observer) {
        observers.remove(observer);
    }

    private void changeStatus(OrderStatus newStatus) {
        status = newStatus;
        for (OrderObserver observer : List.copyOf(observers)) {
            observer.update(this, newStatus);
        }
    }

    /** Pays, then delivers, notifying observers of each status. Returns false if the payment is declined. */
    public boolean processOrder() {
        if (payment == null || delivery == null) {
            throw new IllegalStateException("set both the payment and the delivery strategy first");
        }
        if (items.isEmpty()) {
            throw new IllegalStateException("the order has no items");
        }
        if (!payment.pay(calculateTotalPrice())) {
            changeStatus(OrderStatus.PAYMENT_FAILED);
            return false;
        }
        changeStatus(OrderStatus.PAID);
        trackingNote = delivery.deliver(getItems());
        changeStatus(OrderStatus.SHIPPED);
        return true;
    }
}
