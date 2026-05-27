package com.example.promotion.service;

import com.example.promotion.domain.AuditLog;
import com.example.promotion.domain.enums.AuditAction;
import com.example.promotion.domain.enums.AuditEntityType;
import com.example.promotion.repository.AuditLogRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.Map;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
public class AuditService {
    private final AuditLogRepository auditLogRepository;
    private final ObjectMapper objectMapper;

    public AuditService(AuditLogRepository auditLogRepository, ObjectMapper objectMapper) {
        this.auditLogRepository = auditLogRepository;
        this.objectMapper = objectMapper;
    }

    public void logAction(AuditAction action, AuditEntityType entityType, Long entityId,
            Object oldValue, Object newValue) {
        AuditLog log = new AuditLog();
        log.setAdminUsername(resolveUsername());
        log.setActionType(action);
        log.setEntityType(entityType);
        log.setEntityId(entityId);
        log.setOldValue(toJson(oldValue));
        log.setNewValue(toJson(newValue));
        auditLogRepository.save(log);
    }

    private String resolveUsername() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getName() == null) {
            return "system";
        }
        return auth.getName();
    }

    private String toJson(Object value) {
        if (value == null) {
            return null;
        }
        try {
            return objectMapper.writeValueAsString(value);
        } catch (Exception ignored) {
            return objectMapper.convertValue(value, Map.class).toString();
        }
    }
}
