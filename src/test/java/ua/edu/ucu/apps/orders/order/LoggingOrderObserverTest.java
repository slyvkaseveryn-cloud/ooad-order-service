package ua.edu.ucu.apps.orders.order;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;
import ua.edu.ucu.apps.orders.delivery.PostDeliveryStrategy;
import ua.edu.ucu.apps.orders.payment.PayPalPaymentStrategy;

/** Our own observer, added without changing Order. */
class LoggingOrderObserverTest {

    @Test
    void logsEveryStatusChange() {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        Order order = new Order();
        order.addItem(new Item("Rose", 25));
        order.setPaymentStrategy(new PayPalPaymentStrategy("a@b.ua"));
        order.setDeliveryStrategy(new PostDeliveryStrategy());
        order.subscribe(new LoggingOrderObserver(new PrintStream(bytes, true, StandardCharsets.UTF_8)));
        order.processOrder();
        String log = bytes.toString(StandardCharsets.UTF_8);
        assertTrue(log.contains("#" + order.getId() + " -> PAID"), log);
        assertTrue(log.contains("-> SHIPPED"), log);
    }
}
