package ua.edu.ucu.apps.orders.mail;

import ua.edu.ucu.apps.orders.order.Order;
import ua.edu.ucu.apps.orders.order.OrderObserver;
import ua.edu.ucu.apps.orders.order.OrderStatus;

/** Observer that e-mails the customer about every status change ("Order #7: SHIPPED"). */
public class EmailOrderNotifier implements OrderObserver {
    private final Client client;
    private final MailSender sender;

    public EmailOrderNotifier(Client client, MailSender sender) {
        if (client == null || sender == null) {
            throw new IllegalArgumentException("client and sender are required");
        }
        this.client = client;
        this.sender = sender;
    }

    @Override
    public void update(Order order, OrderStatus status) {
        String subject = "Order #" + order.getId() + ": " + status;
        StringBuilder body = new StringBuilder(MailTemplate.greeting(client)).append("\n\n")
                .append("Your order #").append(order.getId()).append(" is now ").append(status).append('.');
        if (order.getTrackingNote() != null && status == OrderStatus.SHIPPED) {
            body.append("\n").append(order.getTrackingNote());
        }
        sender.send(new Mail(client.getEmail(), subject, body.append('\n').toString()));
    }
}
