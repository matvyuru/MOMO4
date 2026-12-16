package com.example.library.jms;

import java.io.Serializable;

public class AuditEvent implements Serializable {
    private String entityType;
    private Integer entityId;
    private String action;
    private String details;

    public AuditEvent() {}

    public AuditEvent(String entityType, Integer entityId, String action, String details) {
        this.entityType = entityType;
        this.entityId = entityId;
        this.action = action;
        this.details = details;
    }

    public String getEntityType() { return entityType; }
    public void setEntityType(String entityType) { this.entityType = entityType; }
    public Integer getEntityId() { return entityId; }
    public void setEntityId(Integer entityId) { this.entityId = entityId; }
    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }
    public String getDetails() { return details; }
    public void setDetails(String details) { this.details = details; }
}