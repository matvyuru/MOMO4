package com.example.library.jms;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.stereotype.Component;

@Component
public class AuditMessageSender {

    @Autowired
    private JmsTemplate jmsTemplate;

    public void send(AuditEvent event) {
        jmsTemplate.convertAndSend("audit.queue", event);
        jmsTemplate.convertAndSend("notification.queue", event);
    }
}