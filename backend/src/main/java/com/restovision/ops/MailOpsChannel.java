package com.restovision.ops;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

/** Prévient l'éditeur par e-mail, à l'adresse OPS_EMAIL, avec le serveur d'envoi des rapports. */
@Component
public class MailOpsChannel implements OpsChannel {
    private final ObjectProvider<JavaMailSender> senders;
    private final String host;
    private final String from;
    private final String to;

    public MailOpsChannel(ObjectProvider<JavaMailSender> senders, @Value("${spring.mail.host:}") String host,
                          @Value("${restovision.mail.from:RestoVision <rapport@restovision.local>}") String from,
                          @Value("${restovision.ops.email:}") String to) {
        this.senders = senders;
        this.host = host;
        this.from = from;
        this.to = to;
    }

    @Override
    public boolean isConfigured() {
        return !to.isBlank() && !host.isBlank() && senders.getIfAvailable() != null;
    }

    @Override
    public void send(String subject, String text) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(from);
        message.setTo(to.split("\\s*,\\s*"));
        message.setSubject(subject);
        message.setText(text);
        senders.getObject().send(message);
    }
}
