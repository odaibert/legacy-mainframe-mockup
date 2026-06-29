package com.example.legacy.mail;

import java.util.Date;

import javax.mail.Message;
import javax.mail.MessagingException;
import javax.mail.Session;
import javax.mail.Transport;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;

/**
 * Sends mail with the real {@code javax.mail} API using the {@link Session}
 * supplied by the Liberty mail provider (the WAS built-in mail provider
 * equivalent). Transport is routed to the PSPC mailhub (GreenMail SMTP).
 */
public class MailService {

    private final Session session;

    public MailService(Session session) {
        this.session = session;
    }

    public void send(String to, String subject, String body) throws MessagingException {
        MimeMessage message = new MimeMessage(session);

        String from = session.getProperty("mail.from");
        if (from == null || from.trim().isEmpty()) {
            from = "legacyapp@pspc.local";
        }
        message.setFrom(new InternetAddress(from));
        message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(to, false));
        message.setSubject(subject);
        message.setText(body == null ? "" : body);
        message.setSentDate(new Date());

        Transport.send(message);
    }
}
