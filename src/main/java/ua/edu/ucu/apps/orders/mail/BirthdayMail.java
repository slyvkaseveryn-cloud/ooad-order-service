package ua.edu.ucu.apps.orders.mail;

/** A birthday greeting from the flower shop. */
public class BirthdayMail implements MailTemplate {
    @Override
    public Mail create(Client client) {
        String body = MailTemplate.greeting(client) + "\n\n"
                + "Happy birthday from all of us at the flower shop! "
                + "Come by this week for a bouquet with a 20% discount.\n";
        return new Mail(client.getEmail(), "Happy birthday, " + client.getName() + "!", body);
    }
}
