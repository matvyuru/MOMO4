package com.example.library.jms;
import com.example.library.repository.AuditLogRepository;
import com.example.library.entity.AuditLog;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.stereotype.Component;

@Component
public class AuditListener {

    @Autowired
    private AuditLogRepository auditLogRepository;

    @JmsListener(destination = "audit.queue")
    public void handle(AuditEvent event) {
        if (event == null || event.getEntityType() == null || event.getAction() == null) {
            return;
        }
        AuditLog log = new AuditLog(
                event.getEntityType(),
                event.getEntityId(),
                event.getAction(),
                event.getDetails()
        );
        auditLogRepository.save(log);
    }
}