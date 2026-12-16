package com.example.library.jms;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

@Component
public class NotificationListener {

    @Autowired
    private JavaMailSender mailSender;

    @JmsListener(destination = "notification.queue")
    public void handle(AuditEvent event) {
        if (event == null) return;

        // Условие: уведомлять только при добавлении или удалении книги
        if (!"Book".equals(event.getEntityType())) return;
        if (!"INSERT".equals(event.getAction()) && !"DELETE".equals(event.getAction())) return;

        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom("c0untryhome@yandex.ru");
        message.setTo("c0untryhome@yandex.ru");
        message.setSubject("Изменение книги: " + event.getAction());
        message.setText("ID: " + event.getEntityId() + "\n" + event.getDetails());
        mailSender.send(message);
    }
}